package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.network.chat.Component;

enum Spell {
    // The first nine ordinals are stored in player saves from earlier versions.
    WATER_BALL("water_ball", 8, School.WATER),
    WATER_SPEAR("water_spear", 12, School.WATER),
    FIRE_BALL("fire_ball", 12, School.FIRE),
    STONE_BULLET("stone_bullet", 14, School.EARTH),
    STONE_WALL("stone_wall", 16, School.EARTH),
    STONE_DOME("stone_dome", 24, School.EARTH),
    WIND_GUST("wind_gust", 10, School.WIND),
    MANA_BURST("mana_burst", 24, School.ARCANE),
    MANA_STREAM("mana_stream", 30, School.ARCANE),
    FROST_RAY("frost_ray", 13, School.WATER),
    TIDAL_WAVE("tidal_wave", 21, School.WATER),
    WATER_VEIL("water_veil", 15, School.WATER),
    EMBER_BOLT("ember_bolt", 6, School.FIRE),
    FIRE_RING("fire_ring", 20, School.FIRE),
    SUN_LANCE("sun_lance", 26, School.FIRE),
    WARMTH("warmth", 14, School.FIRE),
    STONE_SPIRE("stone_spire", 18, School.EARTH),
    TECTONIC_PULSE("tectonic_pulse", 25, School.EARTH),
    WIND_BLADE("wind_blade", 12, School.WIND),
    TAILWIND("tailwind", 9, School.WIND),
    FEATHERFALL("featherfall", 14, School.WIND),
    CYCLONE("cyclone", 22, School.WIND),
    ARCANE_DART("arcane_dart", 11, School.ARCANE),
    MANA_WARD("mana_ward", 19, School.ARCANE),
    BLINK("blink", 24, School.ARCANE),
    MEND("mend", 10, School.HEALING),
    RENEWAL("renewal", 16, School.HEALING),
    PURIFY("purify", 15, School.HEALING),
    BLESSING("blessing", 18, School.HEALING),
    GROUP_HEAL("group_heal", 28, School.HEALING);

    private final String id;

    final int cost;

    final School school;

    Spell(String id, int cost, School school) {
        this.id = id;
        this.cost = cost;
        this.school = school;
    }

    String id() { return id; }

    Component title() { return Component.translatable("spell.reincarnation_magic." + id); }

    int mask() { return 1 << ordinal(); }

    static Spell byIndex(int index) {
        Spell[] spells = values();
        return index >= 0 && index < spells.length ? spells[index] : WATER_BALL;
    }
}
