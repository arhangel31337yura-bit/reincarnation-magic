package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ReincarnationMagic.ID, value = Dist.CLIENT)
public final class ClientCharacterEvents {
    private ClientCharacterEvents() {}

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientProfiles.clear();
    }
}
