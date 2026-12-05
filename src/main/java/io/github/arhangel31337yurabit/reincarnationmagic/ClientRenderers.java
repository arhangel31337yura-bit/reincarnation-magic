package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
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
            MenuScreens.register(ReincarnationMagic.EVOLUTION_MENU.get(), EvolutionScreen::new);
            MenuScreens.register(ReincarnationMagic.ATLAS_MENU.get(), AtlasScreen::new);
        });
    }

    @SubscribeEvent
    public static void registerWhiteSpaceEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath(ReincarnationMagic.ID, "white_space"),
                new DimensionSpecialEffects(Float.NaN, false, DimensionSpecialEffects.SkyType.NONE, true, true) {
                    @Override
                    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
                        return new Vec3(1, 1, 1);
                    }

                    @Override
                    public boolean isFoggyAt(int x, int z) {
                        return false;
                    }
                });
    }

    @SubscribeEvent
    public static void registerRacialModels(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RacialFeatures.LAYER, RacialFeatures::model);
    }

    @SubscribeEvent
    public static void addRacialModels(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            var renderer = event.getSkin(skin);
            if (renderer instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new RacialFeatures(playerRenderer, event.getEntityModels().bakeLayer(RacialFeatures.LAYER)));
            }
        }
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ReincarnationMagic.WATER_BALL.get(),
                context -> new ThrownItemRenderer<>(context, 0.8F, false));
    }
}
