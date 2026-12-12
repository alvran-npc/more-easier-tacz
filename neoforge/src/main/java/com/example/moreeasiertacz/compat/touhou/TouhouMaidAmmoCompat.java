package com.example.moreeasiertacz.compat.touhou;

import com.example.moreeasiertacz.registry.ModItems;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Optional Touhou Little Maid integration. This class is loaded reflectively only
 * after ModList confirms Touhou Little Maid is installed.
 *
 * The token is not an IAmmo/IAmmoBox, so players and ordinary mobs cannot use it
 * through TACZ's general ammo search. It only affects EntityMaid and only when the
 * maid actually has this item in her available inventory.
 */
public final class TouhouMaidAmmoCompat {
    public static void register() {
        NeoForge.EVENT_BUS.addListener(TouhouMaidAmmoCompat::onMaidTick);
    }

    public static void onMaidTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof EntityMaid maid) || maid.level().isClientSide) return;
        if (!hasSpatialMaidAmmo(maid)) return;

        ItemStack heldGun = maid.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(heldGun);
        if (gun == null) return;

        int currentMagazine = gun.getCurrentAmmoCount(heldGun);
        // Do not keep the magazine topped up while it is firing. It must reach zero
        // and pass through the ordinary TLM/TACZ empty-magazine/reload cooldown first.
        if (currentMagazine > 0) return;

        TimelessAPI.getCommonGunIndex(gun.getGunId(heldGun)).ifPresent(index -> {
            int capacity = Math.max(1, index.getGunData().getAmmoAmount());
            gun.setCurrentAmmoCount(heldGun, capacity);
        });
    }

    private static boolean hasSpatialMaidAmmo(EntityMaid maid) {
        // This is the same available-inventory view used by TLM's own TACZ compat
        // when it searches the maid's carried ammunition.
        var inventory = maid.getAvailableInv(true);
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && stack.is(ModItems.SPATIAL_MAID_AMMO.get())) return true;
        }
        return false;
    }

    private TouhouMaidAmmoCompat() {}
}
