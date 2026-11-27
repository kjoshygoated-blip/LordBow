package com.kartik.kodanda;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** All astra impact effects, sounds and the little scheduler that drives multi-tick effects. */
public final class Astras {
    /** Set true if you want the big explosions to destroy terrain. Default: entities only. */
    public static final boolean DESTROY_BLOCKS = false;
    public static final String FLY_TAG = "kodanda_fly";
    public static final String CINE_OFF_TAG = "kodanda_cine_off";

    @FunctionalInterface
    private interface Task {
        boolean tick(); // return true to keep running
    }

    private static final List<Task> TASKS = new ArrayList<>();

    private Astras() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        if (TASKS.isEmpty()) return;
        for (Iterator<Task> it = TASKS.iterator(); it.hasNext(); ) {
            boolean keep;
            try {
                keep = it.next().tick();
            } catch (Exception ex) {
                keep = false;
            }
            if (!keep) it.remove();
        }
    }

    /** Run something on the server after a number of ticks. */
    public static void later(int ticks, Runnable r) {
        int[] n = {ticks};
        TASKS.add(() -> {
            if (--n[0] > 0) return true;
            r.run();
            return false;
        });
    }

    // ---------- helpers ----------

    public static Vector3f rgb(int c) {
        return new Vector3f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f);
    }

    /** Accepts either a SoundEvent or a Holder<SoundEvent> so it compiles regardless of how vanilla exposes them. */
    public static void sound(Level level, Vec3 p, Object snd, float vol, float pitch) {
        SoundEvent ev = snd instanceof Holder<?> h ? (SoundEvent) h.value() : (SoundEvent) snd;
        level.playSound(null, p.x, p.y, p.z, ev, SoundSource.PLAYERS, vol, pitch);
    }

    private static void effect(LivingEntity e, String id, int ticks, int amp) {
        BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.withDefaultNamespace(id))
                .ifPresent(h -> e.addEffect(new MobEffectInstance(h, ticks, amp)));
    }

    private static List<LivingEntity> foes(ServerLevel l, Vec3 c, double r, Entity owner) {
        return l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), e -> e != owner && e instanceof Enemy);
    }

    private static List<LivingEntity> friends(ServerLevel l, Vec3 c, double r, Entity owner) {
        return l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r), e -> e == owner || !(e instanceof Enemy));
    }

    private static void dust(ServerLevel l, Vec3 c, ArrowKind k, double spread, int count, float size) {
        l.sendParticles(new DustParticleOptions(rgb(k.color), size), c.x, c.y + 1, c.z, count, spread, spread * 0.6, spread, 0.02);
    }

    private static void puff(ServerLevel l, ParticleOptions o, Vec3 c, int count, double spread, double speed) {
        l.sendParticles(o, c.x, c.y + 1, c.z, count, spread, spread * 0.6, spread, speed);
    }

    private static Vec3 outward(Entity e, Vec3 c) {
        double dx = e.getX() - c.x, dz = e.getZ() - c.z;
        double d = Math.sqrt(dx * dx + dz * dz);
        return d < 0.01 ? new Vec3(1, 0, 0) : new Vec3(dx / d, 0, dz / d);
    }

    private static void setTime(ServerLevel level, long offset) {
        long t = level.getDayTime();
        level.setDayTime(t - Math.floorMod(t, 24000L) + offset);
    }

    private static Level.ExplosionInteraction interaction() {
        return DESTROY_BLOCKS ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE;
    }

    public static ParticleOptions trailFor(ArrowKind.Fx fx) {
        return switch (fx) {
            case FIRE, METEOR, SUN -> ParticleTypes.FLAME;
            case LIGHTNING, SHOCK -> ParticleTypes.ELECTRIC_SPARK;
            case RAIN -> ParticleTypes.SOUL_FIRE_FLAME;
            case TORNADO, LEVITATE, KNOCKUP -> ParticleTypes.CLOUD;
            case HEAL, BUFF -> ParticleTypes.HAPPY_VILLAGER;
            case FREEZE -> ParticleTypes.SNOWFLAKE;
            case CONFUSE, POISON -> ParticleTypes.WITCH;
            case PULL -> ParticleTypes.PORTAL;
            case SHIELD, MOON -> ParticleTypes.GLOW;
            case DRAIN -> ParticleTypes.SOUL;
            case DARK -> ParticleTypes.SMOKE;
            default -> ParticleTypes.END_ROD;
        };
    }

    public static void launchSound(Level level, Vec3 p, ArrowKind kind) {
        sound(level, p, SoundEvents.ARROW_SHOOT, 1.2f, 0.8f);
        switch (kind.fx) {
            case BLAST -> {
                sound(level, p, SoundEvents.BEACON_ACTIVATE, 1.5f, 1.6f);
                if (kind.p >= 15) sound(level, p, SoundEvents.WITHER_SHOOT, 1.5f, 0.7f);
            }
            case FIRE, METEOR -> sound(level, p, SoundEvents.BLAZE_SHOOT, 1.5f, 0.8f);
            case LIGHTNING, SHOCK -> sound(level, p, SoundEvents.LIGHTNING_BOLT_THUNDER, 2f, 1.8f);
            case RAIN -> sound(level, p, SoundEvents.BELL_BLOCK, 3f, 0.6f);
            case TORNADO, LEVITATE, KNOCKUP -> sound(level, p, SoundEvents.ENDER_DRAGON_FLAP, 2f, 1.2f);
            case HEAL -> sound(level, p, SoundEvents.GENERIC_SPLASH, 1.5f, 1.2f);
            case SHIELD, BUFF, MOON -> sound(level, p, SoundEvents.AMETHYST_BLOCK_CHIME, 2f, 1.0f);
            case FREEZE -> sound(level, p, SoundEvents.GLASS_BREAK, 1.5f, 1.2f);
            case CHAKRA, LANCE, DRAIN -> sound(level, p, SoundEvents.TRIDENT_RIPTIDE_1, 1f, 1.2f);
            case FLYING -> sound(level, p, SoundEvents.FIREWORK_ROCKET_LAUNCH, 1f, 1f);
            default -> sound(level, p, SoundEvents.EVOKER_CAST_SPELL, 1.5f, 1.0f);
        }
    }

    // ---------- impact dispatch ----------

    public static void detonate(ServerLevel level, Vec3 pos, ArrowKind kind, Entity owner) {
        apply(level, pos, kind, kind.fx, kind.p, owner);
        if (kind.fx2 != null) apply(level, pos, kind, kind.fx2, kind.p2, owner);
    }

    private static void apply(ServerLevel level, Vec3 c, ArrowKind k, ArrowKind.Fx fx, int p, Entity owner) {
        switch (fx) {
            case BLAST -> blast(level, c, owner, k, p);
            case FIRE -> fire(level, c, owner, k, p);
            case LIGHTNING -> lightning(level, c, owner, k, p);
            case RAIN -> rain(level, c, owner, k, p);
            case TORNADO -> tornado(level, c, owner, k, p);
            case HEAL -> heal(level, c, owner, k, p);
            case FREEZE -> freeze(level, c, owner, k, p);
            case STUN -> stun(level, c, owner, k, p);
            case CONFUSE -> confuse(level, c, owner, k, p);
            case POISON -> poison(level, c, owner, k, p);
            case PULL -> pull(level, c, owner, k, p);
            case SHOCK -> shock(level, c, owner, k, p);
            case SHIELD -> shield(level, c, owner, k, p);
            case BUFF -> buff(level, c, owner, k, p);
            case SUN -> sun(level, c, owner, k, p);
            case MOON -> moon(level, c, owner, k, p);
            case METEOR -> meteor(level, c, owner, k, p);
            case CHAKRA -> chakra(level, c, owner, k, p);
            case DRAIN -> drain(level, c, owner, k, p);
            case LEVITATE -> levitate(level, c, owner, k, p);
            case DARK -> dark(level, c, owner, k, p);
            case LANCE -> lance(level, c, owner, k, p);
            case KNOCKUP -> knockup(level, c, owner, k, p);
            case FLYING -> { }
        }
    }

    // ---------- effects ----------

    private static void blast(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        float radius = Math.min(p, 24);
        float scale = radius / 5f;
        level.explode(owner, c.x, c.y, c.z, radius, interaction());
        double s = radius * 0.35;
        level.sendParticles(new DustParticleOptions(rgb(k.color), 3f), c.x, c.y, c.z, (int) (250 * scale), s, s, s, 0.02);
        level.sendParticles(ParticleTypes.END_ROD, c.x, c.y, c.z, (int) (120 * scale), 0.2, 0.2, 0.2, 0.5 * Math.sqrt(scale));
        level.sendParticles(ParticleTypes.FLASH, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.FIREWORK, c.x, c.y, c.z, (int) (80 * scale), s * 0.5, s * 0.5, s * 0.5, 0.25);
        sound(level, c, SoundEvents.GENERIC_EXPLODE, 4f * Math.max(scale, 1f), 0.8f);
        sound(level, c, SoundEvents.BEACON_ACTIVATE, 3f, 1.4f);
        sound(level, c, SoundEvents.TOTEM_USE, 2f * Math.max(scale, 1f), 0.9f);
    }

    private static void fire(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        level.explode(owner, c.x, c.y, c.z, (float) p, true, interaction());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(p + 1), x -> x != owner)) {
            e.setRemainingFireTicks(160);
        }
        dust(level, c, k, p * 0.4, 300, 3f);
        puff(level, ParticleTypes.FLAME, c, 200, 1, 0.25);
        puff(level, ParticleTypes.LAVA, c, 50, 2, 0);
        puff(level, ParticleTypes.LARGE_SMOKE, c, 80, 1.5, 0.05);
        sound(level, c, SoundEvents.GENERIC_EXPLODE, 3f, 0.7f);
        sound(level, c, SoundEvents.FIRECHARGE_USE, 3f, 0.6f);
        sound(level, c, SoundEvents.BLAZE_SHOOT, 2f, 0.5f);
    }

    private static void lightning(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        sound(level, c, SoundEvents.LIGHTNING_BOLT_THUNDER, 10f, 0.9f);
        DustParticleOptions col = new DustParticleOptions(rgb(k.color), 2f);
        int[] n = {0};
        TASKS.add(() -> {
            if (n[0] % 2 == 0) {
                double x = c.x, z = c.z;
                if (n[0] > 0) {
                    x += (level.random.nextDouble() - 0.5) * 14;
                    z += (level.random.nextDouble() - 0.5) * 14;
                }
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(x, c.y, z);
                    if (owner instanceof ServerPlayer sp) bolt.setCause(sp);
                    level.addFreshEntity(bolt);
                }
                level.sendParticles(col, x, c.y + 6, z, 80, 0.4, 6, 0.4, 0);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, c.y + 1, z, 40, 1.5, 1, 1.5, 0.4);
                sound(level, new Vec3(x, c.y, z), SoundEvents.LIGHTNING_BOLT_THUNDER, 6f, 0.8f + level.random.nextFloat() * 0.4f);
            }
            return ++n[0] < p * 2;
        });
    }

    /** p arrows per tick for 25 ticks (Narayanastra: 40 per tick = 1000 arrows). */
    private static void rain(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        if (!(owner instanceof LivingEntity shooter)) return;
        sound(level, c, SoundEvents.BEACON_POWER_SELECT, 4f, 0.8f);
        int[] n = {0};
        TASKS.add(() -> {
            for (int i = 0; i < p; i++) {
                double a = level.random.nextDouble() * Math.PI * 2;
                double r = Math.sqrt(level.random.nextDouble()) * 11;
                KodandaArrowEntity arrow = new KodandaArrowEntity(level, shooter, k, true);
                arrow.setPos(c.x + Math.cos(a) * r, c.y + 28 + level.random.nextDouble() * 6, c.z + Math.sin(a) * r);
                arrow.setDeltaMovement(level.random.nextGaussian() * 0.03, -2.6, level.random.nextGaussian() * 0.03);
                level.addFreshEntity(arrow);
            }
            if (n[0] % 5 == 0) sound(level, c, SoundEvents.ARROW_SHOOT, 3f, 0.6f);
            return ++n[0] < 25;
        });
    }

    /** Wind tornado: big shove on impact, then a wind wall that keeps sliding hostile mobs away. p = ticks. */
    private static void tornado(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        sound(level, c, SoundEvents.ENDER_DRAGON_FLAP, 4f, 0.6f);
        DustParticleOptions col = new DustParticleOptions(rgb(k.color), 1.6f);
        int[] t = {0};
        TASKS.add(() -> {
            int tick = t[0];
            for (int h = 0; h < 16; h += 2) {
                double r = 0.6 + h * 0.28;
                for (int arm = 0; arm < 2; arm++) {
                    double a = tick * 0.45 + h * 0.7 + arm * Math.PI;
                    level.sendParticles(col, c.x + Math.cos(a) * r, c.y + h * 0.9, c.z + Math.sin(a) * r, 2, 0.08, 0.08, 0.08, 0);
                }
            }
            if (tick % 2 == 0) level.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 4, c.z, 6, 1.5, 5, 1.5, 0.02);
            if (tick % 12 == 0) sound(level, c, SoundEvents.ENDER_DRAGON_FLAP, 2f, 0.5f);
            AABB box = new AABB(c.x - 12, c.y - 2, c.z - 12, c.x + 12, c.y + 14, c.z + 12);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, x -> x != owner && x instanceof Enemy)) {
                double dx = e.getX() - c.x, dz = e.getZ() - c.z;
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (tick > 0 && dist > 8) continue;
                Vec3 out = outward(e, c);
                Vec3 swirl = new Vec3(-out.z, 0, out.x).scale(0.3);
                double power = tick == 0 ? 2.0 : 0.9;
                Vec3 mv = e.getDeltaMovement();
                double y = e.onGround() ? 0.25 : Math.max(mv.y, 0.1);
                e.setDeltaMovement(out.x * power + swirl.x, y, out.z * power + swirl.z);
                e.hurtMarked = true;
                e.fallDistance = 0;
                if (tick % 10 == 0) e.hurt(level.damageSources().magic(), 2f);
            }
            return ++t[0] < p;
        });
    }

    private static void heal(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : friends(level, c, p, owner)) {
            e.heal(10f);
            e.clearFire();
            effect(e, "regeneration", 120, 1);
        }
        dust(level, c, k, p * 0.4, 200, 2.2f);
        if (k == ArrowKind.VARUNASTRA) {
            puff(level, ParticleTypes.SPLASH, c, 400, 3, 0.4);
            puff(level, ParticleTypes.FALLING_WATER, new Vec3(c.x, c.y + 3, c.z), 250, 3, 0);
            puff(level, ParticleTypes.BUBBLE_POP, c, 100, 3, 0.1);
            sound(level, c, SoundEvents.GENERIC_SPLASH, 3f, 0.9f);
        } else {
            puff(level, ParticleTypes.HEART, c, 30, 2.5, 0);
            puff(level, ParticleTypes.HAPPY_VILLAGER, c, 80, 3, 0);
        }
        sound(level, c, SoundEvents.PLAYER_LEVELUP, 1.5f, 1.3f);
    }

    private static void freeze(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : foes(level, c, p, owner)) {
            effect(e, "slowness", 200, 3);
            e.setTicksFrozen(300);
            e.hurt(level.damageSources().magic(), 3f);
        }
        dust(level, c, k, p * 0.4, 150, 2f);
        puff(level, ParticleTypes.SNOWFLAKE, c, 300, p * 0.4, 0.1);
        sound(level, c, SoundEvents.GLASS_BREAK, 3f, 0.8f);
    }

    /** Locks foes in place and makes them harmless (max slowness + weakness). */
    private static void stun(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : foes(level, c, p, owner)) {
            effect(e, "slowness", 200, 7);
            effect(e, "weakness", 200, 6);
            effect(e, "mining_fatigue", 200, 3);
            effect(e, "glowing", 200, 0);
        }
        dust(level, c, k, p * 0.4, 200, 2.2f);
        puff(level, ParticleTypes.CRIT, c, 100, p * 0.3, 0.2);
        sound(level, c, SoundEvents.EVOKER_CAST_SPELL, 3f, 0.7f);
    }

    private static void confuse(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : foes(level, c, p, owner)) {
            effect(e, "nausea", 200, 0);
            effect(e, "blindness", 100, 0);
            effect(e, "weakness", 100, 1);
            effect(e, "glowing", 200, 0);
        }
        dust(level, c, k, p * 0.4, 200, 2f);
        puff(level, ParticleTypes.WITCH, c, 150, p * 0.4, 0.1);
        sound(level, c, SoundEvents.EVOKER_CAST_SPELL, 3f, 1.2f);
    }

    private static void poison(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : foes(level, c, p, owner)) {
            effect(e, "poison", 160, 2);
            effect(e, "wither", 100, 1);
            e.hurt(level.damageSources().magic(), 2f);
        }
        dust(level, c, k, p * 0.4, 200, 2f);
        puff(level, ParticleTypes.WITCH, c, 120, p * 0.4, 0.05);
        sound(level, c, SoundEvents.EVOKER_CAST_SPELL, 3f, 0.5f);
    }

    /** Gravity well dragging foes in for 2 seconds. */
    private static void pull(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        sound(level, c, SoundEvents.ENDER_DRAGON_FLAP, 3f, 0.5f);
        int[] n = {0};
        TASKS.add(() -> {
            for (LivingEntity e : foes(level, c, p, owner)) {
                Vec3 d = new Vec3(c.x - e.getX(), c.y - e.getY(), c.z - e.getZ()).normalize().scale(0.7);
                e.setDeltaMovement(d.x, Math.max(d.y * 0.3, 0.05), d.z);
                e.hurtMarked = true;
            }
            level.sendParticles(ParticleTypes.PORTAL, c.x, c.y + 1, c.z, 40, p * 0.3, 1, p * 0.3, 0.5);
            level.sendParticles(new DustParticleOptions(rgb(k.color), 1.5f), c.x, c.y + 1, c.z, 20, p * 0.3, 1, p * 0.3, 0);
            return ++n[0] < 40;
        });
    }

    private static void shock(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : foes(level, c, p, owner)) {
            Vec3 out = outward(e, c);
            e.setDeltaMovement(out.x * 2.0, 0.6, out.z * 2.0);
            e.hurtMarked = true;
            e.hurt(level.damageSources().magic(), 6f);
        }
        dust(level, c, k, p * 0.3, 150, 2.5f);
        puff(level, ParticleTypes.SONIC_BOOM, c, 1, 0, 0);
        puff(level, ParticleTypes.CRIT, c, 100, p * 0.3, 0.5);
        sound(level, c, SoundEvents.WARDEN_SONIC_BOOM, 3f, 1.0f);
    }

    private static void shield(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : friends(level, c, p, owner)) {
            effect(e, "resistance", 300, 2);
            effect(e, "absorption", 300, 4);
            effect(e, "fire_resistance", 400, 0);
        }
        dust(level, c, k, p * 0.3, 200, 2f);
        puff(level, ParticleTypes.GLOW, c, 100, p * 0.3, 0.05);
        sound(level, c, SoundEvents.AMETHYST_BLOCK_CHIME, 3f, 0.7f);
    }

    private static void buff(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : friends(level, c, p, owner)) {
            effect(e, "speed", 600, 1);
            effect(e, "strength", 600, 1);
            effect(e, "regeneration", 200, 0);
            effect(e, "jump_boost", 600, 1);
        }
        dust(level, c, k, p * 0.3, 200, 2f);
        puff(level, ParticleTypes.HAPPY_VILLAGER, c, 100, p * 0.3, 0.05);
        sound(level, c, SoundEvents.PLAYER_LEVELUP, 2f, 1.0f);
    }

    private static void sun(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        setTime(level, 1000L);
        for (LivingEntity e : foes(level, c, p, owner)) {
            effect(e, "blindness", 100, 0);
            e.setRemainingFireTicks(120);
            e.hurt(level.damageSources().magic(), 4f);
        }
        dust(level, c, k, p * 0.4, 300, 3f);
        puff(level, ParticleTypes.FLASH, c, 1, 0, 0);
        puff(level, ParticleTypes.END_ROD, c, 150, p * 0.4, 0.3);
        sound(level, c, SoundEvents.BEACON_ACTIVATE, 4f, 1.2f);
    }

    private static void moon(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        setTime(level, 13000L);
        for (LivingEntity e : friends(level, c, p, owner)) {
            e.heal(6f);
            effect(e, "night_vision", 600, 0);
            effect(e, "regeneration", 100, 0);
        }
        for (LivingEntity e : foes(level, c, p, owner)) {
            effect(e, "slowness", 100, 1);
        }
        dust(level, c, k, p * 0.4, 250, 2.5f);
        puff(level, ParticleTypes.GLOW, c, 100, p * 0.4, 0.05);
        sound(level, c, SoundEvents.AMETHYST_BLOCK_CHIME, 3f, 0.5f);
    }

    /** p falling fire strikes, one every 2 ticks, scattered around the impact. */
    private static void meteor(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        sound(level, c, SoundEvents.BLAZE_SHOOT, 4f, 0.5f);
        DustParticleOptions col = new DustParticleOptions(rgb(k.color), 2f);
        int[] n = {0};
        TASKS.add(() -> {
            if (n[0] % 2 == 0) {
                double x = c.x + (level.random.nextDouble() - 0.5) * 20;
                double z = c.z + (level.random.nextDouble() - 0.5) * 20;
                level.sendParticles(ParticleTypes.FLAME, x, c.y + 8, z, 40, 0.3, 6, 0.3, 0.01);
                level.sendParticles(col, x, c.y + 8, z, 40, 0.3, 6, 0.3, 0);
                level.explode(owner, x, c.y, z, 3f, interaction());
            }
            return ++n[0] < p * 2;
        });
    }

    /** Spinning disc of light that cuts foes for 4 seconds. p = radius. */
    private static void chakra(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        sound(level, c, SoundEvents.TRIDENT_RIPTIDE_1, 3f, 0.8f);
        DustParticleOptions col = new DustParticleOptions(rgb(k.color), 1.4f);
        int[] n = {0};
        TASKS.add(() -> {
            int t = n[0];
            for (int i = 0; i < 10; i++) {
                double a = t * 0.5 + i * Math.PI * 2 / 10;
                level.sendParticles(col, c.x + Math.cos(a) * p, c.y + 1, c.z + Math.sin(a) * p, 1, 0, 0, 0, 0);
                double b = -t * 0.5 + i * Math.PI * 2 / 10;
                level.sendParticles(ParticleTypes.END_ROD, c.x + Math.cos(b) * p * 0.5, c.y + 1, c.z + Math.sin(b) * p * 0.5, 1, 0, 0, 0, 0);
            }
            if (t % 5 == 0) {
                for (LivingEntity e : foes(level, c, p, owner)) e.hurt(level.damageSources().magic(), 5f);
            }
            return ++n[0] < 80;
        });
    }

    private static void drain(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        float healed = 0;
        for (LivingEntity e : foes(level, c, p, owner)) {
            e.hurt(level.damageSources().magic(), 6f);
            healed += 3f;
        }
        if (owner instanceof LivingEntity lo && healed > 0) lo.heal(Math.min(healed, 20f));
        dust(level, c, k, p * 0.4, 150, 2f);
        puff(level, ParticleTypes.SOUL, c, 80, p * 0.4, 0.1);
        sound(level, c, SoundEvents.EVOKER_CAST_SPELL, 3f, 0.6f);
    }

    private static void levitate(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : foes(level, c, p, owner)) {
            effect(e, "levitation", 80, 2);
            effect(e, "glowing", 100, 0);
        }
        dust(level, c, k, p * 0.4, 150, 2f);
        puff(level, ParticleTypes.CLOUD, c, 100, p * 0.4, 0.1);
        sound(level, c, SoundEvents.ENDER_DRAGON_FLAP, 2f, 1.5f);
    }

    private static void dark(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : foes(level, c, p, owner)) {
            effect(e, "darkness", 200, 0);
            effect(e, "blindness", 200, 0);
            effect(e, "slowness", 100, 1);
        }
        dust(level, c, k, p * 0.4, 200, 2.5f);
        puff(level, ParticleTypes.SMOKE, c, 200, p * 0.4, 0.05);
        puff(level, ParticleTypes.LARGE_SMOKE, c, 60, p * 0.3, 0.05);
        sound(level, c, SoundEvents.EVOKER_CAST_SPELL, 3f, 0.4f);
    }

    /** One huge hit on whatever stands at the impact. p = damage. */
    private static void lance(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(3.5), x -> x != owner)) {
            e.hurt(level.damageSources().magic(), (float) p);
        }
        level.explode(owner, c.x, c.y, c.z, 2f, interaction());
        dust(level, c, k, 1.5, 200, 3f);
        puff(level, ParticleTypes.END_ROD, c, 80, 1, 0.4);
        puff(level, ParticleTypes.FLASH, c, 1, 0, 0);
        sound(level, c, SoundEvents.TRIDENT_RIPTIDE_1, 3f, 0.6f);
    }

    private static void knockup(ServerLevel level, Vec3 c, Entity owner, ArrowKind k, int p) {
        for (LivingEntity e : foes(level, c, p, owner)) {
            Vec3 mv = e.getDeltaMovement();
            e.setDeltaMovement(mv.x * 0.3, 1.4, mv.z * 0.3);
            e.hurtMarked = true;
            e.hurt(level.damageSources().magic(), 4f);
        }
        dust(level, c, k, p * 0.4, 150, 2f);
        puff(level, ParticleTypes.CLOUD, c, 100, p * 0.4, 0.3);
        sound(level, c, SoundEvents.ENDER_DRAGON_FLAP, 2f, 0.8f);
    }

    // ---------- Flying OP flight ----------

    public static void enableFlight(ServerPlayer p) {
        Abilities ab = p.getAbilities();
        boolean changed = false;
        if (!ab.mayfly) { ab.mayfly = true; changed = true; }
        if (!ab.flying) { ab.flying = true; changed = true; }
        if (ab.getFlyingSpeed() < 0.1f) { ab.setFlyingSpeed(0.12f); changed = true; }
        p.getPersistentData().putBoolean(FLY_TAG, true);
        if (changed) p.onUpdateAbilities();
        p.fallDistance = 0;
    }

    public static void disableFlight(ServerPlayer p) {
        if (!p.getPersistentData().getBoolean(FLY_TAG)) return;
        p.getPersistentData().remove(FLY_TAG);
        Abilities ab = p.getAbilities();
        ab.setFlyingSpeed(0.05f);
        if (!p.isCreative() && !p.isSpectator()) {
            ab.mayfly = false;
            ab.flying = false;
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false));
        }
        p.onUpdateAbilities();
        p.fallDistance = 0;
    }
}
