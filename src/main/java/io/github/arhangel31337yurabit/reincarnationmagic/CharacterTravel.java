package io.github.arhangel31337yurabit.reincarnationmagic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.phys.Vec3;

final class CharacterTravel {
    private static final ResourceKey<Level> WHITE = ResourceKey.create(Registries.DIMENSION, id("white_space"));
    private static final int ROOM_SPACING = 96;
    private static final String RETURN = ReincarnationMagic.ID + ":white_return";
    private static final Map<UUID, Invite> INVITES = new HashMap<>();

    private CharacterTravel() {}

    static void start(ServerPlayer player, CharacterProfile profile) {
        ServerLevel level = player.serverLevel();
        if (level.dimension() == Level.OVERWORLD && usesContinents(level)) {
            BlockPos destination = switch (profile.origin()) {
                case RUDEUS -> findSettlement(level, player.blockPosition(), "buena");
                case LAPLACE -> findSettlement(level, player.blockPosition(), "superd_camp");
                case NONE -> null;
            };
            if (destination == null) {
                var tag = TagKey.create(Registries.BIOME, id("regions/" + profile.race().region));
                var nearest = level.findClosestBiome3d(biome -> biome.is(tag), player.blockPosition(), 6400, 64, 64);
                destination = nearest == null ? null : safeSurface(level, nearest.getFirst());
            }
            if (destination != null) {
                player.teleportTo(level, destination.getX() + 0.5, destination.getY(), destination.getZ() + 0.5,
                        player.getYRot(), player.getXRot());
            }
        }
        if (profile.hitogami()) {
            enter(player);
        }
    }

    private static BlockPos findSettlement(ServerLevel level, BlockPos from, String name) {
        BlockPos structure = level.findNearestMapStructure(TagKey.create(Registries.STRUCTURE, id(name)), from, 64, false);
        return structure == null ? null : safeSurface(level, structure.offset(11, 0, 11));
    }

    private static boolean usesContinents(ServerLevel level) {
        var preset = level.registryAccess().registryOrThrow(Registries.WORLD_PRESET).get(id("continents"));
        if (preset == null || !(level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator current)) {
            return false;
        }
        var expected = (NoiseBasedChunkGenerator) preset.overworld().orElseThrow().generator();
        return current.generatorSettings().equals(expected.generatorSettings())
                && current.getBiomeSource().possibleBiomes().equals(expected.getBiomeSource().possibleBiomes());
    }

