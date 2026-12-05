package io.github.arhangel31337yurabit.reincarnationmagic;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class MagicScreen extends AbstractContainerScreen<MagicMenu> {
    private final List<Tooltip> spokenTooltips = new ArrayList<>();
    private final List<Tooltip> silentTooltips = new ArrayList<>();
    private final List<Button> spellButtons = new ArrayList<>();

    MagicScreen(MagicMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 286;
        imageHeight = 178;
    }

    @Override
    protected void init() {
        super.init();
        spellButtons.clear();
        spokenTooltips.clear();
        silentTooltips.clear();
        for (Spell spell : Spell.values()) {
            int index = spell.ordinal();
            Button button = Button.builder(spell.title(), ignored -> {
                if (minecraft != null && minecraft.gameMode != null) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
                }
            }).bounds(leftPos + 10 + index % 2 * 134, topPos + 31 + index / 2 * 22, 130, 20).build();
            spokenTooltips.add(Tooltip.create(Component.translatable("magic.reincarnation_magic.spoken_hint", spell.cost)));
            silentTooltips.add(Tooltip.create(Component.translatable("magic.reincarnation_magic.silent_hint", spell.cost)));
            spellButtons.add(addRenderableWidget(button));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        for (Spell spell : Spell.values()) {
            Button button = spellButtons.get(spell.ordinal());
            button.active = menu.knows(spell);
            Tooltip tooltip = menu.knowsSilent(spell) ? silentTooltips.get(spell.ordinal()) : spokenTooltips.get(spell.ordinal());
            if (button.active && button.getTooltip() != tooltip) {
                button.setTooltip(tooltip);
            }
            button.setMessage(menu.selected() == spell ? Component.literal("✓ ").append(spell.title()) : spell.title());
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF18252F);
        graphics.fill(leftPos, topPos + 25, leftPos + imageWidth, topPos + 26, 0xFF548EA1);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 9, 0xE2F8FF, false);
        Component mana = Component.translatable("magic.reincarnation_magic.mana", menu.mana(), SpellKnowledge.MAX_MANA);
        graphics.drawString(font, mana, imageWidth - 10 - font.width(mana), 9, 0x9FE5FF, false);
        graphics.drawString(font, Component.translatable("magic.reincarnation_magic.help"), 10, 157, 0xBCD7E0, false);
    }
}
