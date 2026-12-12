package com.example.moreeasiertacz.client;

import com.example.moreeasiertacz.MoreEasierTacz;
import com.example.moreeasiertacz.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Client-only registrations for menu screens. */
@EventBusSubscriber(
        modid = MoreEasierTacz.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ClientModEvents {

    private ClientModEvents() {
    }

    /**
     * NeoForge 1.21.1 requires menu screens to be registered through this event.
     * MenuScreens.register(...) is private in this version of Minecraft.
     */
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ARMORY_SHOP.get(), ArmoryShopScreen::new);
    }
}
