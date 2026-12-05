package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class SpellBook extends Item {
    private final Spell spell;

    SpellBook(Spell spell) {
        super(new Item.Properties().stacksTo(1));
        this.spell = spell;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer && !serverPlayer.isSpectator()) {
            boolean learned = SpellKnowledge.learn(serverPlayer, spell);
            String key = learned ? "magic.reincarnation_magic.learned" : "magic.reincarnation_magic.already_known";
            player.displayClientMessage(Component.translatable(key, spell.title()), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
