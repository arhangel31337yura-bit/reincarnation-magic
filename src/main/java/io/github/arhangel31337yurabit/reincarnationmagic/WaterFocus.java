package io.github.arhangel31337yurabit.reincarnationmagic;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ReincarnationMagic.ID)
public final class WaterFocus extends Item {
    private final School affinity;
    private final int discount;
    private static final int SPOKEN_TICKS = 30;
    private static final int SILENT_TICKS = 4;
    private static final int RECOVERY_TICKS = 10;
    private static final Map<UUID, Cast> CASTS = new HashMap<>();

    WaterFocus() {
        this(null, 0);
    }

    WaterFocus(School affinity, int discount) {
        super(new Item.Properties().stacksTo(1));
        this.affinity = affinity;
        this.discount = discount;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> tooltip,
                                net.minecraft.world.item.TooltipFlag flag) {
        if (affinity != null) {
            tooltip.add(Component.translatable("magic.reincarnation_magic.staff_affinity", affinity.title(), discount));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            begin(serverPlayer, hand, stack);
        }
        // Avoid swinging the hand on the client during silent preparation.
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            begin(serverPlayer, context.getHand(), stack);
        }
        return InteractionResult.CONSUME;
    }

    private static void begin(ServerPlayer player, InteractionHand hand, ItemStack stack) {
        if (player.isSpectator() || player.getCooldowns().isOnCooldown(ReincarnationMagic.WATER_FOCUS.get())
                || player.getCooldowns().isOnCooldown(stack.getItem())) {
            return;
        }

        Spell spell = SpellKnowledge.selected(player);
        boolean silent = player.isShiftKeyDown();
        if (silent && !SpellKnowledge.knowsSilent(player, spell)) {
            player.displayClientMessage(Component.translatable("magic.reincarnation_magic.practice_needed",
                    spell.title()), true);
            return;
        }
        WaterFocus focus = (WaterFocus) stack.getItem();
        int cost = Math.max(1, CharacterProfiles.cost(player, spell) - (spell.school == focus.affinity ? focus.discount : 0));
        if (!player.isCreative() && SpellKnowledge.mana(player) < cost) {
            player.displayClientMessage(Component.translatable("magic.reincarnation_magic.low_mana"), true);
            return;
        }
        int duration = silent ? SILENT_TICKS : SPOKEN_TICKS;
        if (silent && EvolutionProgress.route(player) == EvolutionProgress.Route.LAPLACE && EvolutionProgress.stage(player) >= 5) {
            duration = 2;
        }
        ServerLevel level = player.serverLevel();
        CASTS.put(player.getUUID(), new Cast(level, hand, stack, level.getGameTime() + duration, silent, spell, cost));
        player.getCooldowns().addCooldown(ReincarnationMagic.WATER_FOCUS.get(), duration + RECOVERY_TICKS);
        if (stack.getItem() != ReincarnationMagic.WATER_FOCUS.get()) {
            player.getCooldowns().addCooldown(stack.getItem(), duration + RECOVERY_TICKS);
        }

        if (!silent) {
            level.playSound(null, player, SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.PLAYERS, 0.8F, 1.3F);
            for (ServerPlayer listener : level.players()) {
                if (listener.distanceToSqr(player) <= 16 * 16) {
                    listener.displayClientMessage(
                            Component.translatable("cast.reincarnation_magic.spell", player.getDisplayName(), spell.title()),
                            true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        if (player.isAlive() && !player.isSpectator() && player.tickCount % 10 == 0) {
            SpellKnowledge.regenerate(player);
            CharacterProfiles.regenerateHealth(player);
        }
        Cast cast = CASTS.get(player.getUUID());
        if (cast == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (level != cast.level() || !player.isAlive() || player.isSpectator()
                || player.getItemInHand(cast.hand()) != cast.stack()) {
            CASTS.remove(player.getUUID());
            return;
        }

        long remaining = cast.releaseTick() - level.getGameTime();
        if (remaining <= 0) {
            CASTS.remove(player.getUUID());
            if (SpellKnowledge.spendMana(player, cast.cost())) {
                SpellEffects.release(player, cast.spell());
                EvolutionProgress.recordCast(player, cast.spell(), cast.silent());
                if (!cast.silent() && SpellKnowledge.recordPractice(player, cast.spell())) {
                    player.displayClientMessage(Component.translatable("magic.reincarnation_magic.silent_learned",
                            cast.spell().title()), true);
                }
            }
        } else if (!cast.silent() && remaining % 4 == 0) {
            MagicCircle.show(level, player, cast.spell().school, remaining);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CASTS.remove(event.getEntity().getUUID());
    }

    private record Cast(ServerLevel level, InteractionHand hand, ItemStack stack, long releaseTick, boolean silent, Spell spell, int cost) {}
}
