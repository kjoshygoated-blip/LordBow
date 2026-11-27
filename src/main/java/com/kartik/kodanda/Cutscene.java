package com.kartik.kodanda;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Client-side shooting cutscene:
 * 1) BODY   - camera swings around you while you shoot
 * 2) FLIGHT - camera rides behind the arrow
 * 3) IMPACT - camera orbits the spot where it landed
 */
public final class Cutscene {
    public static boolean enabled = true;
    public static boolean active = false;

    private enum Phase { BODY, FLIGHT, IMPACT }

    private static Phase phase = Phase.BODY;
    private static int ticks;
    private static Marker cam;
    private static boolean prevHide;
    private static int arrowId = -1;
    private static boolean arrowSeen;
    private static Vec3 lastPos = Vec3.ZERO;
    private static Vec3 lastDir = new Vec3(0, 0, 1);
    private static float startYaw;
    private static Vec3 camPos = Vec3.ZERO;
    private static float camYaw, camPitch;
    private static double eyeComp;

    private Cutscene() {}

    /** Called when the server tells us: -1 = start, otherwise follow this arrow. */
    public static void onPayload(int id) {
        Minecraft mc = Minecraft.getInstance();
        if (!enabled || mc.player == null || mc.level == null) return;
        if (id < 0) {
            start(mc);
            return;
        }
        if (!active) return;
        arrowId = id;
        arrowSeen = false;
        phase = Phase.FLIGHT;
        ticks = 0;
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    private static void start(Minecraft mc) {
        if (active) stop(mc);
        Marker m = EntityType.MARKER.create(mc.level);
        if (m == null) return;
        cam = m;
        prevHide = mc.options.hideGui;
        Vec3 eye = mc.player.getEyePosition();
        camPos = eye;
        camYaw = mc.player.getYRot();
        camPitch = mc.player.getXRot();
        startYaw = camYaw;
        eyeComp = mc.player.getEyeHeight();
        cam.setPos(eye.x, eye.y - eyeComp, eye.z);
        cam.xo = cam.getX();
        cam.yo = cam.getY();
        cam.zo = cam.getZ();
        cam.setYRot(camYaw);
        cam.setXRot(camPitch);
        cam.xRotO = camPitch;
        cam.yRotO = camYaw;
        arrowId = -1;
        arrowSeen = false;
        lastPos = Vec3.ZERO;
        phase = Phase.BODY;
        ticks = 0;
        mc.options.hideGui = true;
        mc.setCameraEntity(cam);
        active = true;
    }

    public static void stop(Minecraft mc) {
        if (!active) return;
        active = false;
        cam = null;
        mc.options.hideGui = prevHide;
        if (mc.player != null) mc.setCameraEntity(mc.player);
    }

    /** Hard reset without touching the game (used when leaving a world). */
    public static void reset() {
        active = false;
        cam = null;
    }

    public static void tick(Minecraft mc) {
        if (!active) return;
        if (mc.player == null || mc.level == null || cam == null || mc.player.isDeadOrDying()) {
            Minecraft.getInstance().options.hideGui = prevHide;
            reset();
            return;
        }
        ticks++;
        Vec3 want = camPos;
        Vec3 target = camPos.add(0, 0, 1);
        float f = 0.3f;

        if (phase == Phase.BODY) {
            if (ticks > 60) { // the arrow never came
                stop(mc);
                return;
            }
            float t = Math.min(ticks / 16f, 1f);
            Vec3 center = mc.player.position().add(0, 1.1, 0);
            double ang = Math.toRadians(startYaw) + Math.toRadians(55 - 45 * t);
            Vec3 dir = new Vec3(-Math.sin(ang), 0, Math.cos(ang));
            want = clip(mc, center, center.add(dir.scale(3.4)).add(0, 0.5, 0));
            target = center.add(0, 0.2, 0);
            f = 0.3f;
        }

        if (phase == Phase.FLIGHT) {
            Entity a = mc.level.getEntity(arrowId);
            if (a != null && !a.isRemoved()) {
                arrowSeen = true;
                lastPos = a.position();
                Vec3 mv = a.getDeltaMovement();
                if (mv.lengthSqr() > 1.0E-4) lastDir = mv.normalize();
            } else if (arrowSeen || ticks > 12 || ticks > 120) {
                phase = Phase.IMPACT;
                ticks = 0;
                if (lastPos.equals(Vec3.ZERO)) {
                    Vec3 fwd = new Vec3(-Math.sin(Math.toRadians(startYaw)), 0, Math.cos(Math.toRadians(startYaw)));
                    lastPos = mc.player.position().add(fwd.scale(8)).add(0, 1.5, 0);
                    lastDir = fwd;
                }
            }
            if (phase == Phase.FLIGHT && arrowSeen) {
                want = lastPos.subtract(lastDir.scale(3.5)).add(0, 1.0, 0);
                target = lastPos.add(lastDir.scale(8));
                f = 0.7f;
            } else if (phase == Phase.FLIGHT) {
                want = camPos;
                target = mc.player.position().add(0, 1.5, 0);
            }
            if (phase == Phase.FLIGHT && ticks > 120) {
                phase = Phase.IMPACT;
                ticks = 0;
            }
        }

        if (phase == Phase.IMPACT) {
            if (ticks >= 55) {
                stop(mc);
                return;
            }
            Vec3 center = lastPos.add(0, 0.5, 0);
            Vec3 back = lastDir.scale(-1);
            double ang = Mth.atan2(-back.x, back.z) + Math.toRadians(ticks * 2.0);
            Vec3 dir = new Vec3(-Math.sin(ang), 0, Math.cos(ang));
            want = clip(mc, center, center.add(dir.scale(10)).add(0, 3.5, 0));
            target = center;
            f = 0.2f;
        }

        camPos = camPos.lerp(want, f);
        float[] rot = look(camPos, target);
        camYaw = camYaw + Mth.wrapDegrees(rot[0] - camYaw) * Math.max(f, 0.35f);
        camPitch = camPitch + (rot[1] - camPitch) * Math.max(f, 0.35f);

        // move the dummy camera entity (old values kept so the game interpolates smoothly between ticks)
        cam.xo = cam.getX();
        cam.yo = cam.getY();
        cam.zo = cam.getZ();
        cam.xRotO = cam.getXRot();
        cam.yRotO = cam.getYRot();
        cam.setPos(camPos.x, camPos.y - eyeComp, camPos.z);
        cam.setYRot(camYaw);
        cam.setXRot(camPitch);
        eyeComp *= 0.5; // the game eases the camera's eye height toward the dummy's (0)
    }

    private static Vec3 clip(Minecraft mc, Vec3 from, Vec3 want) {
        BlockHitResult r = mc.level.clip(new ClipContext(from, want, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (r.getType() == HitResult.Type.MISS) return want;
        Vec3 dir = want.subtract(from).normalize();
        return r.getLocation().subtract(dir.scale(0.3));
    }

    private static float[] look(Vec3 from, Vec3 to) {
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Mth.atan2(dz, dx) * 57.29577951308232) - 90f;
        float pitch = (float) (-(Mth.atan2(dy, h) * 57.29577951308232));
        return new float[]{yaw, pitch};
    }
}
