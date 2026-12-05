package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;

final class MagicMenu extends AbstractContainerMenu {
    static final int CHARACTER_BUTTON = 100;
    private final Player owner;
    private final DataSlot maxMana = addDataSlot(DataSlot.standalone());
    private final DataSlot controls = addDataSlot(DataSlot.standalone());
    private final DataSlot mana = addDataSlot(DataSlot.standalone());
    private final DataSlot silent = addDataSlot(DataSlot.standalone());
    private final DataSlot known = addDataSlot(DataSlot.standalone());
    private final DataSlot selected = addDataSlot(DataSlot.standalone());

    MagicMenu(int id, Inventory inventory) {
        super(ReincarnationMagic.MAGIC_MENU.get(), id);
        owner = inventory.player;
        updateState();
    }

    private void updateState() {
        if (owner instanceof ServerPlayer player) {
            mana.set(SpellKnowledge.mana(player));
            maxMana.set(CharacterProfiles.manaLimit(player));
            CharacterProfile profile = CharacterProfiles.get(player);
            controls.set(profile == null ? 0 : profile.factor().ordinal());
            silent.set(SpellKnowledge.silentMask(player));
            known.set(SpellKnowledge.known(player));
            selected.set(SpellKnowledge.selected(player).ordinal());
        }
    }

    boolean knows(Spell spell) { return (known.get() & spell.mask()) != 0; }

    int mana() { return mana.get(); }

    int maxMana() { return maxMana.get(); }

    private CharacterProfile.Factor factor() { return CharacterProfile.Factor.values()[controls.get()]; }

    int cost(Spell spell) {
        return switch (factor()) {
            case CONTROL -> knowsSilent(spell) ? Math.max(1, spell.cost * 4 / 5) : spell.cost;
            case POWER -> spell.cost + 4;
            default -> spell.cost;
        };
    }

    int practiceCount() { return factor() == CharacterProfile.Factor.CONTROL ? 3 : 5; }

    boolean knowsSilent(Spell spell) { return (silent.get() & spell.mask()) != 0; }

    @Override
    public void broadcastChanges() {
        updateState();
        super.broadcastChanges();
    }

    Spell selected() { return Spell.byIndex(selected.get()); }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (player instanceof ServerPlayer serverPlayer && index == CHARACTER_BUTTON) {
            CharacterMenu.open(serverPlayer);
            return true;
        }
        if (!(player instanceof ServerPlayer serverPlayer) || index < 0 || index >= Spell.values().length
                || !SpellKnowledge.select(serverPlayer, Spell.byIndex(index))) {
            return false;
        }
        selected.set(index);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }

    @Override
    public boolean stillValid(Player player) { return player.isAlive() && !player.isSpectator(); }
}
