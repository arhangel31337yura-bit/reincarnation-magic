package io.github.arhangel31337yurabit.reincarnationmagic;

import java.util.EnumMap;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class MagicScreen extends AbstractContainerScreen<MagicMenu> {
    private final EnumMap<Spell, Button> spells = new EnumMap<>(Spell.class);
    private final EnumMap<Spell, Component> captions = new EnumMap<>(Spell.class);
    private final EnumMap<School, Button> tabs = new EnumMap<>(School.class);
    private School school;

    MagicScreen(MagicMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 308;
        imageHeight = 198;
    }

    @Override
    protected void init() {
        super.init();
        spells.clear();
        captions.clear();
        tabs.clear();
        if (school == null) {
            school = menu.selected().school;
        }
        for (School page : School.values()) {
            int y = topPos + 31 + page.ordinal() * 22;
            tabs.put(page, addRenderableWidget(Button.builder(page.title(), ignored -> school = page)
                    .bounds(leftPos + 9, y, 85, 20).build()));
        }
        int[] row = new int[School.values().length];
        for (Spell spell : Spell.values()) {
            int y = topPos + 52 + row[spell.school.ordinal()]++ * 22;
            spells.put(spell, addRenderableWidget(Button.builder(spell.title(), ignored -> select(spell.ordinal()))
                    .bounds(leftPos + 108, y, 188, 19).build()));
        }
        addRenderableWidget(Button.builder(CharacterProfile.label("screen", "title"), ignored -> select(MagicMenu.CHARACTER_BUTTON))
                .bounds(leftPos + 9, topPos + 166, 85, 20).build());
    }

    private void select(int index) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        tabs.forEach((page, button) -> button.active = page != school);
        spells.forEach((spell, button) -> {
            button.visible = spell.school == school;
            button.active = button.visible && menu.knows(spell);
            if (!button.visible) {
                return;
            }
            Component caption = !menu.knows(spell)
                    ? Component.translatable("magic.reincarnation_magic.locked")
                    : menu.knowsSilent(spell)
                        ? Component.translatable("magic.reincarnation_magic.silent_hint", menu.cost(spell))
                        : Component.translatable("magic.reincarnation_magic.spoken_hint", menu.cost(spell), menu.practiceCount());
            if (!caption.equals(captions.put(spell, caption))) {
                button.setTooltip(Tooltip.create(caption));
            }
            button.setMessage(menu.selected() == spell ? Component.literal("✓ ").append(spell.title()) : spell.title());
        });
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fillGradient(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF22344C, 0xFF101722);
        graphics.fill(leftPos + 101, topPos + 29, leftPos + 301, topPos + 187, 0xFF131F30);
        graphics.fill(leftPos + 101, topPos + 29, leftPos + 301, topPos + 30, 0xFF000000 | school.color);
        int charge = 95 * menu.mana() / Math.max(1, menu.maxMana());
        graphics.fill(leftPos + 204, topPos + 19, leftPos + 299, topPos + 22, 0xFF0F1924);
        graphics.fill(leftPos + 204, topPos + 19, leftPos + 204 + charge, topPos + 22, 0xFF69CCE9);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 9, 8, 0xE2F8FF, false);
        Component mana = Component.translatable("magic.reincarnation_magic.mana", menu.mana(), menu.maxMana());
        graphics.drawString(font, mana, imageWidth - 9 - font.width(mana), 8, 0xBCEBFF, false);
        graphics.drawString(font, school.title(), 109, 38, school.color, false);
        graphics.drawString(font, Component.translatable("magic.reincarnation_magic.school_count"), 109, 169, 0xBCD7E0, false);
    }
}
