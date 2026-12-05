package io.github.arhangel31337yurabit.reincarnationmagic.mixin;

import io.github.arhangel31337yurabit.reincarnationmagic.ClientProfiles;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class CharacterSkinMixin {
    // Official names in the development client and SRG names in Forge 1.20.1 distributions.
    @Inject(method = {"getSkinTextureLocation", "m_108560_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void reincarnationMagic$skin(CallbackInfoReturnable<ResourceLocation> result) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        ResourceLocation skin = ClientProfiles.skin(player.getUUID());
        if (skin != null) {
            result.setReturnValue(skin);
        }
    }

    @Inject(method = {"getModelName", "m_108564_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void reincarnationMagic$model(CallbackInfoReturnable<String> result) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        if (ClientProfiles.skin(player.getUUID()) != null) {
            result.setReturnValue("default");
        }
    }
}
