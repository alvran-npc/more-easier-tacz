package com.example.moreeasiertacz.compat.touhou;

import com.example.moreeasiertacz.config.ShopConfig;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Optional TLM integration. This class is loaded reflectively only after ModList confirms
 * touhou_little_maid is present, so its EntityMaid linkage is never resolved in a no-maid install.
 */
public final class TouhouMaidAmmoCompat {
    public static void register() {
        NeoForge.EVENT_BUS.addListener(TouhouMaidAmmoCompat::onMaidTick);
    }

    public static void onMaidTick(EntityTickEvent.Pre event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof EntityMaid maid) || maid.level().isClientSide) return;
        if (!ShopConfig.isMaidInfiniteAmmoEnabled()) return;

        ItemStack heldGun = maid.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(heldGun);
        if (gun == null) return;

        TimelessAPI.getCommonGunIndex(gun.getGunId(heldGun)).ifPresent(index -> {
            // Refill before the maid's AI tick. The normal TLM TACZ task therefore never
            // reaches its NO_AMMO/reload path for a magazine-fed gun. This is server-only.
            int magazineCapacity = Math.max(1, index.getGunData().getAmmoAmount());
            if (gun.getCurrentAmmoCount(heldGun) < magazineCapacity) {
                gun.setCurrentAmmoCount(heldGun, magazineCapacity);
            }
        });
    }

    private TouhouMaidAmmoCompat() {}
}
