package com.example.moreeasiertacz.registry;

import com.example.moreeasiertacz.MoreEasierTacz;
import com.example.moreeasiertacz.shop.ArmoryShopMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MoreEasierTacz.MOD_ID);
    public static final Supplier<MenuType<ArmoryShopMenu>> ARMORY_SHOP = MENUS.register("armory_shop",
            () -> IMenuTypeExtension.create(ArmoryShopMenu::new));
    private ModMenus() {}
}