    private static BlockPos safeSurface(ServerLevel level, BlockPos center) {
        for (BlockPos candidate : BlockPos.spiralAround(center, 24, net.minecraft.core.Direction.EAST,
                net.minecraft.core.Direction.SOUTH)) {
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, candidate);
            if (surface.getY() >= level.getSeaLevel() && level.getWorldBorder().isWithinBounds(surface)
                    && level.isEmptyBlock(surface) && level.isEmptyBlock(surface.above())
                    && level.getFluidState(surface.below()).isEmpty()
                    && level.getBlockState(surface.below()).isFaceSturdy(level, surface.below(), net.minecraft.core.Direction.UP)
                    && !level.getBlockState(surface.below()).is(Blocks.POWDER_SNOW)
                    && !level.getBlockState(surface.below()).is(Blocks.MAGMA_BLOCK)) {
                return surface;
            }
        }
        return null;
    }

    static boolean enter(ServerPlayer player) {
        if (!CharacterProfiles.hasHitogami(player) || player.level().dimension() == WHITE || player.isSpectator()) {
            return tell(player, "enter_denied");
        }
        return teleportToWhite(player, room(player.getUUID()));
    }

    static boolean invite(ServerPlayer host, ServerPlayer target) {
        if (!CharacterProfiles.hasHitogami(host) || host.level().dimension() != WHITE
                || !inHomeRoom(host) || host == target || target.level().dimension() == WHITE || target.isSpectator()) {
            return tell(host, "invite_denied");
        }
        INVITES.put(target.getUUID(), new Invite(host.getUUID(), host.server.overworld().getGameTime() + 1200));
        target.sendSystemMessage(Component.translatable("character.reincarnation_magic.white.invited", host.getDisplayName())
                .append(Component.translatable("character.reincarnation_magic.white.accept_button").withStyle(style ->
                        style.withColor(ChatFormatting.AQUA).withUnderlined(true)
                                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                                        "/character accept " + host.getGameProfile().getName())))));
        return tell(host, "invite_sent");
    }

    static boolean accept(ServerPlayer player, String hostName) {
        Invite invite = INVITES.get(player.getUUID());
        if (invite == null || invite.expires() < player.server.overworld().getGameTime()
                || player.level().dimension() == WHITE || player.isSpectator()) {
            return tell(player, "invite_expired");
        }
        ServerPlayer host = player.server.getPlayerList().getPlayer(invite.host());
        if (host == null || !hostName.equalsIgnoreCase(host.getGameProfile().getName())
                || !CharacterProfiles.hasHitogami(host) || host.level().dimension() != WHITE || !inHomeRoom(host)) {
            return tell(player, "invite_expired");
        }
        INVITES.remove(player.getUUID());
        return teleportToWhite(player, room(host.getUUID()));
    }

    static boolean leave(ServerPlayer player) {
        if (player.level().dimension() != WHITE) {
            return tell(player, "leave_denied");
        }
        CompoundTag location = player.getPersistentData().getCompound(RETURN);
        ResourceLocation id = ResourceLocation.tryParse(location.getString("level"));
        ServerLevel returnLevel = id == null ? null : player.server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (returnLevel == null || returnLevel.dimension() == WHITE) {
            returnLevel = player.server.overworld();
            BlockPos spawn = returnLevel.getSharedSpawnPos();
            player.teleportTo(returnLevel, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, 0, 0);
        } else {
            player.teleportTo(returnLevel, location.getDouble("x"), location.getDouble("y"),
                    location.getDouble("z"), location.getFloat("yaw"), location.getFloat("pitch"));
        }
        player.getPersistentData().remove(RETURN);
        return true;
    }

    static boolean say(ServerPlayer player, String message) {
        if (player.level().dimension() != WHITE) {
            return tell(player, "say_denied");
        }
        Component line = Component.translatable("character.reincarnation_magic.white.private_chat",
                player.getDisplayName(), Component.literal(message));
        BlockPos room = currentRoom(player);
        for (ServerPlayer listener : player.serverLevel().players()) {
            if (currentRoom(listener).equals(room)) {
                listener.sendSystemMessage(line);
            }
        }
        return true;
    }

    private static BlockPos currentRoom(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        return new BlockPos(Math.floorDiv(pos.getX() + ROOM_SPACING / 2, ROOM_SPACING), 0,
                Math.floorDiv(pos.getZ() + ROOM_SPACING / 2, ROOM_SPACING));
    }

    static void clearInvite(UUID player) {
        INVITES.remove(player);
        INVITES.values().removeIf(invite -> invite.host().equals(player));
    }

    private static boolean teleportToWhite(ServerPlayer player, BlockPos center) {
        ServerLevel level = player.server.getLevel(WHITE);
        if (level == null) {
            return tell(player, "enter_denied");
        }
        CompoundTag location = new CompoundTag();
        location.putString("level", player.level().dimension().location().toString());
        location.putDouble("x", player.getX());
        location.putDouble("y", player.getY());
        location.putDouble("z", player.getZ());
        location.putFloat("yaw", player.getYRot());
        location.putFloat("pitch", player.getXRot());
        player.getPersistentData().put(RETURN, location);

        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, 0, -4), center.offset(4, 0, 4))) {
            if (level.isEmptyBlock(pos)) {
                level.setBlockAndUpdate(pos, Blocks.SMOOTH_QUARTZ.defaultBlockState());
            }
            if (Math.abs(pos.getX() - center.getX()) == 4 || Math.abs(pos.getZ() - center.getZ()) == 4) {
                for (int height = 1; height <= 2; height++) {
                    if (level.isEmptyBlock(pos.above(height))) {
                        level.setBlockAndUpdate(pos.above(height), Blocks.BARRIER.defaultBlockState());
                    }
                }
            }
        }
        player.teleportTo(level, center.getX() + 0.5, center.getY() + 1, center.getZ() + 0.5, 0, 0);
        return tell(player, "arrived");
    }

    private static boolean inHomeRoom(ServerPlayer player) {
        return player.position().distanceToSqr(Vec3.atCenterOf(room(player.getUUID()))) < 64;
    }

    private static BlockPos room(UUID host) {
        long room = (host.getLeastSignificantBits() ^ host.getMostSignificantBits()) & 0x3FFFFFFFL;
        return new BlockPos((int) (room & 0x7FFF) * ROOM_SPACING, 80, (int) (room >> 15) * ROOM_SPACING);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ReincarnationMagic.ID, path);
    }

    private static boolean tell(ServerPlayer player, String message) {
        player.sendSystemMessage(CharacterProfile.label("white", message));
        return message.equals("arrived") || message.equals("invite_sent");
    }

    private record Invite(UUID host, long expires) {}
}
