package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
        }
    }

    static ParticleOptions particles(Spell spell) {
        return switch (spell) {
            case WATER_BALL, WATER_SPEAR -> ParticleTypes.SPLASH;
            case FIRE_BALL -> ParticleTypes.FLAME;
            case STONE_BULLET, STONE_WALL, STONE_DOME -> ParticleTypes.CRIT;
            case WIND_GUST -> ParticleTypes.CLOUD;
            case MANA_BURST, MANA_STREAM -> ParticleTypes.END_ROD;
        };
    }

    private static void bolt(ServerPlayer player, ParticleOptions particles, double range, float damage,
                             int fireSeconds, double knockback) {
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

    private static void burst(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4),
                target -> target != player && target.distanceToSqr(player) <= 16 && player.hasLineOfSight(target))) {
            if (target.hurt(level.damageSources().indirectMagic(player, player), CharacterProfiles.damage(player, 5))) {
                Vec3 away = target.position().subtract(player.position()).normalize();
                target.push(away.x * 1.4, 0.45, away.z * 1.4);
                target.hurtMarked = true;
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(0.5), player.getZ(),
                75, 1.4, 0.35, 1.4, 0.12);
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
