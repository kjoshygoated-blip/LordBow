package com.kartik.kodanda;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class KodandaClient {
    public static final KeyMapping SWITCH = new KeyMapping("key.kodanda.switch_astra",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.kodanda");
    public static final KeyMapping PREVIOUS = new KeyMapping("key.kodanda.prev_astra",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.kodanda");
    public static final KeyMapping JUMP = new KeyMapping("key.kodanda.jump_astra",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.kodanda");
    public static final KeyMapping CUTSCENE = new KeyMapping("key.kodanda.cutscene",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories.kodanda");

    public static void init(IEventBus modBus) {
        modBus.addListener(KodandaClient::registerKeys);
        modBus.addListener(KodandaClient::registerRenderers);
        modBus.addListener(KodandaClient::clientSetup);
        NeoForge.EVENT_BUS.addListener(KodandaClient::clientTick);
        NeoForge.EVENT_BUS.addListener(KodandaClient::onRenderHand);
        NeoForge.EVENT_BUS.addListener(KodandaClient::onInteract);
        NeoForge.EVENT_BUS.addListener(KodandaClient::onLogin);
        NeoForge.EVENT_BUS.addListener(KodandaClient::onLogout);
    }

    private static void registerKeys(RegisterKeyMappingsEvent e) {
        e.register(SWITCH);
        e.register(PREVIOUS);
        e.register(JUMP);
        e.register(CUTSCENE);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.KODANDA_ARROW.get(), KodandaArrowRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            var bow = ModItems.KODANDA_BOW.get();
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) -> {
                if (entity == null || entity.getUseItem() != stack) return 0f;
                return (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20f;
            });
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pulling"), (stack, level, entity, seed) ->
                    entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1f : 0f);
        });
    }

    private static boolean holdingBow(Minecraft mc) {
        return mc.player != null && (mc.player.getMainHandItem().getItem() instanceof KodandaBowItem
                || mc.player.getOffhandItem().getItem() instanceof KodandaBowItem);
    }

    private static void clientTick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        while (SWITCH.consumeClick()) {
            if (holdingBow(mc)) PacketDistributor.sendToServer(new CycleAstraPayload(1));
        }
        while (PREVIOUS.consumeClick()) {
            if (holdingBow(mc)) PacketDistributor.sendToServer(new CycleAstraPayload(-1));
        }
        while (JUMP.consumeClick()) {
            if (holdingBow(mc)) PacketDistributor.sendToServer(new CycleAstraPayload(10));
        }
        while (CUTSCENE.consumeClick()) {
            if (Cutscene.active) {
                Cutscene.stop(mc); // skip the running cutscene
            } else {
                Cutscene.enabled = !Cutscene.enabled;
                PacketDistributor.sendToServer(new CutsceneSettingPayload(Cutscene.enabled));
                if (mc.player != null) {
                    mc.player.displayClientMessage(
                            Component.literal("Kodanda cutscene: " + (Cutscene.enabled ? "ON" : "OFF")), true);
                }
            }
        }
        Cutscene.tick(mc);
    }

    private static void onRenderHand(RenderHandEvent e) {
        if (Cutscene.active) e.setCanceled(true);
    }

    private static void onInteract(InputEvent.InteractionKeyMappingTriggered e) {
        if (Cutscene.active) {
            e.setCanceled(true);
            e.setSwingHand(false);
        }
    }

    private static void onLogin(ClientPlayerNetworkEvent.LoggingIn e) {
        PacketDistributor.sendToServer(new CutsceneSettingPayload(Cutscene.enabled));
    }

    private static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        Cutscene.reset();
    }
}
