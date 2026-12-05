package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

record CharacterProfile(Race chosenRace, Origin origin, Factor factor, boolean story, boolean hitogami, int outfit) {
    static final CharacterProfile DEFAULT = new CharacterProfile(Race.HUMAN, Origin.NONE, Factor.NONE, false, false, 0);
    static final int OUTFITS = 15;

    CharacterProfile {
        if (origin != Origin.RUDEUS) {
            story = false;
        }
        if (origin == Origin.LAPLACE) {
            factor = Factor.NONE;
        }
    }

    Race race() {
        return switch (origin) {
            case LAPLACE -> Race.SUPERD;
            case RUDEUS -> Race.HUMAN;
            case NONE -> chosenRace;
        };
    }

    ResourceLocation skin() {
        String name = origin == Origin.NONE ? race().id : origin.id;
        return ResourceLocation.fromNamespaceAndPath(ReincarnationMagic.ID, "textures/entity/character/" + name + "_" + outfit + ".png");
    }

    Component start() {
        String id = switch (origin) {
            case RUDEUS -> "buena";
            case LAPLACE -> "laplace";
            case NONE -> race().id;
        };
        return label("start", id);
    }

    int packed() {
        return chosenRace.ordinal() | origin.ordinal() << 3 | factor.ordinal() << 5
                | (story ? 1 << 8 : 0) | (hitogami ? 1 << 9 : 0) | outfit << 10;
    }

    static CharacterProfile decode(int value) {
        int race = value & 7;
        int origin = value >> 3 & 3;
        int factor = value >> 5 & 7;
        int outfit = value >> 10 & 15;
        if ((value & ~16383) != 0 || race >= Race.values().length || origin >= Origin.values().length
                || factor >= Factor.values().length || outfit >= OUTFITS) {
            return null;
        }
        return new CharacterProfile(Race.values()[race], Origin.values()[origin], Factor.values()[factor],
                (value & 256) != 0, (value & 512) != 0, outfit);
    }

    static Component label(String section, String id) {
        return Component.translatable("character.reincarnation_magic." + section + "." + id);
    }

    enum Race {
        HUMAN("human", "central"), MIGURD("migurd", "demon"), SUPERD("superd", "demon"),
        ELF("elf", "millis"), DWARF("dwarf", "central"), BEAST("beast", "millis");

        final String id;
        final String region;

        Race(String id, String region) {
            this.id = id;
            this.region = region;
        }

        Component title() { return label("race", id); }
    }

    enum Origin {
        NONE("none"), RUDEUS("rudeus"), LAPLACE("laplace");

        final String id;

        Origin(String id) { this.id = id; }
    }

    enum Factor {
        NONE("none"), RESERVE("reserve"), CONTROL("control"), POWER("power"), REGENERATION("regeneration");

        final String id;

        Factor(String id) { this.id = id; }

        Component title() { return label("factor", id); }
    }
}
