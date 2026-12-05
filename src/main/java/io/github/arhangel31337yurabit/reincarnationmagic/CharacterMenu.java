package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

final class CharacterMenu extends AbstractContainerMenu {
    CharacterMenu(int id, Inventory inventory) {
        super(ReincarnationMagic.CHARACTER_MENU.get(), id);
    }

    static void open(ServerPlayer player) {
        if (player.isAlive() && !player.isSpectator()) {
            player.openMenu(new SimpleMenuProvider((id, inventory, owner) -> new CharacterMenu(id, inventory),
                    CharacterProfile.label("screen", "title")));
        }
    }

    static final int EVOLUTION = 100;

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (index == EVOLUTION && player instanceof ServerPlayer serverPlayer && stillValid(player)) {
            EvolutionMenu.open(serverPlayer);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) { return player.isAlive() && !player.isSpectator(); }
}
