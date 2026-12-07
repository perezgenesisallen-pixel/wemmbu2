package com.wemmbudweller.entity.ability;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Shared timing + geometry of the flail swing. The server uses it for damage/particles,
 * the client model uses it to pose the arm and chain, so both always agree.
 */
public final class FlailPose {
    public static final int WINDUP = 20;
    public static final int SWING = 7;
    public static final int RECOVER = 17;
    public static final int TOTAL = WINDUP + SWING + RECOVER;
    public static final int IMPACT_TICK = WINDUP + 4;

    public static final float RAISED = -2.75F;
    public static final float SLAM = -0.95F;

    private FlailPose() {}

    private static float smooth(float p) {
        p = Mth.clamp(p, 0.0F, 1.0F);
        return p * p * (3.0F - 2.0F * p);
    }

    /** Shoulder pitch (radians) for attack time t (ticks + partial), or rest when t &lt; 0. */
    public static float shoulderPitch(float t, float rest) {
        if (t < 0) return rest;
        if (t < WINDUP) return Mth.lerp(smooth(t / WINDUP), rest, RAISED);
        if (t < WINDUP + SWING) {
            float p = (t - WINDUP) / SWING;
            return Mth.lerp(p * p * p, RAISED, SLAM);
        }
        return Mth.lerp(smooth((t - WINDUP - SWING) / RECOVER), SLAM, rest);
    }

    /** How far the chain is stretched out: 0 = limp, 1 = fully extended. */
    public static float chainExtension(float t) {
        if (t < 0) return 0.0F;
        if (t < WINDUP) return Mth.lerp(smooth(t / WINDUP), 0.0F, 0.6F);
        if (t < WINDUP + SWING) return Mth.lerp((t - WINDUP) / SWING, 0.6F, 1.0F);
        return Mth.lerp(smooth((t - WINDUP - SWING) / RECOVER), 1.0F, 0.0F);
    }

    /** Approximate world position of the flail ball. */
    public static Vec3 ballPosition(LivingEntity e, float t) {
        float yaw = e.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        float a = shoulderPitch(t, -0.35F);
        float len = Mth.lerp(chainExtension(t), 2.0F, 3.5F);
        Vec3 shoulder = e.position().add(right.scale(0.32)).add(0, 2.1, 0);
        Vec3 dir = fwd.scale(-Mth.sin(a)).add(0, -Mth.cos(a), 0);
        return shoulder.add(dir.scale(len));
    }
}
