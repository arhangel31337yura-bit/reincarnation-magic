package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class CosmeticOutfit extends Item {
    private final int pattern;

    CosmeticOutfit(int pattern) {
        super(new Item.Properties().stacksTo(1));
        this.pattern = pattern;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer && !serverPlayer.isSpectator()
                && CharacterProfiles.wear(serverPlayer, pattern)) {
            player.displayClientMessage(Component.translatable("character.reincarnation_magic.outfit_worn", stack.getHoverName()), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
