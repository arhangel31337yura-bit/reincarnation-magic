package io.github.arhangel31337yurabit.reincarnationmagic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;

public final class ClientProfiles {
    private static final Map<UUID, CharacterProfile> PROFILES = new HashMap<>();

    private ClientProfiles() {}

    static void put(UUID player, int value) {
        CharacterProfile profile = CharacterProfile.decode(value);
        if (profile != null) {
            PROFILES.put(player, profile);
        }
    }

    static CharacterProfile get(UUID player) { return PROFILES.get(player); }

    static void remove(UUID player) { PROFILES.remove(player); }

    static void clear() { PROFILES.clear(); }

    public static ResourceLocation skin(UUID player) {
        CharacterProfile profile = get(player);
        return profile == null ? null : profile.skin();
    }
}
