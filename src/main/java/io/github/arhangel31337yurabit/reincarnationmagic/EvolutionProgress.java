package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ReincarnationMagic.ID)
public final class EvolutionProgress {
    static final int LAST_STAGE = 10;
    private static final String KEY = ReincarnationMagic.ID + ":evolution";
    private static final int ELEMENTS = (1 << School.WATER.ordinal()) | (1 << School.FIRE.ordinal())
            | (1 << School.EARTH.ordinal()) | (1 << School.WIND.ordinal());

    private EvolutionProgress() {}

    enum Route {
        NONE, LAPLACE, RUDEUS_STORY, RUDEUS_FREE;

        String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        Component text(String kind, int stage) {
            String branch = this == LAPLACE || kind.equals("requirement") ? key() : "rudeus";
            return Component.translatable("evolution.reincarnation_magic." + branch + "." + kind + "." + stage);
        }

        int playableThrough() {
            return switch (this) {
                case NONE -> 0;
                case LAPLACE -> 5;
                case RUDEUS_STORY -> 2;
                case RUDEUS_FREE -> 4;
            };
        }
    }

    static Route route(ServerPlayer player) {
        CharacterProfile profile = CharacterProfiles.get(player);
        if (profile == null) return Route.NONE;
        return switch (profile.origin()) {
            case NONE -> Route.NONE;
            case LAPLACE -> Route.LAPLACE;
            case RUDEUS -> profile.story() ? Route.RUDEUS_STORY : Route.RUDEUS_FREE;
        };
    }

    private static CompoundTag read(ServerPlayer player) {
        return player.getPersistentData().getCompound(KEY);
    }

    private static CompoundTag write(ServerPlayer player) {
        var root = player.getPersistentData();
        if (!root.contains(KEY)) {
            root.put(KEY, new CompoundTag());
        }
        return root.getCompound(KEY);
    }

    static int stage(ServerPlayer player) {
        Route route = route(player);
        return route == Route.NONE ? 0 : net.minecraft.util.Mth.clamp(read(player).getInt("stage_" + route.key()), 1, LAST_STAGE);
    }

    static int readyStage(ServerPlayer player) {
        Route route = route(player);
        int next = stage(player) + 1;
        if (next > route.playableThrough()) return 0;
        var evidence = read(player);
        int casts = evidence.getInt("schools_cast");
        int silent = evidence.getInt("schools_silent") | trainedSchools(player);
        boolean ready = switch (route) {
            case LAPLACE -> switch (next) {
                case 2 -> evidence.getBoolean("spoken_water_ball");
                case 3 -> silent != 0;
                case 4 -> (casts & ELEMENTS) == ELEMENTS;
                case 5 -> (silent & ELEMENTS) == ELEMENTS;
                default -> false;
            };
            case RUDEUS_STORY -> next == 2 && evidence.getBoolean("spoken_water_ball");
            case RUDEUS_FREE -> switch (next) {
                case 2 -> evidence.getBoolean("water_ball");
                case 3 -> (SpellKnowledge.known(player) & Spell.WATER_SPEAR.mask()) != 0;
                case 4 -> (silent & ((1 << School.WATER.ordinal()) | (1 << School.EARTH.ordinal())))
                        == ((1 << School.WATER.ordinal()) | (1 << School.EARTH.ordinal()));
                default -> false;
            };
            case NONE -> false;
        };
        return ready ? next : 0;
    }

    private static int trainedSchools(ServerPlayer player) {
        int mask = SpellKnowledge.silentMask(player) & ~Spell.WATER_BALL.mask();
        int schools = 0;
        for (Spell spell : Spell.values()) {
            if ((mask & spell.mask()) != 0) {
                schools |= 1 << spell.school.ordinal();
            }
        }
        return schools;
    }

    static void recordCast(ServerPlayer player, Spell spell, boolean silent) {
        CompoundTag evidence = write(player);
        int school = 1 << spell.school.ordinal();
        evidence.putInt("schools_cast", evidence.getInt("schools_cast") | school);
        if (silent) {
            evidence.putInt("schools_silent", evidence.getInt("schools_silent") | school);
        }
        if (spell == Spell.WATER_BALL) {
            evidence.putBoolean("water_ball", true);
            if (!silent) evidence.putBoolean("spoken_water_ball", true);
        }
    }

    static boolean advance(ServerPlayer player, int requested) {
        if (requested <= 1 || requested != readyStage(player)) return false;
        Route route = route(player);
        write(player).putInt("stage_" + route.key(), requested);
        if (route == Route.RUDEUS_FREE && requested == 4) {
            SpellKnowledge.learn(player, Spell.STONE_BULLET);
        }
        player.serverLevel().playSound(null, player, SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.15F);
        return true;
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        var original = event.getOriginal().getPersistentData();
        if (original.contains(KEY)) {
            event.getEntity().getPersistentData().put(KEY, original.getCompound(KEY).copy());
        }
    }
}
