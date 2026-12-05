package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;

public final class WaterBall extends ThrowableItemProjectile {
    private static final float DAMAGE = 6.0F;
    private static final int MAX_FLIGHT_TICKS = 40;

    public WaterBall(EntityType<? extends WaterBall> type, Level level) {
        super(type, level);
    }

    static void launch(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        WaterBall ball = new WaterBall(ReincarnationMagic.WATER_BALL.get(), level);
        ball.setOwner(player);
        ball.setPos(player.getX(), player.getEyeY() - 0.12, player.getZ());
        ball.setNoGravity(true);
        ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 1.45F, 0);
        level.addFreshEntity(ball);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.HEART_OF_THE_SEA;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level && !isRemoved()) {
            if (tickCount >= MAX_FLIGHT_TICKS) {
                discard();
                return;
            }
            level.sendParticles(ParticleTypes.SPLASH, getX(), getY(), getZ(), 3, 0.08, 0.08, 0.08, 0.02);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        if (getOwner() instanceof ServerPlayer player && player.serverLevel() == level && player.isAlive()) {
            if (hit instanceof EntityHitResult entityHit) {
                entityHit.getEntity().hurt(damageSources().thrown(this, player), CharacterProfiles.damage(player, DAMAGE));
                placeWater(level, player, BlockPos.containing(hit.getLocation()), Direction.UP);
            } else if (hit instanceof BlockHitResult blockHit) {
                BlockPos pos = blockHit.getBlockPos();
                if (breakBlock(level, player, pos)) {
                    placeWater(level, player, pos, blockHit.getDirection());
                }
            }
        }

        Vec3 impact = hit.getLocation();
        level.sendParticles(ParticleTypes.SPLASH, impact.x, impact.y, impact.z, 22, 0.25, 0.25, 0.25, 0.1);
        discard();
    }

    private boolean breakBlock(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (!canModify(level, player, pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0
                || ForgeHooks.onBlockBreakEvent(level, player.gameMode.getGameModeForPlayer(), player, pos) == -1) {
            return false;
        }
        return level.destroyBlock(pos, !player.isCreative(), this);
    }

    private static void placeWater(ServerLevel level, ServerPlayer player, BlockPos pos, Direction face) {
        if (level.dimensionType().ultraWarm() || !canModify(level, player, pos) || !level.isEmptyBlock(pos)) {
            return;
        }

        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS)) {
            if (ForgeEventFactory.onBlockPlace(player, snapshot, face)) {
                snapshot.restore(true, false);
            } else {
                level.updateNeighborsAt(pos, Blocks.WATER);
            }
        }
    }

    static boolean canModify(ServerLevel level, ServerPlayer player, BlockPos pos) {
        return level.hasChunkAt(pos) && !level.isOutsideBuildHeight(pos)
                && level.getWorldBorder().isWithinBounds(pos) && level.mayInteract(player, pos)
                && player.getAbilities().mayBuild;
    }
}
