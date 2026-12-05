package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

final class AtlasMenu extends AbstractContainerMenu {
    static final int GRID = 49;
    static final int[] SCALES = {32, 128, 512};

    final int scale;
    final byte[] map;
    private final int openedAt;

    AtlasMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, buffer.readVarInt(), buffer.readByteArray(GRID * GRID), 0);
    }

    private AtlasMenu(int id, int scale, byte[] map, int openedAt) {
        super(ReincarnationMagic.ATLAS_MENU.get(), id);
        this.scale = scale;
        this.map = map;
        this.openedAt = openedAt;
    }

    static void open(ServerPlayer player, int scale) {
        if (player.isSpectator() || player.level().dimension() != Level.OVERWORLD) {
            player.displayClientMessage(Component.translatable("atlas.reincarnation_magic.overworld"), true);
            return;
        }
        byte[] map = sample(player, SCALES[scale]);
        var provider = new SimpleMenuProvider((id, inventory, owner) -> new AtlasMenu(id, scale, map, player.tickCount),
                Component.translatable("atlas.reincarnation_magic.title"));
        NetworkHooks.openScreen(player, provider, buffer -> {
            buffer.writeVarInt(scale);
            buffer.writeByteArray(map);
        });
    }

    private static byte[] sample(ServerPlayer player, int spacing) {
        var source = player.serverLevel().getChunkSource();
        var biomes = source.getGenerator().getBiomeSource();
        var sampler = source.randomState().sampler();
        var center = player.blockPosition();
        Region[] regions = Region.values();
        byte[] result = new byte[GRID * GRID];
        for (int z = 0; z < GRID; z++) {
            for (int x = 0; x < GRID; x++) {
                var biome = biomes.getNoiseBiome(QuartPos.fromBlock(center.getX() + (x - GRID / 2) * spacing),
                        QuartPos.fromBlock(72), QuartPos.fromBlock(center.getZ() + (z - GRID / 2) * spacing), sampler);
                int type = biome.is(BiomeTags.IS_OCEAN) ? 0 : 6;
                if (type != 0) {
                    for (int index = 1; index < regions.length - 1; index++) {
                        if (biome.is(regions[index].tag)) {
                            type = index;
                            break;
                        }
                    }
                }
                result[z * GRID + x] = (byte) type;
            }
        }
        return result;
    }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (!(player instanceof ServerPlayer serverPlayer) || index < 0 || index >= SCALES.length
                || index == scale || player.tickCount < openedAt + 8) {
            return false;
        }
        open(serverPlayer, index);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) { return player.isAlive() && !player.isSpectator(); }

    enum Region {
        OCEAN("ocean", 0x285A76), CENTRAL("central", 0x9CC575), DEMON("demon", 0xCF8865),
        MILLIS("millis", 0x497D66), BEGARITT("begaritt", 0xE2B96D), HEAVEN("heaven", 0xD5DFE8), OTHER("other", 0x879078);

        final String id;
        final int color;
        final TagKey<net.minecraft.world.level.biome.Biome> tag;

        Region(String id, int color) {
            this.id = id;
            this.color = color | 0xFF000000;
            tag = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(ReincarnationMagic.ID, "regions/" + id));
        }

        Component title() { return Component.translatable("atlas.reincarnation_magic." + id); }
    }
}
