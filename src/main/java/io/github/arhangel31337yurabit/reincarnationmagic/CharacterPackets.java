package io.github.arhangel31337yurabit.reincarnationmagic;

import java.util.Optional;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

final class CharacterPackets {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(ReincarnationMagic.ID, "character"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private CharacterPackets() {}

    static void register() {
        CHANNEL.registerMessage(0, Save.class, (msg, buffer) -> {
            buffer.writeVarInt(msg.menuId());
            buffer.writeVarInt(msg.profile());
        }, buffer -> new Save(buffer.readVarInt(), buffer.readVarInt()), (msg, context) -> {
            var network = context.get();
            network.enqueueWork(() -> {
                ServerPlayer player = network.getSender();
                CharacterProfile profile = CharacterProfile.decode(msg.profile());
                if (profile != null && player != null && player.containerMenu instanceof CharacterMenu menu
                        && menu.containerId == msg.menuId() && menu.stillValid(player)) {
                    player.closeContainer();
                    CharacterProfiles.save(player, profile);
                }
            });
            network.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Skin.class, (msg, buffer) -> {
            buffer.writeUUID(msg.player());
            buffer.writeVarInt(msg.profile());
        }, buffer -> new Skin(buffer.readUUID(), buffer.readVarInt()), (msg, context) -> {
            var network = context.get();
            network.enqueueWork(() -> ClientProfiles.put(msg.player(), msg.profile()));
            network.setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static void save(int menu, CharacterProfile profile) {
        CHANNEL.sendToServer(new Save(menu, profile.packed()));
    }

    static void updateTracking(ServerPlayer player, CharacterProfile profile) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new Skin(player.getUUID(), profile.packed()));
    }

    static void updateViewer(ServerPlayer viewer, ServerPlayer player, CharacterProfile profile) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), new Skin(player.getUUID(), profile.packed()));
    }

    private record Save(int menuId, int profile) {}
    private record Skin(UUID player, int profile) {}
}
