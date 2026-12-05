package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class AtlasScreen extends AbstractContainerScreen<AtlasMenu> {
    AtlasScreen(AtlasMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 308;
        imageHeight = 208;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("−"), ignored -> zoom(menu.scale + 1))
                .bounds(leftPos + 210, topPos + 172, 37, 18).build()).active = menu.scale < AtlasMenu.SCALES.length - 1;
        addRenderableWidget(Button.builder(Component.literal("+"), ignored -> zoom(menu.scale - 1))
                .bounds(leftPos + 251, topPos + 172, 37, 18).build()).active = menu.scale > 0;
    }

    private void zoom(int scale) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, scale);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x0 = leftPos + 12;
        int y0 = topPos + 35;
        graphics.fillGradient(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF293C42, 0xFF131F29);
        graphics.fill(x0 - 2, y0 - 2, x0 + 149, y0 + 149, 0xFFD8B67E);
        AtlasMenu.Region[] regions = AtlasMenu.Region.values();
        graphics.drawManaged(() -> {
            for (int z = 0; z < AtlasMenu.GRID; z++) {
                int row = z * AtlasMenu.GRID;
                int x = 0;
                while (x < AtlasMenu.GRID) {
                    int type = menu.map[row + x];
                    int end = x + 1;
                    while (end < AtlasMenu.GRID && menu.map[row + end] == type) {
                        end++;
                    }
                    graphics.fill(x0 + x * 3, y0 + z * 3, x0 + end * 3, y0 + z * 3 + 3, regions[type].color);
                    x = end;
                }
            }
        });
        int center = AtlasMenu.GRID / 2 * 3 + 1;
        graphics.fill(x0 + center - 3, y0 + center - 3, x0 + center + 4, y0 + center + 4, 0xFF46202B);
        graphics.fill(x0 + center - 1, y0 + center - 1, x0 + center + 2, y0 + center + 2, 0xFFFFDDCE);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 12, 10, 0xFFF9E5, false);
        graphics.drawString(font, Component.translatable("atlas.reincarnation_magic.scale",
                AtlasMenu.GRID * AtlasMenu.SCALES[menu.scale]), 12, 190, 0xCDDAD7, false);
        for (AtlasMenu.Region region : AtlasMenu.Region.values()) {
            int y = 41 + region.ordinal() * 17;
            graphics.fill(174, y, 184, y + 10, region.color);
            graphics.drawString(font, region.title(), 191, y + 1, 0xFFEDE3, false);
        }
    }
}
