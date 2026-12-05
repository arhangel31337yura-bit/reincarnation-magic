package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

final class SpellEffects {
    private SpellEffects() {}

    static void release(ServerPlayer player, Spell spell) {
        switch (spell) {
            case WATER_BALL -> WaterBall.launch(player);
            case WATER_SPEAR -> bolt(player, ParticleTypes.SPLASH, 24, 8, 0, 0);
            case FIRE_BALL -> bolt(player, ParticleTypes.FLAME, 20, 6, 4, 0);
            case STONE_BULLET -> bolt(player, ParticleTypes.CRIT, 28, 9, 0, 0);
            case STONE_WALL -> wall(player);
            case STONE_DOME -> dome(player);
            case WIND_GUST -> bolt(player, ParticleTypes.CLOUD, 12, 2, 0, 1.8);
            case MANA_BURST -> burst(player);
            case MANA_STREAM -> bolt(player, ParticleTypes.END_ROD, 26, 12, 0, 0.6);
            case FROST_RAY -> bolt(player, ParticleTypes.SNOWFLAKE, 18, 5, 0, 0, MobEffects.MOVEMENT_SLOWDOWN);
            case TIDAL_WAVE -> pulse(player, ParticleTypes.SPLASH, 6, 5, 0, 1.7);
            case WATER_VEIL -> effect(player, MobEffects.WATER_BREATHING, 600, 0, ParticleTypes.BUBBLE_POP);
            case EMBER_BOLT -> bolt(player, ParticleTypes.SMALL_FLAME, 12, 3, 2, 0);
            case FIRE_RING -> pulse(player, ParticleTypes.FLAME, 4, 5, 5, 0);
            case SUN_LANCE -> bolt(player, ParticleTypes.SOUL_FIRE_FLAME, 32, 13, 6, 0);
            case WARMTH -> effect(player, MobEffects.FIRE_RESISTANCE, 500, 0, ParticleTypes.FLAME);
            case STONE_SPIRE -> spire(player);
            case TECTONIC_PULSE -> pulse(player, ParticleTypes.CRIT, 5, 9, 0, 0.65);
            case WIND_BLADE -> bolt(player, ParticleTypes.SWEEP_ATTACK, 25, 7, 0, 0);
            case TAILWIND -> effect(player, MobEffects.MOVEMENT_SPEED, 240, 1, ParticleTypes.CLOUD);
            case FEATHERFALL -> effect(player, MobEffects.SLOW_FALLING, 360, 0, ParticleTypes.CLOUD);
            case CYCLONE -> pulse(player, ParticleTypes.CLOUD, 5, 4, 0, 2.2);
            case ARCANE_DART -> bolt(player, ParticleTypes.WITCH, 22, 6, 0, 0);
            case MANA_WARD -> effect(player, MobEffects.DAMAGE_RESISTANCE, 220, 0, ParticleTypes.END_ROD);
            case BLINK -> blink(player);
            case MEND -> {
                player.heal(5);
                aura(player, ParticleTypes.HEART);
            }
            case RENEWAL -> effect(player, MobEffects.REGENERATION, 160, 1, ParticleTypes.HAPPY_VILLAGER);
            case PURIFY -> {
                player.getActiveEffects().stream().map(MobEffectInstance::getEffect)
                        .filter(effect -> effect.getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL)
                        .toList().forEach(player::removeEffect);
                aura(player, ParticleTypes.HAPPY_VILLAGER);
            }
            case BLESSING -> effect(player, MobEffects.ABSORPTION, 600, 1, ParticleTypes.HEART);
            case GROUP_HEAL -> {
                for (ServerPlayer ally : player.serverLevel().players()) {
                    if (ally.distanceToSqr(player) <= 36 && player.hasLineOfSight(ally) && !ally.isSpectator()) {
                        ally.heal(7);
                        aura(ally, ParticleTypes.HEART);
                    }
                }
            }
        }
    }

    private static void bolt(ServerPlayer player, ParticleOptions particles, double range, float damage,
                             int fireSeconds, double knockback) {
        bolt(player, particles, range, damage, fireSeconds, knockback, null);
    }

