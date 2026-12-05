package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(ReincarnationMagic.ID)
public final class ReincarnationMagic {
    public static final String ID = "reincarnation_magic";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);

    static final RegistryObject<Item> WATER_FOCUS = ITEMS.register("water_focus", WaterFocus::new);
    static final RegistryObject<EntityType<WaterBall>> WATER_BALL = ENTITIES.register("water_ball",
            () -> EntityType.Builder.<WaterBall>of(WaterBall::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F).clientTrackingRange(6).updateInterval(1)
                    .build(ID + ":water_ball"));

    public ReincarnationMagic(FMLJavaModLoadingContext context) {
        var bus = context.getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener(this::populateTools);
    }

    private void populateTools(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(WATER_FOCUS);
        }
    }
}
