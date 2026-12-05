package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.network.chat.Component;

enum School {
    WATER(0x66D5FF),
    FIRE(0xFF9865),
    EARTH(0xD6A878),
    WIND(0xC2F6BA),
    ARCANE(0xD6A1FF),
    HEALING(0xFFE593);

    final int color;

    School(int color) {
        this.color = color;
    }

    Component title() {
        return Component.translatable("school.reincarnation_magic." + name().toLowerCase(java.util.Locale.ROOT));
    }
}
