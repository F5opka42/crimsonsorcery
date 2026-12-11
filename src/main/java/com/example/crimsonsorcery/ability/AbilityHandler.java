package com.example.crimsonsorcery.ability;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import org.joml.Vector3f;

import java.util.List;

public class AbilityHandler {
    public static final String FLIGHT_WANTED = "cs_flight_wanted";
    public static final String FLIGHT_GRANTED = "cs_flight_granted";

    private static final DustParticleOptions RED_DUST =
            new DustParticleOptions(new Vector3f(0.85F, 0.03F, 0.15F), 1.4F);
    private static final DustParticleOptions DARK_DUST =
            new DustParticleOptions(new Vector3f(0.35F, 0.0F, 0.08F), 1.8F);

    public static void use(ServerPlayer player, Ability ability) {
        if (!ArmorUtil.hasFullSet(player) || player.isSpectator()) return;

        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        CompoundTag data = player.getPersistentData();
        String key = "cs_cd_" + ability.name();
        long ready = data.getLong(key);

        if (now < ready && !player.isCreative()) {
            long sec = (ready - now + 19) / 20;
            player.displayClientMessage(Component.translatable("message.crimsonsorcery.cooldown", sec), true);
            return;
        }

        switch (ability) {
            case HEX_BOLT -> hexBolt(player, level);
            case TELEKINETIC_WAVE -> telekineticWave(player, level);
            case FLIGHT -> toggleFlight(player);
            case CHAOS_BARRIER -> chaosBarrier(player, level);
            case REALITY_WARP -> realityWarp(player, level);
        }

        if (!player.isCreative()) {
            player.causeFoodExhaustion(ability.exhaustion);
            data.putLong(key, now + ability.cooldown);
        }
    }

    private static DamageSource magic(ServerPlayer p, ServerLevel level) {
        return level.damageSources().indirectMagic(p, p);
    }

    /** Хекс-луч: мгновенный красный луч, наносящий урон и накладывающий проклятие. */
    private static void hexBolt(ServerPlayer p, ServerLevel level) {
        double range = 32;
        Vec3 start = p.getEyePosition();
        Vec3 dir = p.getLookAngle();
        Vec3 end = start.add(dir.scale(range));

        BlockHitResult block = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();

        AABB box = p.getBoundingBox().expandTowards(dir.scale(range)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, p, start, end, box,
                e -> !e.isSpectator() && e.isPickable() && e instanceof LivingEntity);
        if (hit != null) {
            end = hit.getLocation();
            LivingEntity target = (LivingEntity) hit.getEntity();
            target.hurt(magic(p, level), 10.0F);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
        }

        double len = start.distanceTo(end);
        for (double d = 0.8; d < len; d += 0.4) {
            Vec3 pt = start.add(dir.scale(d));
            level.sendParticles(RED_DUST, pt.x, pt.y - 0.15, pt.z, 1, 0.03, 0.03, 0.03, 0);
        }
        level.sendParticles(DARK_DUST, end.x, end.y, end.z, 25, 0.3, 0.3, 0.3, 0.05);
        level.sendParticles(ParticleTypes.ENCHANT, end.x, end.y, end.z, 20, 0.4, 0.4, 0.4, 0.5);
        level.playSound(null, p.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    /** Телекинетическая волна: отбрасывает всех вокруг. */
    private static void telekineticWave(ServerPlayer p, ServerLevel level) {
        double radius = 8;
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                p.getBoundingBox().inflate(radius), e -> e != p && e.isAlive());
        for (LivingEntity e : targets) {
            if (e.distanceTo(p) > radius) continue;
            Vec3 push = e.position().subtract(p.position()).multiply(1, 0, 1);
            if (push.lengthSqr() < 1.0E-4) push = new Vec3(0, 0, 1);
            push = push.normalize().scale(2.0).add(0, 0.6, 0);
            e.setDeltaMovement(push);
            e.hurtMarked = true;
            e.hurt(magic(p, level), 4.0F);
        }
        for (int i = 0; i < 72; i++) {
            double a = Math.toRadians(i * 5);
            for (double r = 1; r <= radius; r += 1.75) {
                level.sendParticles(RED_DUST, p.getX() + Math.cos(a) * r, p.getY() + 0.2,
                        p.getZ() + Math.sin(a) * r, 1, 0, 0.05, 0, 0);
            }
        }
        level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    /** Включение/выключение полёта (двойной прыжок для взлёта). */
    private static void toggleFlight(ServerPlayer p) {
        CompoundTag data = p.getPersistentData();
        boolean now = !data.getBoolean(FLIGHT_WANTED);
        data.putBoolean(FLIGHT_WANTED, now);
        p.displayClientMessage(Component.translatable(
                now ? "message.crimsonsorcery.flight_on" : "message.crimsonsorcery.flight_off"), true);
    }

    /** Хаос-барьер: сопротивление урону и поглощение. */
    private static void chaosBarrier(ServerPlayer p, ServerLevel level) {
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 2));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 3));
        for (int i = 0; i < 60; i++) {
            double a = level.random.nextDouble() * Math.PI * 2;
            double y = level.random.nextDouble() * 2.0;
            level.sendParticles(RED_DUST, p.getX() + Math.cos(a) * 1.3, p.getY() + y,
                    p.getZ() + Math.sin(a) * 1.3, 1, 0, 0, 0, 0);
        }
        level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    /** Искажение реальности: случайные эффекты и телепорт для всех вокруг. */
    private static void realityWarp(ServerPlayer p, ServerLevel level) {
        double radius = 12;
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                p.getBoundingBox().inflate(radius), e -> e != p && e.isAlive());
        for (LivingEntity e : targets) {
            e.hurt(magic(p, level), 6.0F);
            switch (level.random.nextInt(4)) {
                case 0 -> e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 100, 1));
                case 1 -> {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                }
                case 2 -> {
                    double dx = e.getX() + Mth.nextDouble(level.random, -10, 10);
                    double dz = e.getZ() + Mth.nextDouble(level.random, -10, 10);
                    e.randomTeleport(dx, e.getY(), dz, true);
                }
                default -> {
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2));
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                }
            }
        }
        for (int i = 0; i < 200; i++) {
            double a = i * 0.35;
            double r = 0.5 + i * 0.06;
            level.sendParticles(i % 2 == 0 ? RED_DUST : DARK_DUST, p.getX() + Math.cos(a) * r,
                    p.getY() + 0.1 + i * 0.012, p.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX(), p.getY() + 1, p.getZ(), 80, 1.0, 1.0, 1.0, 0.2);
        level.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.7F, 1.6F);
    }
}
