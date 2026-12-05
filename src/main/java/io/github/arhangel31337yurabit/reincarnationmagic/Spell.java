package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.network.chat.Component;

enum Spell {
    WATER_BALL("water_ball", 8),
    WATER_SPEAR("water_spear", 12),
    FIRE_BALL("fire_ball", 12),
    STONE_BULLET("stone_bullet", 14),
    STONE_WALL("stone_wall", 16),
    STONE_DOME("stone_dome", 24),
    WIND_GUST("wind_gust", 10),
    MANA_BURST("mana_burst", 24),
    MANA_STREAM("mana_stream", 30);

    private final String id;

    final int cost;

    Spell(String id, int cost) {
        this.id = id;
        this.cost = cost;
    }

    String id() { return id; }

    Component title() { return Component.translatable("spell.reincarnation_magic." + id); }

    int mask() { return 1 << ordinal(); }

    static Spell byIndex(int index) {
        Spell[] spells = values();
        return index >= 0 && index < spells.length ? spells[index] : WATER_BALL;
    }
}
