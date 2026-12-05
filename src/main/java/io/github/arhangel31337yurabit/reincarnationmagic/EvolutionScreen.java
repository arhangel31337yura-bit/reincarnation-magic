package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

final class EvolutionScreen extends AbstractContainerScreen<EvolutionMenu> {
    private static final String LANG = "evolution.reincarnation_magic.";
    private static final int PANEL = 0xFF171D2C;
    private static final int PALE = 0xE2E9F7;
    private static final int MUTED = 0xA8ADC4;
    private int selected = 1;
    private int observedStage;
    private long opened = Util.getMillis();
    private long advanced = -5000;
    private Button evolve;
    private final Node[] nodes = new Node[EvolutionProgress.LAST_STAGE];

    EvolutionScreen(EvolutionMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 308;
        imageHeight = 230;
    }

    @Override
    protected void init() {
        super.init();
        for (int step = 1; step <= nodes.length; step++) {
            nodes[step - 1] = addRenderableWidget(new Node(step));
        }
        addRenderableWidget(Button.builder(Component.translatable(LANG + "back"), ignored -> request(EvolutionMenu.BACK))
                .bounds(leftPos + 10, topPos + 203, 91, 19).build());
        evolve = addRenderableWidget(Button.builder(Component.translatable(LANG + "advance"), ignored -> request(selected))
                .bounds(leftPos + 168, topPos + 203, 130, 19).build());
    }

    private void request(int button) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
    }

    private int x(int stage) {
        int col = stage <= 5 ? stage - 1 : 10 - stage;
        return leftPos + 30 + col * 62;
    }

    private int y(int stage) { return topPos + (stage <= 5 ? 63 : 108); }

    private int accent() {
        return menu.route() == EvolutionProgress.Route.LAPLACE ? 0x68E2BF : 0xF2BB77;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int stage = menu.stage();
        if (stage != observedStage) {
            if (observedStage > 0) {
                advanced = Util.getMillis();
            }
            selected = stage == 0 ? 1 : stage;
            observedStage = stage;
        }
        for (Node node : nodes) {
            node.visible = menu.route() != EvolutionProgress.Route.NONE;
            if (node.visible) {
                node.setMessage(menu.route().text("name", node.step));
            }
        }
        evolve.active = selected == menu.ready();
        evolve.visible = menu.route() != EvolutionProgress.Route.NONE;
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fillGradient(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF28213A, 0xFF101724);
        graphics.fill(leftPos + 10, topPos + 32, leftPos + 298, topPos + 33, color(accent(), 150));
        graphics.fill(leftPos + 10, topPos + 132, leftPos + 298, topPos + 197, PANEL);
        if (menu.route() == EvolutionProgress.Route.NONE) return;
        long now = Util.getMillis();
        for (int step = 1; step < nodes.length; step++) {
            int fromX = x(step);
            int nextX = x(step + 1);
            int fromY = y(step);
            int nextY = y(step + 1);
            int stroke = step < menu.stage() ? color(accent(), 145) : 0xFF4A4760;
            graphics.fill(Math.min(fromX, nextX), Math.min(fromY, nextY),
                    Math.max(fromX, nextX) + 1, Math.max(fromY, nextY) + 2, stroke);
            if (step < menu.stage() || step + 1 == menu.ready()) {
                double offset = ((now - opened + step * 99) % 950) / 950.0;
                dot(graphics, (int) (fromX + (nextX - fromX) * offset),
                        (int) (fromY + (nextY - fromY) * offset), 2, color(accent(), 220));
            }
        }
        long since = now - advanced;
        if (since < 850) {
            int radius = 12 + (int) (since * 23 / 850);
            int opacity = (int) ((850 - since) * 190 / 850);
            int cx = x(menu.stage()), cy = y(menu.stage());
            for (int i = 0; i < 16; i++) {
                double angle = i * Math.PI / 8;
                dot(graphics, cx + (int) (Math.cos(angle) * radius), cy + (int) (Math.sin(angle) * radius),
                        2, color(accent(), opacity));
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 8, PALE, false);
        var route = menu.route();
        if (route == EvolutionProgress.Route.NONE) {
            graphics.drawWordWrap(font, Component.translatable(LANG + "no_origin"), 14, 143, 280, PALE);
            return;
        }
        Component branch = Component.translatable(LANG + "route." + route.key());
        graphics.drawString(font, branch, 10, 20, accent(), false);
        Component state = Component.translatable(LANG + "progress", menu.stage(), nodes.length);
        graphics.drawString(font, state, imageWidth - 10 - font.width(state), 20, MUTED, false);
        Component nodeName = route.text("name", selected);
        graphics.drawString(font, font.plainSubstrByWidth(nodeName.getString(), 196), 15, 138, PALE, false);
        graphics.drawWordWrap(font, route.text("requirement", selected), 15, 151, 279, MUTED);
        graphics.drawWordWrap(font, route.text("reward", selected), 15, 176, 279, accent());

        String status = selected <= menu.stage() ? "reached" : selected == menu.ready() ? "ready"
                : selected > route.playableThrough() ? "future" : "locked";
        Component label = Component.translatable(LANG + status);
        graphics.drawString(font, label, imageWidth - 16 - font.width(label), 138, MUTED, false);
    }

    private static int color(int rgb, int alpha) { return (alpha << 24) | rgb; }

    private static void dot(GuiGraphics graphics, int x, int y, int radius, int color) {
        for (int dy = -radius; dy <= radius; dy++) {
            int dx = (int) Math.sqrt(radius * radius - dy * dy);
            graphics.fill(x - dx, y + dy, x + dx + 1, y + dy + 1, color);
        }
    }

    private final class Node extends AbstractWidget {
        private final int step;

        Node(int step) {
            super(EvolutionScreen.this.x(step) - 13, EvolutionScreen.this.y(step) - 13, 27, 27, Component.empty());
            this.step = step;
        }

        @Override
        public void onClick(double x, double y) { selected = step; }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int cx = x(step), cy = y(step);
            boolean reached = step <= menu.stage();
            boolean ready = step == menu.ready();
            boolean highlighted = selected == step || isHoveredOrFocused();
            graphics.drawManaged(() -> {
                if (ready || step == menu.stage()) {
                    double wave = Math.sin(Util.getMillis() / 155.0);
                    dot(graphics, cx, cy, 15 + (int) (wave * 2), color(accent(), 65 + (int) (wave * 30)));
                }
                dot(graphics, cx, cy, 12, highlighted || ready ? color(accent(), 255) : 0xFF615D76);
                dot(graphics, cx, cy, 10, reached ? color(accent(), 255) : 0xFF262439);
            });
            graphics.drawCenteredString(font, Integer.toString(step), cx, cy - 4, reached ? 0x172532 : PALE);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
