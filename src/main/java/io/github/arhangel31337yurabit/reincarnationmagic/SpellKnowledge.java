package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ReincarnationMagic.ID)
public final class SpellKnowledge {
    static final int MAX_MANA = 100;
    private static final int PRACTICE_REQUIRED = 5;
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
        return data.contains("mana") ? data.getInt("mana") : MAX_MANA;
    }

    static void regenerate(ServerPlayer player) {
        int mana = mana(player);
        if (mana < MAX_MANA) {
            data(player).putInt("mana", Math.min(MAX_MANA, mana + 2));
        }
    }

    static boolean spendMana(ServerPlayer player, Spell spell) {
        int mana = mana(player);
        if (!player.isCreative() && mana < spell.cost) {
            return false;
        }
        if (!player.isCreative()) {
            data(player).putInt("mana", mana - spell.cost);
        }
        return true;
    }

    static int silentMask(ServerPlayer player) {
        return data(player).getInt("silent") | Spell.WATER_BALL.mask();
    }

    static boolean recordPractice(ServerPlayer player, Spell spell) {
        int silent = silentMask(player);
        if ((silent & spell.mask()) != 0) {
            return false;
        }
        CompoundTag data = data(player);
        String key = "practice_" + spell.id();
        int attempts = data.getInt(key) + 1;
        if (attempts < PRACTICE_REQUIRED) {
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
