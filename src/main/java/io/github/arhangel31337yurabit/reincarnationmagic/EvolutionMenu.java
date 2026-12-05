package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

final class EvolutionMenu extends AbstractContainerMenu {
    static final int BACK = 100;
    private final Player owner;
    private final DataSlot route = addDataSlot(DataSlot.standalone());
    private final DataSlot stage = addDataSlot(DataSlot.standalone());
    private final DataSlot ready = addDataSlot(DataSlot.standalone());

    EvolutionMenu(int id, Inventory inventory) {
        super(ReincarnationMagic.EVOLUTION_MENU.get(), id);
        owner = inventory.player;
        refresh();
    }

    static void open(ServerPlayer player) {
        if (player.isAlive() && !player.isSpectator()) {
            player.openMenu(new SimpleMenuProvider((id, inventory, owner) -> new EvolutionMenu(id, inventory),
                    Component.translatable("evolution.reincarnation_magic.title")));
        }
    }

    private void refresh() {
        if (owner instanceof ServerPlayer player) {
            route.set(EvolutionProgress.route(player).ordinal());
            stage.set(EvolutionProgress.stage(player));
            ready.set(EvolutionProgress.readyStage(player));
        }
    }

    EvolutionProgress.Route route() { return EvolutionProgress.Route.values()[route.get()]; }

    int stage() { return stage.get(); }

    int ready() { return ready.get(); }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (!(player instanceof ServerPlayer serverPlayer) || !stillValid(player)) return false;
        if (index == BACK) {
            CharacterMenu.open(serverPlayer);
            return true;
        }
        return EvolutionProgress.advance(serverPlayer, index);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) { return player.isAlive() && !player.isSpectator(); }
}