    private static void bolt(ServerPlayer player, ParticleOptions particles, double range, float damage,
                             int fireSeconds, double knockback, MobEffect debuff) {
        ServerLevel level = player.serverLevel();
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        Vec3 end = level.clip(new ClipContext(start, start.add(direction.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(level, player, start, end,
                new AABB(start, end).inflate(1.0), target -> target instanceof LivingEntity && target.isPickable(),
                0.15F);
        if (hit != null) {
            end = hit.getLocation();
            Entity target = hit.getEntity();
            if (target.hurt(level.damageSources().indirectMagic(player, player), CharacterProfiles.damage(player, damage))) {
                if (fireSeconds > 0) {
                    target.setSecondsOnFire(fireSeconds);
                }
                if (debuff != null && target instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(debuff, 120, 1), player);
                }
                if (knockback > 0) {
                    target.push(direction.x * knockback, 0.35, direction.z * knockback);
                    target.hurtMarked = true;
                }
            }
        }

        double distance = start.distanceTo(end);
        for (double step = 0.4; step < distance; step += 0.55) {
            Vec3 point = start.add(direction.scale(step));
            level.sendParticles(particles, point.x, point.y, point.z, 1, 0, 0, 0, 0);
        }
        level.sendParticles(particles, end.x, end.y, end.z, 8, 0.12, 0.12, 0.12, 0.025);
    }

    private static void aura(ServerPlayer player, ParticleOptions particles) {
        player.serverLevel().sendParticles(particles, player.getX(), player.getY(0.65), player.getZ(),
                18, 0.42, 0.48, 0.42, 0.025);
    }

    private static void effect(ServerPlayer player, MobEffect effect, int ticks, int amplifier, ParticleOptions particles) {
        player.addEffect(new MobEffectInstance(effect, ticks, amplifier));
        aura(player, particles);
    }

    private static void blink(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 start = player.position();
        Vec3 direction = player.getLookAngle();
        Vec3 eyes = player.getEyePosition();
        Vec3 edge = level.clip(new ClipContext(eyes, eyes.add(direction.scale(8)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        for (double distance = eyes.distanceTo(edge) - 0.55; distance > 0.75; distance -= 0.5) {
            Vec3 spot = start.add(direction.scale(distance));
            BlockPos pos = BlockPos.containing(spot);
            if (level.hasChunkAt(pos) && !level.isOutsideBuildHeight(pos) && level.getWorldBorder().isWithinBounds(pos)
                    && level.noCollision(player, player.getBoundingBox().move(spot.subtract(start)))
                    && level.getFluidState(pos).isEmpty()) {
                aura(player, ParticleTypes.PORTAL);
                player.teleportTo(spot.x, spot.y, spot.z);
                aura(player, ParticleTypes.PORTAL);
                break;
            }
        }
    }

    private static void spire(ServerPlayer player) {
        BlockPos base = player.blockPosition().relative(player.getDirection(), 3);
        for (int height = 0; height < 4; height++) {
            placeStone(player, base.above(height));
        }
    }

    private static void burst(ServerPlayer player) {
        pulse(player, ParticleTypes.END_ROD, 4, 5, 0, 1.4);
    }

    private static void pulse(ServerPlayer player, ParticleOptions particles, double range,
                              float damage, int fire, double knockback) {
        ServerLevel level = player.serverLevel();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
                target -> target != player && target.distanceToSqr(player) <= range * range && player.hasLineOfSight(target))) {
            if (target.hurt(level.damageSources().indirectMagic(player, player), CharacterProfiles.damage(player, damage))) {
                if (fire > 0) {
                    target.setSecondsOnFire(fire);
                }
                if (knockback > 0) {
                    Vec3 away = target.position().subtract(player.position()).normalize();
                    target.push(away.x * knockback, 0.25 + knockback * 0.1, away.z * knockback);
                    target.hurtMarked = true;
                }
            }
        }
        level.sendParticles(particles, player.getX(), player.getY(0.5), player.getZ(),
                60, range * 0.3, 0.35, range * 0.3, 0.1);
    }

    private static void wall(ServerPlayer player) {
        Direction forward = player.getDirection();
        Direction side = forward.getClockWise();
        BlockPos center = player.blockPosition().relative(forward, 2);
        for (int offset = -1; offset <= 1; offset++) {
            for (int height = 0; height <= 1; height++) {
                placeStone(player, center.relative(side, offset).above(height));
            }
        }
    }

    private static void dome(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.max(Math.abs(x), Math.abs(z)) == 2) {
                    placeStone(player, center.offset(x, 0, z));
                    placeStone(player, center.offset(x, 1, z));
                } else {
                    placeStone(player, center.offset(x, 2, z));
                }
            }
        }
    }

    private static void placeStone(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        if (!WaterBall.canModify(level, player, pos) || !level.isEmptyBlock(pos)
                || !level.getEntities(player, new AABB(pos), entity -> !entity.isSpectator()).isEmpty()) {
            return;
        }
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        Block stone = ReincarnationMagic.CONJURED_STONE.get();
        if (level.setBlock(pos, stone.defaultBlockState(), Block.UPDATE_CLIENTS)) {
            if (ForgeEventFactory.onBlockPlace(player, snapshot, Direction.UP)) {
                snapshot.restore(true, false);
            } else {
                level.updateNeighborsAt(pos, stone);
            }
        }
    }
}
