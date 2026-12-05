package io.github.arhangel31337yurabit.reincarnationmagic;

import java.util.EnumMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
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
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    static final RegistryObject<Item> WATER_BALL_VISUAL = ITEMS.register("water_ball_visual",
            () -> new Item(new Item.Properties()));
    static final RegistryObject<Item> WATER_FOCUS = ITEMS.register("water_focus", WaterFocus::new);
    static final RegistryObject<Item> ATLAS = ITEMS.register("world_atlas", AtlasItem::new);
    static final RegistryObject<Item> JOURNAL = ITEMS.register("magic_journal", MagicJournal::new);
    static final RegistryObject<Item> BUENA_LETTER = ITEMS.register("buena_letter", RoadLetter::new);
    static final RegistryObject<Block> CONJURED_STONE = BLOCKS.register("conjured_stone",
            () -> new ConjuredStone(BlockBehaviour.Properties.copy(Blocks.COBBLESTONE).noLootTable()));
    static final RegistryObject<MenuType<AtlasMenu>> ATLAS_MENU = MENUS.register("atlas",
            () -> net.minecraftforge.common.extensions.IForgeMenuType.create(AtlasMenu::new));
    static final RegistryObject<MenuType<EvolutionMenu>> EVOLUTION_MENU = MENUS.register("evolution",
            () -> new MenuType<>(EvolutionMenu::new, FeatureFlags.DEFAULT_FLAGS));
    static final RegistryObject<MenuType<CharacterMenu>> CHARACTER_MENU = MENUS.register("character",
            () -> new MenuType<>(CharacterMenu::new, FeatureFlags.DEFAULT_FLAGS));
    static final RegistryObject<MenuType<MagicMenu>> MAGIC_MENU = MENUS.register("magic",
            () -> new MenuType<>(MagicMenu::new, FeatureFlags.DEFAULT_FLAGS));
    static final RegistryObject<EntityType<WaterBall>> WATER_BALL = ENTITIES.register("water_ball",
            () -> EntityType.Builder.<WaterBall>of(WaterBall::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F).clientTrackingRange(6).updateInterval(1)
                    .build(ID + ":water_ball"));

    public ReincarnationMagic(FMLJavaModLoadingContext context) {
        Map<Spell, RegistryObject<Item>> books = new EnumMap<>(Spell.class);
        for (Spell spell : Spell.values()) {
            books.put(spell, ITEMS.register(spell.id() + "_book", () -> new SpellBook(spell)));
        }
        List<RegistryObject<Item>> staffs = new ArrayList<>();
        staffs.add(ITEMS.register("river_staff", () -> new WaterFocus(School.WATER, 1)));
        staffs.add(ITEMS.register("tide_staff", () -> new WaterFocus(School.WATER, 3)));
        staffs.add(ITEMS.register("ember_staff", () -> new WaterFocus(School.FIRE, 1)));
        staffs.add(ITEMS.register("sun_staff", () -> new WaterFocus(School.FIRE, 3)));
        staffs.add(ITEMS.register("flint_staff", () -> new WaterFocus(School.EARTH, 1)));
        staffs.add(ITEMS.register("mountain_staff", () -> new WaterFocus(School.EARTH, 3)));
        staffs.add(ITEMS.register("breeze_staff", () -> new WaterFocus(School.WIND, 1)));
        staffs.add(ITEMS.register("storm_staff", () -> new WaterFocus(School.WIND, 3)));
        staffs.add(ITEMS.register("amethyst_staff", () -> new WaterFocus(School.ARCANE, 3)));
        staffs.add(ITEMS.register("dawn_staff", () -> new WaterFocus(School.HEALING, 3)));
        List<RegistryObject<Item>> clothing = new ArrayList<>();
        clothing.add(ITEMS.register("apprentice_tunic", () -> new CosmeticOutfit(3)));
        clothing.add(ITEMS.register("traveler_coat", () -> new CosmeticOutfit(4)));
        clothing.add(ITEMS.register("mage_robe", () -> new CosmeticOutfit(5)));
        clothing.add(ITEMS.register("guild_uniform", () -> new CosmeticOutfit(6)));
        clothing.add(ITEMS.register("desert_wrap", () -> new CosmeticOutfit(7)));
        clothing.add(ITEMS.register("winter_coat", () -> new CosmeticOutfit(8)));
        clothing.add(ITEMS.register("forest_mantle", () -> new CosmeticOutfit(9)));
        clothing.add(ITEMS.register("court_attire", () -> new CosmeticOutfit(10)));
        clothing.add(ITEMS.register("sailor_jacket", () -> new CosmeticOutfit(11)));
        clothing.add(ITEMS.register("white_robe", () -> new CosmeticOutfit(12)));
        clothing.add(ITEMS.register("black_robe", () -> new CosmeticOutfit(13)));
        clothing.add(ITEMS.register("scholar_vest", () -> new CosmeticOutfit(14)));
        TABS.register("magic", () -> tab("magic", JOURNAL)
                .displayItems((parameters, output) -> {
                    output.accept(WATER_FOCUS.get());
                    output.accept(JOURNAL.get());
                    output.accept(ATLAS.get());
                }).build());
        TABS.register("spellbooks", () -> tab("spellbooks", books.get(Spell.WATER_BALL))
                .displayItems((parameters, output) -> books.values().forEach(book -> output.accept(book.get()))).build());
        TABS.register("staffs", () -> tab("staffs", staffs.get(0))
                .displayItems((parameters, output) -> staffs.forEach(staff -> output.accept(staff.get()))).build());
        TABS.register("clothing", () -> tab("clothing", clothing.get(0))
                .displayItems((parameters, output) -> clothing.forEach(outfit -> output.accept(outfit.get()))).build());
        TABS.register("story_items", () -> tab("story_items", BUENA_LETTER)
                .displayItems((parameters, output) -> output.accept(BUENA_LETTER.get())).build());

        CharacterPackets.register();
        var bus = context.getModEventBus();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
        bus.addListener(this::populateTools);
    }

    private static CreativeModeTab.Builder tab(String name, RegistryObject<Item> icon) {
        return CreativeModeTab.builder()
                .title(Component.translatable("tab." + ID + "." + name))
                .icon(() -> new ItemStack(icon.get()));
    }

    private void populateTools(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(WATER_FOCUS);
        }
    }
}
