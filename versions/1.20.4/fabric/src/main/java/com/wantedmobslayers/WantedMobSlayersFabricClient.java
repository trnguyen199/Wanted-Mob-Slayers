package com.wantedmobslayers;

import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.client.BountyBoardScreen;
import com.wantedmobslayers.client.BountyHudOverlay;
import com.wantedmobslayers.fabric.FabricNetworking;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.registry.ModRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screens.MenuScreens;

/**
 * Fabric 1.20.4 ClientModInitializer entrypoint.
 */
public class WantedMobSlayersFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModRegistries.BOUNTY_BOARD_MENU.get(), BountyBoardScreen::new);

        ClientPlayNetworking.registerGlobalReceiver(FabricNetworking.SYNC_CHANNEL, (client, handler, buf, responseSender) -> {
            BountyBoardOpenData data = BountyBoardOpenData.decode(buf);
            client.execute(() -> {
                if (client.player != null && client.player.containerMenu instanceof BountyBoardMenu menu) {
                    menu.updateOpenData(data);
                    if (client.screen instanceof BountyBoardScreen screen) {
                        screen.onSyncReceived();
                    }
                }
            });
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> BountyHudOverlay.render(guiGraphics));
    }
}
