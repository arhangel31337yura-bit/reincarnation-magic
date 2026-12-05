package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ReincarnationMagic.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientRenderers {
    private ClientRenderers() {}

    @SubscribeEvent
    public static void registerMenu(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ReincarnationMagic.MAGIC_MENU.get(), MagicScreen::new);
            MenuScreens.register(ReincarnationMagic.CHARACTER_MENU.get(), CharacterScreen::new);
        });
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ReincarnationMagic.WATER_BALL.get(),
                context -> new ThrownItemRenderer<>(context, 0.8F, false));
    }
}
