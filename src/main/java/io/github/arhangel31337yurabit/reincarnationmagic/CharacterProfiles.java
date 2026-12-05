package io.github.arhangel31337yurabit.reincarnationmagic;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ReincarnationMagic.ID)
public final class CharacterProfiles {
    private static final String PROFILE = ReincarnationMagic.ID + ":character";
    private static final String LAST_DAMAGE = ReincarnationMagic.ID + ":last_damage";

    private CharacterProfiles() {}

    static CharacterProfile get(ServerPlayer player) {
        var data = player.getPersistentData();
        return data.contains(PROFILE, Tag.TAG_INT) ? CharacterProfile.decode(data.getInt(PROFILE)) : null;
    }

    private static CharacterProfile profileOrDefault(ServerPlayer player) {
        CharacterProfile profile = get(player);
        return profile == null ? CharacterProfile.DEFAULT : profile;
    }

    static void save(ServerPlayer player, CharacterProfile profile) {
        boolean first = get(player) == null;
        player.getPersistentData().putInt(PROFILE, profile.packed());
        CharacterPackets.updateTracking(player, profile);
        if (first) {
            CharacterTravel.start(player, profile);
        }
    }

    static boolean wear(ServerPlayer player, int pattern) {
        CharacterProfile profile = get(player);
        if (profile == null) {
            CharacterMenu.open(player);
            return false;
        }
        CharacterProfile coated = new CharacterProfile(profile.chosenRace(), profile.origin(), profile.factor(),
                profile.story(), profile.hitogami(), pattern);
        player.getPersistentData().putInt(PROFILE, coated.packed());
        CharacterPackets.updateTracking(player, coated);
        return true;
    }

    static int manaLimit(ServerPlayer player) {
        CharacterProfile profile = profileOrDefault(player);
        int originBonus = switch (profile.origin()) {
            case LAPLACE -> 20;
            case RUDEUS -> 15;
            case NONE -> 0;
        };
        int evolutionBonus = EvolutionProgress.stage(player) < 2 ? 0
                : profile.origin() == CharacterProfile.Origin.LAPLACE ? 15 : 5;
        return SpellKnowledge.MAX_MANA + originBonus + evolutionBonus + (profile.factor() == CharacterProfile.Factor.RESERVE ? 40 : 0);
    }

    static int cost(ServerPlayer player, Spell spell) {
        return calculateCost(spell, SpellKnowledge.knowsSilent(player, spell), magicTraits(player));
    }

    static int calculateCost(Spell spell, boolean mastered, int traits) {
        int base = mastered && (traits & 1) != 0 ? Math.max(1, spell.cost * 4 / 5) : spell.cost;
        return base + ((traits & 2) != 0 ? 4 : 0);
    }

    static int magicTraits(ServerPlayer player) {
        var factor = profileOrDefault(player).factor();
        int traits = factor == CharacterProfile.Factor.CONTROL ? 1 : factor == CharacterProfile.Factor.POWER ? 2 : 0;
        if (EvolutionProgress.route(player) == EvolutionProgress.Route.LAPLACE) {
            int stage = EvolutionProgress.stage(player);
            if (stage >= 3) traits |= 1;
            if (stage >= 4) traits |= 2;
        }
        return traits;
    }

    static float damage(ServerPlayer player, float base) {
        return (magicTraits(player) & 2) != 0 ? base * 1.35F : base;
    }

    static int practices(ServerPlayer player) {
        return (magicTraits(player) & 1) != 0 ? 3 : 5;
    }

    static boolean hasHitogami(ServerPlayer player) {
        return profileOrDefault(player).hitogami();
    }

    static void regenerateHealth(ServerPlayer player) {
        if (profileOrDefault(player).factor() != CharacterProfile.Factor.REGENERATION
                || player.getHealth() >= player.getMaxHealth() || player.tickCount % 20 != 0
                || player.server.overworld().getGameTime() - player.getPersistentData().getLong(LAST_DAMAGE) < 60) {
            return;
        }
        if (SpellKnowledge.spendMana(player, 3)) {
            player.heal(1);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getAmount() > 0) {
            player.getPersistentData().putLong(LAST_DAMAGE, player.server.overworld().getGameTime());
        }
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("character")
                .executes(context -> {
                    CharacterMenu.open(context.getSource().getPlayerOrException());
                    return 1;
                })
                .then(Commands.literal("evolution").executes(context -> {
                    EvolutionMenu.open(context.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("white").executes(context ->
                        CharacterTravel.enter(context.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("invite")
                        .then(Commands.argument("player", EntityArgument.player()).executes(context ->
                                CharacterTravel.invite(context.getSource().getPlayerOrException(),
                                        EntityArgument.getPlayer(context, "player")) ? 1 : 0)))
                .then(Commands.literal("accept")
                        .then(Commands.argument("host", StringArgumentType.word()).executes(context ->
                                CharacterTravel.accept(context.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(context, "host")) ? 1 : 0)))
                .then(Commands.literal("say")
                        .then(Commands.argument("message", StringArgumentType.greedyString()).executes(context ->
                                CharacterTravel.say(context.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(context, "message")) ? 1 : 0)))
                .then(Commands.literal("leave").executes(context ->
                        CharacterTravel.leave(context.getSource().getPlayerOrException()) ? 1 : 0)));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CharacterProfile profile = get(player);
            if (profile == null) {
                CharacterMenu.open(player);
            } else {
                CharacterPackets.updateViewer(player, player, profile);
            }
        }
    }

    @SubscribeEvent
    public static void onTrack(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer target) {
            CharacterProfile profile = get(target);
            if (profile != null) {
                CharacterPackets.updateViewer(viewer, target, profile);
            }
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CharacterProfile profile = get(player);
            if (profile != null) {
                CharacterPackets.updateTracking(player, profile);
            }
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        var original = event.getOriginal().getPersistentData();
        if (original.contains(PROFILE, Tag.TAG_INT)) {
            event.getEntity().getPersistentData().putInt(PROFILE, original.getInt(PROFILE));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CharacterTravel.clearInvite(event.getEntity().getUUID());
    }
}
