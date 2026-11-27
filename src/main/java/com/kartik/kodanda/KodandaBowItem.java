package com.kartik.kodanda;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.ChatFormatting;

import java.util.List;

public class KodandaBowItem extends Item {
    private static final int MAX_FLY_TICKS = 1000; // 1000 ticks x 10 arrows = 10,000 arrows
    private static final int CINE_DELAY = 16;      // ticks the cutscene shows you before the arrow leaves

    public KodandaBowItem(Properties props) {
        super(props);
    }

    // ----- selected astra (stored on the stack) -----

    public static ArrowKind getKind(ItemStack stack) {
        return ArrowKind.byIndex(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("astra"));
    }

    public static void setKind(ItemStack stack, ArrowKind kind) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("astra", kind.ordinal()));
    }

    private static ItemStack heldBow(ServerPlayer p) {
        if (p.getMainHandItem().getItem() instanceof KodandaBowItem) return p.getMainHandItem();
        if (p.getOffhandItem().getItem() instanceof KodandaBowItem) return p.getOffhandItem();
        return ItemStack.EMPTY;
    }

    /** Move through the astra list: +1 next, -1 previous, +10 jump ahead. */
    public static void step(ServerPlayer p, int delta) {
        ItemStack stack = heldBow(p);
        if (stack.isEmpty()) return;
        select(p, ArrowKind.byIndex(getKind(stack).ordinal() + delta));
    }

    public static void cycle(ServerPlayer p) {
        step(p, 1);
    }

    /** Selects an astra on the held bow. Returns false if no Kodanda bow is held. */
    public static boolean select(ServerPlayer p, ArrowKind kind) {
        ItemStack stack = heldBow(p);
        if (stack.isEmpty()) return false;
        setKind(stack, kind);
        p.displayClientMessage(Component.literal("\u2726 ").withStyle(ChatFormatting.GOLD)
                .append(kind.displayName())
                .append(Component.literal("  " + (kind.ordinal() + 1) + "/" + ArrowKind.values().length)
                        .withStyle(ChatFormatting.GRAY)), true);
        Astras.sound(p.level(), p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 0.8f + (kind.ordinal() % 8) * 0.08f);
        Astras.sound(p.level(), p.position(), SoundEvents.BEACON_POWER_SELECT, 0.6f, 1.6f);
        return true;
    }

    // ----- item behaviour -----

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    /** Only used for Flying OP: stream of golden arrows while holding right-click. */
    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (level.isClientSide || !(living instanceof ServerPlayer p)) return;
        if (getKind(stack) != ArrowKind.FLYING) return;
        int used = getUseDuration(stack, living) - remaining;
        if (used > MAX_FLY_TICKS) {
            p.stopUsingItem();
            return;
        }
        Astras.enableFlight(p);
        ServerLevel sl = (ServerLevel) level;
        RandomSource r = p.getRandom();
        for (int i = 0; i < 10; i++) {
            KodandaArrowEntity a = new KodandaArrowEntity(sl, p, ArrowKind.FLYING, false);
            a.shootFromRotation(p, p.getXRot() + (r.nextFloat() - 0.5f) * 14f, p.getYRot() + (r.nextFloat() - 0.5f) * 14f, 0f, 3.2f, 0f);
            sl.addFreshEntity(a);
        }
        if (used % 4 == 0) Astras.sound(sl, p.position(), SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.8f, 1.4f);
        if (used % 20 == 0) Astras.sound(sl, p.position(), SoundEvents.TRIDENT_RIPTIDE_1, 1f, 1.2f);
    }

    /** Release the bow: fires the selected astra (or ends Flying OP). */
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (level.isClientSide || !(living instanceof ServerPlayer p)) return;
        ArrowKind kind = getKind(stack);
        if (kind == ArrowKind.FLYING) {
            Astras.disableFlight(p);
            return;
        }
        int charge = getUseDuration(stack, living) - timeLeft;
        if (charge < 6) return;
        float power = Math.min(charge / 15f, 1f);
        ServerLevel sl = (ServerLevel) level;
        float xr = p.getXRot(), yr = p.getYRot();
        float speed = 1.5f + power * 2.5f;
        boolean cine = !p.getPersistentData().getBoolean(Astras.CINE_OFF_TAG);
        p.getCooldowns().addCooldown(this, kind.cooldown + (cine ? CINE_DELAY : 0));
        if (!cine) {
            fireArrow(sl, p, kind, xr, yr, speed, false);
            return;
        }
        // cutscene: show the shooter first, then the arrow leaves
        PacketDistributor.sendToPlayer(p, new CutscenePayload(-1));
        Astras.later(CINE_DELAY, () -> {
            if (p.isAlive() && !p.isRemoved()) fireArrow(sl, p, kind, xr, yr, speed, true);
        });
    }

    private static void fireArrow(ServerLevel level, ServerPlayer p, ArrowKind kind, float xr, float yr, float speed, boolean notify) {
        KodandaArrowEntity arrow = new KodandaArrowEntity(level, p, kind, false);
        arrow.shootFromRotation(p, xr, yr, 0f, speed, 0.2f);
        level.addFreshEntity(arrow);
        Astras.launchSound(level, p.position(), kind);
        if (notify) PacketDistributor.sendToPlayer(p, new CutscenePayload(arrow.getId()));
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withStyle(s -> s.withColor(0xFFD700).withBold(true));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("The divine bow of Shree Ram").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        tip.add(Component.literal("Astra: ").withStyle(ChatFormatting.GRAY).append(getKind(stack).displayName()));
        tip.add(Component.literal("Right-Click: shoot  |  R next  V previous  B +10  |  /astra <name>").withStyle(ChatFormatting.DARK_GRAY));
        tip.add(Component.literal("Infinite arrows").withStyle(ChatFormatting.YELLOW));
    }
}
