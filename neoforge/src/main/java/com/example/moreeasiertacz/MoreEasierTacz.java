package com.example.moreeasiertacz;

import com.example.moreeasiertacz.config.ShopConfig;
import com.example.moreeasiertacz.crafting.NetheriteAmmoBoxUpgradeHandler;
import com.example.moreeasiertacz.registry.ModBlocks;
import com.example.moreeasiertacz.registry.ModCreativeTabs;
import com.example.moreeasiertacz.registry.ModItems;
import com.example.moreeasiertacz.registry.ModMenus;
import com.example.moreeasiertacz.registry.ModVillagers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.reflect.Method;
import java.util.logging.Logger;

@Mod(MoreEasierTacz.MOD_ID)
public final class MoreEasierTacz {
    public static final String MOD_ID = "more_easier_tacz";
    public static final Logger LOGGER = Logger.getLogger("More Easier TACZ");

    public MoreEasierTacz(IEventBus modBus) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModVillagers.POI_TYPES.register(modBus);
        ModVillagers.PROFESSIONS.register(modBus);

        ShopConfig.load(FMLPaths.CONFIGDIR.get().resolve("more_easier_tacz.json"));
        NeoForge.EVENT_BUS.addListener(com.example.moreeasiertacz.villager.ArmoryTrades::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener(NetheriteAmmoBoxUpgradeHandler::onItemCrafted);

        // Avoid a verifier/class-loading dependency on Touhou Little Maid when absent.
        if (ModList.get().isLoaded("touhou_little_maid")) {
            try {
                Class<?> compat = Class.forName("com.example.moreeasiertacz.compat.touhou.TouhouMaidAmmoCompat", true,
                        MoreEasierTacz.class.getClassLoader());
                Method register = compat.getDeclaredMethod("register");
                register.invoke(null);
                LOGGER.info("Touhou Little Maid compatibility enabled.");
            } catch (ReflectiveOperationException | LinkageError exception) {
                LOGGER.warning("Touhou Little Maid was detected, but its compatibility hook could not be loaded: " + exception);
            }
        }

        LOGGER.info("More Easier TACZ 0.0.5-BETA initialized for NeoForge 1.21.1.");
    }
}
