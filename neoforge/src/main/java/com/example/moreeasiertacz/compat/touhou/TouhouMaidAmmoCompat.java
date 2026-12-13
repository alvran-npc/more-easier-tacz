package com.example.moreeasiertacz.compat.touhou;

import com.example.moreeasiertacz.registry.ModItems;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Optional Touhou Little Maid integration. This class is loaded reflectively only
 * after ModList confirms Touhou Little Maid is installed.
 *
 * The token is not an IAmmo/IAmmoBox, so players and ordinary mobs cannot use it
 * through TACZ's general ammo search. It only affects EntityMaid and only when the
 * maid actually has this item in her available inventory.
 */
public final class TouhouMaidAmmoCompat {
    private static final long MAID_RELOAD_DELAY_TICKS = 20L;
    private static final Map<EntityMaid, ReloadState> EMPTY_MAGAZINE_SINCE = new WeakHashMap<>();

    private record ReloadState(ResourceLocation gunId, long emptySinceTick) {}
    public static void register() {
        NeoForge.EVENT_BUS.addListener(TouhouMaidAmmoCompat::onMaidTick);
    }

    public static void onMaidTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof EntityMaid maid) || maid.level().isClientSide) return;
        if (!hasSpatialMaidAmmo(maid)) {
            EMPTY_MAGAZINE_SINCE.remove(maid);
            return;
        }

        ItemStack heldGun = maid.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(heldGun);
        if (gun == null) {
            EMPTY_MAGAZINE_SINCE.remove(maid);
            return;
        }

        int currentMagazine = gun.getCurrentAmmoCount(heldGun);
        if (currentMagazine > 0) {
            EMPTY_MAGAZINE_SINCE.remove(maid);
            return;
        }

        // Spatial Maid Ammo grants an unlimited reserve, not instant reloads.
        // Wait exactly 20 server ticks (1 second) from the moment this gun is first
        // observed empty, then refill its magazine. Other entities and players are
        // never considered by this handler.
        ResourceLocation gunId = gun.getGunId(heldGun);
        long now = maid.level().getGameTime();
        ReloadState state = EMPTY_MAGAZINE_SINCE.get(maid);
        if (state == null || !state.gunId().equals(gunId)) {
            EMPTY_MAGAZINE_SINCE.put(maid, new ReloadState(gunId, now));
            return;
        }
        if (now - state.emptySinceTick() < MAID_RELOAD_DELAY_TICKS) {
            return;
        }

        TimelessAPI.getCommonGunIndex(gunId).ifPresent(index -> {
            int capacity = Math.max(1, index.getGunData().getAmmoAmount());
            gun.setCurrentAmmoCount(heldGun, capacity);
        });
        EMPTY_MAGAZINE_SINCE.remove(maid);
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
