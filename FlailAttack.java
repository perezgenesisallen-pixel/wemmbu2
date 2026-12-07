package com.wemmbudweller.entity.ability;

import com.wemmbudweller.config.WemmbuConfig;
import com.wemmbudweller.entity.WemmbuDwellerEntity;
import com.wemmbudweller.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Server-side controller of the 3-phase flail attack. The attack tick is synced for the client animation. */
public final class FlailAttack {
    private static final DustParticleOptions TRAIL = new DustParticleOptions(new Vector3f(0.55F, 0.2F, 1.0F), 1.2F);
    private int tick = -1;
    private int cooldown = 20;

    public boolean isActive() { return tick >= 0; }

    public boolean ready() { return tick < 0 && cooldown <= 0; }

    public void start() {
        if (ready()) tick = 0;
    }

    public void cancel(WemmbuDwellerEntity mob) {
        tick = -1;
        mob.setAttackTick(-1);
    }

    public void tick(ServerLevel level, WemmbuDwellerEntity mob, LivingEntity target) {
        if (tick < 0) {
            if (cooldown > 0) cooldown--;
            return;
        }
        tick++;
        mob.setAttackTick(tick);
        mob.getNavigation().stop();
        mob.setDeltaMovement(mob.getDeltaMovement().multiply(0.0, 1.0, 0.0));

        if (target != null && tick < FlailPose.WINDUP - 2) {
            mob.faceTowards(target);
        }
        if (tick == 1) {
            level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), ModSounds.FLAIL_RATTLE.get(), SoundSource.HOSTILE, 1.4F, 0.8F + level.random.nextFloat() * 0.2F);
        }
        if (tick == FlailPose.WINDUP) {
            level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), ModSounds.FLAIL_SWING.get(), SoundSource.HOSTILE, 1.5F, 0.7F);
        }
        if (tick >= 3 && tick <= FlailPose.IMPACT_TICK) {
            Vec3 p = FlailPose.ballPosition(mob, tick);
            level.sendParticles(TRAIL, p.x, p.y, p.z, 3, 0.12, 0.12, 0.12, 0.0);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.01);
            if (tick % 2 == 0) level.sendParticles(ParticleTypes.SQUID_INK, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0.0);
        }
        if (tick == FlailPose.IMPACT_TICK) impact(level, mob);
        if (tick >= FlailPose.TOTAL) {
            tick = -1;
            cooldown = WemmbuConfig.FLAIL_COOLDOWN.get();
            mob.setAttackTick(-1);
        }
    }

    private void impact(ServerLevel level, WemmbuDwellerEntity mob) {
        float yaw = mob.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 center = mob.position().add(fwd.scale(2.9));
        level.playSound(null, center.x, center.y, center.z, ModSounds.FLAIL_SLAM.get(), SoundSource.HOSTILE, 2.0F, 0.85F + level.random.nextFloat() * 0.2F);
        BlockPos below = BlockPos.containing(center).below();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(below)), center.x, center.y + 0.1, center.z, 40, 1.0, 0.1, 1.0, 0.25);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y + 0.3, center.z, 20, 0.8, 0.2, 0.8, 0.06);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 0.5, center.z, 20, 0.8, 0.4, 0.8, 0.3);

        double reach = WemmbuConfig.FLAIL_REACH.get();
        AABB box = new AABB(center, center).inflate(2.4, 1.8, 2.4);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != mob && e.isAlive()
                && !(e instanceof WemmbuDwellerEntity))) {
            Vec3 to = victim.position().subtract(mob.position());
            double flat = Math.sqrt(to.x * to.x + to.z * to.z);
            if (flat > reach + 1.2) continue;
            if (flat > 0.8 && (to.x * fwd.x + to.z * fwd.z) / flat < 0.1) continue; // behind him
            victim.hurt(level.damageSources().mobAttack(mob), WemmbuConfig.FLAIL_DAMAGE.get().floatValue());
            victim.knockback(WemmbuConfig.FLAIL_KNOCKBACK.get(), mob.getX() - victim.getX(), mob.getZ() - victim.getZ());
            victim.hurtMarked = true;
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
        }
    }
}
