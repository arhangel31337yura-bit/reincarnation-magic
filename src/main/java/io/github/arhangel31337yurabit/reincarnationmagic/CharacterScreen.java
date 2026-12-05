package io.github.arhangel31337yurabit.reincarnationmagic;

import java.util.UUID;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Quaternionf;

final class CharacterScreen extends AbstractContainerScreen<CharacterMenu> {
    private final UUID previewId = UUID.randomUUID();
    private RemotePlayer preview;
    private CharacterProfile.Race race;
    private CharacterProfile.Origin origin;
    private CharacterProfile.Factor factor;
    private boolean story;
    private boolean hitogami;
    private int outfit;
    private float rotation = 16;
    private int scale = 52;
    private boolean initialized;
    private boolean submitted;

    private Button raceButton;
    private Button laplaceButton;
    private Button rudeusButton;
    private Button storyButton;
    private Button factorToggle;
    private Button factorButton;
    private Button hitogamiButton;
    private Button outfitButton;

    CharacterScreen(CharacterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 308;
        imageHeight = 230;
    }

    @Override
    protected void init() {
        super.init();
        if (minecraft == null || minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (!initialized) {
            CharacterProfile current = ClientProfiles.get(minecraft.player.getUUID());
            if (current == null) {
                current = CharacterProfile.DEFAULT;
            }
            race = current.chosenRace();
            origin = current.origin();
            factor = current.factor();
            story = current.story();
            hitogami = current.hitogami();
            outfit = current.outfit();
            preview = new RemotePlayer(minecraft.level, new GameProfile(previewId, "Preview"));
            initialized = true;
        }

        raceButton = button(125, 29, 173, ignored -> {
            race = next(CharacterProfile.Race.values(), race);
            updateDraft();
        });
        laplaceButton = button(125, 50, 173, ignored -> selectOrigin(CharacterProfile.Origin.LAPLACE));
        rudeusButton = button(125, 71, 173, ignored -> selectOrigin(CharacterProfile.Origin.RUDEUS));
        storyButton = button(137, 92, 161, ignored -> {
            story = !story;
            updateDraft();
        });
        factorToggle = button(125, 113, 173, ignored -> {
            factor = factor == CharacterProfile.Factor.NONE ? CharacterProfile.Factor.RESERVE : CharacterProfile.Factor.NONE;
            updateDraft();
        });
        factorButton = button(137, 134, 161, ignored -> {
            factor = next(CharacterProfile.Factor.values(), factor);
            if (factor == CharacterProfile.Factor.NONE) {
                factor = CharacterProfile.Factor.RESERVE;
            }
            updateDraft();
        });
        hitogamiButton = button(125, 155, 173, ignored -> {
            hitogami = !hitogami;
            updateDraft();
        });
        outfitButton = button(10, 156, 105, ignored -> {
            outfit = outfit < 2 ? outfit + 1 : 0;
            updateDraft();
        });
        button(125, 180, 94, ignored -> {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, CharacterMenu.EVOLUTION);
            }
        }).setMessage(Component.translatable("evolution.reincarnation_magic.short_title"));
        button(223, 180, 75, button -> {
            submitted = true;
            button.active = false;
            CharacterPackets.save(menu.containerId, draft());
        }).setMessage(CharacterProfile.label("screen", "save"));
        updateDraft();
    }

    private Button button(int x, int y, int width, Button.OnPress onPress) {
        return addRenderableWidget(Button.builder(Component.empty(), onPress)
                .bounds(leftPos + x, topPos + y, width, 19).build());
    }

    private void selectOrigin(CharacterProfile.Origin choice) {
        origin = origin == choice ? CharacterProfile.Origin.NONE : choice;
        updateDraft();
    }

    private void updateDraft() {
        CharacterProfile draft = draft();
        ClientProfiles.put(previewId, draft.packed());
        raceButton.setMessage(Component.translatable("character.reincarnation_magic.screen.race", draft.race().title()));
        raceButton.active = origin == CharacterProfile.Origin.NONE;
        laplaceButton.setMessage(toggle("laplace", origin == CharacterProfile.Origin.LAPLACE));
        rudeusButton.setMessage(toggle("rudeus", origin == CharacterProfile.Origin.RUDEUS));
        storyButton.active = origin == CharacterProfile.Origin.RUDEUS;
        storyButton.setMessage(CharacterProfile.label("screen", storyButton.active ? story ? "story" : "free" : "mode"));
        factorToggle.active = origin != CharacterProfile.Origin.LAPLACE;
        factorToggle.setMessage(toggle("factor", draft.factor() != CharacterProfile.Factor.NONE));
        factorButton.active = factorToggle.active && draft.factor() != CharacterProfile.Factor.NONE;
        factorButton.setMessage(factorToggle.active ? draft.factor().title() : CharacterProfile.label("screen", "factor_evolves"));
        factorButton.setTooltip(factorButton.active
                ? Tooltip.create(CharacterProfile.label("factor_help", draft.factor().id)) : null);
        hitogamiButton.setMessage(toggle("hitogami", hitogami));
        outfitButton.setMessage(Component.translatable("character.reincarnation_magic.screen.outfit", outfit + 1));
    }

    private static Component toggle(String name, boolean on) {
        return Component.literal(on ? "[✓] " : "[ ] ").append(CharacterProfile.label("screen", name));
    }

    private CharacterProfile draft() {
        return new CharacterProfile(race, origin, factor, story, hitogami, outfit);
    }

    private static <T extends Enum<T>> T next(T[] values, T current) {
        return values[(current.ordinal() + 1) % values.length];
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF13232E);
        graphics.fill(leftPos + 8, topPos + 29, leftPos + 116, topPos + 153, hitogami ? 0xFFF3F4EF : 0xFF213B48);
        graphics.fill(leftPos + 8, topPos + 30, leftPos + 116, topPos + 31, 0xFF73B7B6);
        if (preview == null) {
            return;
        }
        graphics.drawCenteredString(font, CharacterProfile.label("screen", "drag"),
                leftPos + 62, topPos + 141, hitogami ? 0xFF3C5865 : 0xFFC5E2E4);
        graphics.enableScissor(leftPos + 9, topPos + 31, leftPos + 115, topPos + 139);
        preview.yBodyRot = 180 + rotation;
        preview.yBodyRotO = preview.yBodyRot;
        preview.setYRot(preview.yBodyRot);
        preview.yHeadRot = preview.yBodyRot;
        preview.yHeadRotO = preview.yBodyRot;
        InventoryScreen.renderEntityInInventory(graphics, leftPos + 62, topPos + 136, scale,
                new Quaternionf().rotateZ((float) Math.PI), null, preview);
        graphics.disableScissor();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 9, 0xE2F8FF, false);
        if (initialized) {
            if (origin != CharacterProfile.Origin.NONE) {
                Component stage = CharacterProfile.label("screen", origin.id + "_stage");
                graphics.drawString(font, stage, imageWidth - 10 - font.width(stage), 9, 0x9FE5FF, false);
            }
            Component start = Component.translatable("character.reincarnation_magic.screen.start", draft().start());
            graphics.drawString(font, font.plainSubstrByWidth(start.getString(), 284), 10, 200, 0xD5F0E7, false);
            if (hitogami) {
                graphics.drawString(font, CharacterProfile.label("screen", "white_first"), 10, 212, 0xA8C6D8, false);
            }
        }
    }

    private boolean overPreview(double x, double y) {
        return x >= leftPos + 8 && x <= leftPos + 116 && y >= topPos + 29 && y <= topPos + 153;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button == 0 && overPreview(x, y)) {
            rotation = Mth.wrapDegrees(rotation + (float) dx * 3);
            return true;
        }
        return super.mouseDragged(x, y, button, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        if (overPreview(x, y)) {
            scale = Mth.clamp(scale + (int) Math.signum(amount) * 4, 34, 66);
            return true;
        }
        return super.mouseScrolled(x, y, amount);
    }

    @Override
    public void onClose() {
        if (!submitted) {
            super.onClose();
        }
    }

    @Override
    public void removed() {
        ClientProfiles.remove(previewId);
        super.removed();
    }
}
