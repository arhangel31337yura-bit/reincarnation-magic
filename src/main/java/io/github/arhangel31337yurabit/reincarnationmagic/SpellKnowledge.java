package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ReincarnationMagic.ID)
public final class SpellKnowledge {
    static final int MAX_MANA = 100;
    private static final String KEY = ReincarnationMagic.ID + ":spells";

    private SpellKnowledge() {}

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(KEY)) {
            root.put(KEY, new CompoundTag());
        }
        return root.getCompound(KEY);
    }

    static int known(ServerPlayer player) {
        return data(player).getInt("known") | Spell.WATER_BALL.mask();
    }

    static boolean learn(ServerPlayer player, Spell spell) {
        int known = known(player);
        if ((known & spell.mask()) != 0) {
            return false;
        }
        data(player).putInt("known", known | spell.mask());
        return true;
    }

    static Spell selected(ServerPlayer player) {
        Spell spell = Spell.byIndex(data(player).getInt("selected"));
        return (known(player) & spell.mask()) != 0 ? spell : Spell.WATER_BALL;
    }

    static boolean select(ServerPlayer player, Spell spell) {
        if ((known(player) & spell.mask()) == 0) {
            return false;
        }
        data(player).putInt("selected", spell.ordinal());
        return true;
    }

    static int mana(ServerPlayer player) {
        CompoundTag data = data(player);
        int max = CharacterProfiles.manaLimit(player);
        return data.contains("mana") ? Math.min(data.getInt("mana"), max) : max;
    }

    static void regenerate(ServerPlayer player) {
        int mana = mana(player);
        int max = CharacterProfiles.manaLimit(player);
        if (mana < max) {
            data(player).putInt("mana", Math.min(max, mana + 2));
        }
    }

    static boolean spendMana(ServerPlayer player, Spell spell) {
        return spendMana(player, CharacterProfiles.cost(player, spell));
    }

    static boolean spendMana(ServerPlayer player, int cost) {
        int mana = mana(player);
        if (!player.isCreative() && mana < cost) {
            return false;
        }
        if (!player.isCreative()) {
            data(player).putInt("mana", mana - cost);
        }
        return true;
    }

    static int silentMask(ServerPlayer player) {
        return data(player).getInt("silent") | Spell.WATER_BALL.mask();
    }

    static boolean knowsSilent(ServerPlayer player, Spell spell) {
        return (silentMask(player) & spell.mask()) != 0;
    }

    static boolean recordPractice(ServerPlayer player, Spell spell) {
        int silent = silentMask(player);
        if ((silent & spell.mask()) != 0) {
            return false;
        }
        CompoundTag data = data(player);
        String key = "practice_" + spell.id();
        int attempts = data.getInt(key) + 1;
        if (attempts < CharacterProfiles.practices(player)) {
            data.putInt(key, attempts);
            return false;
        }
        data.remove(key);
        data.putInt("silent", silent | spell.mask());
        return true;
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CompoundTag original = event.getOriginal().getPersistentData();
        if (original.contains(KEY)) {
            event.getEntity().getPersistentData().put(KEY, original.getCompound(KEY).copy());
        }
    }
}
