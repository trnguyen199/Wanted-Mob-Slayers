package com.wantedmobslayers.client;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.client.gui.ScreenManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Forge 1.16.5 client setup and HUD overlay registration.
 */
public final class WantedMobSlayersForgeClient {
    private WantedMobSlayersForgeClient() {
    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBusEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> ScreenManager.register(
                    ModRegistries.BOUNTY_BOARD_CONTAINER.get(),
                    BountyBoardScreen::new
            ));
        }
    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeBusEvents {
        @SubscribeEvent
        public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
            if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
                BountyHudOverlay.render(event.getMatrixStack());
            }
        }
    }
}
