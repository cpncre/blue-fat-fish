package com.deepseek.fish;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 自定义爆炸：
 * - 范围、最大伤害可控；
 * - 可选择是否破坏方块（破坏时借用原版爆炸，但关闭其自身对实体的伤害，实体效果由这里统一处理）；
 * - 可选择不伤害玩家、但仍把玩家按末影龙击退的 5 倍推开；
 * - 可选择生成火焰、对玩家与指定目标追加一段岩浆伤害；
 * - 支持自定义击退倍率（如钢盔大肥鱼的 12 倍 TNT 推力）。
 */
public final class FishExplosion {
    /** 烈焰弹（火焰弹）的爆炸范围。 */
    public static final float FIRE_CHARGE_RADIUS = 2.0F;
    /** TNT 的爆炸范围。 */
    public static final float TNT_RADIUS = 8.0F;
    /** 对玩家的击退 = 末影龙击退 × 5。 */
    public static final double DRAGON_PUSH_MULTIPLIER = 5.0;

    public static void explode(ServerLevel level, Entity owner, double x, double y, double z,
                               float radius, float maxDamage, boolean breakBlocks, boolean fire,
                               boolean damagePlayers, boolean lavaDamage, Entity exclude,
                               LivingEntity lavaTarget, boolean dragonPushPlayers, float knockbackScale) {
        if (breakBlocks) {
            // 只让原版爆炸负责破坏方块与爆炸特效；damagesEntities=false 表示它不打实体。
            level.explode(owner, level.damageSources().explosion(owner, owner),
                new SimpleExplosionDamageCalculator(true, false, Optional.of(0.0F), Optional.empty()),
                x, y, z, radius / 2.0F, fire, Level.ExplosionInteraction.TNT);
        } else {
            ParticleOptions particle = radius >= 6.0F ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION;
            level.sendParticles(particle, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            if (fire) {
                level.sendParticles(ParticleTypes.FLAME, x, y, z, 24, radius * 0.3, radius * 0.3, radius * 0.3, 0.05);
            }
            Holder<SoundEvent> sound = SoundEvents.GENERIC_EXPLODE;
            level.playSound(null, x, y, z, sound, SoundSource.BLOCKS,
                radius >= 6.0F ? 4.0F : 1.5F, radius >= 6.0F ? 0.8F : 1.2F);
        }

        DamageSource source = level.damageSources().explosion(owner, owner);
        AABB box = new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity entity : entities) {
            if (entity.isRemoved() || entity == exclude) {
                continue;
            }
            double dx = entity.getX() - x;
            double dy = entity.getY() + entity.getBbHeight() * 0.5 - y;
            double dz = entity.getZ() - z;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist > radius) {
                continue;
            }
            double factor = 1.0 - dist / radius;
            if (factor <= 0.0) {
                continue;
            }
            boolean isPlayer = entity instanceof Player;
            boolean creative = isPlayer && (((Player) entity).isCreative() || ((Player) entity).isSpectator());
            if ((!isPlayer || damagePlayers) && !creative) {
                entity.hurtServer(level, source, (float) (maxDamage * factor));
            }
            if (fire) {
                entity.igniteForSeconds(5.0F);
            }
            if (isPlayer && dragonPushPlayers) {
                if (!creative) {
                    pushLikeEnderDragon(entity, x, z);
                }
            } else {
                double nx = dist < 1.0E-4 ? 0.0 : dx / dist;
                double nz = dist < 1.0E-4 ? 0.0 : dz / dist;
                entity.knockback(0.9 * factor * knockbackScale, nx, nz, source, 0.0F);
            }
        }

        if (lavaDamage) {
            DamageSource lava = level.damageSources().lava();
            for (LivingEntity entity : entities) {
                if (entity.isRemoved() || entity == exclude) {
                    continue;
                }
                boolean isPlayer = entity instanceof Player;
                if (!isPlayer && entity != lavaTarget) {
                    continue;
                }
                if (isPlayer && (((Player) entity).isCreative() || ((Player) entity).isSpectator())) {
                    continue;
                }
                double dx = entity.getX() - x;
                double dy = entity.getY() + entity.getBbHeight() * 0.5 - y;
                double dz = entity.getZ() - z;
                if (dx * dx + dy * dy + dz * dz > radius * radius) {
                    continue;
                }
                entity.hurtServer(level, lava, 4.0F);
                entity.igniteForSeconds(5.0F);
            }
        }

        if (fire && !breakBlocks) {
            placeFire(level, x, y, z, radius);
        }
    }

    /** 复刻末影龙撞人时的推力 (dx/len*4, 0.2, dz/len*4)，整体放大 5 倍。 */
    private static void pushLikeEnderDragon(LivingEntity entity, double x, double z) {
        double px = entity.getX() - x;
        double pz = entity.getZ() - z;
        double len = Math.max(px * px + pz * pz, 0.1);
        entity.push(new Vec3(px / len * 4.0 * DRAGON_PUSH_MULTIPLIER,
            0.2 * DRAGON_PUSH_MULTIPLIER,
            pz / len * 4.0 * DRAGON_PUSH_MULTIPLIER));
    }

    private static void placeFire(ServerLevel level, double x, double y, double z, float radius) {
        RandomSource random = level.getRandom();
        int attempts = Math.min(96, (int) (radius * 16.0F));
        for (int i = 0; i < attempts; i++) {
            double ox = (random.nextDouble() - 0.5) * radius * 1.8;
            double oz = (random.nextDouble() - 0.5) * radius * 1.8;
            if (ox * ox + oz * oz > radius * radius * 0.81) {
                continue;
            }
            BlockPos base = BlockPos.containing(x + ox, y, z + oz);
            for (int k = 2; k >= -3; k--) {
                BlockPos pos = base.offset(0, k, 0);
                if (level.getBlockState(pos).isAir()) {
                    BlockPos below = pos.below();
                    if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                        level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
                        break;
                    }
                }
            }
        }
    }

    private FishExplosion() {
    }
}
