package com.example.moreeasiertacz.registry;

import com.example.moreeasiertacz.MoreEasierTacz;
import com.example.moreeasiertacz.config.ShopConfig;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;
import java.util.function.Supplier;

public final class ModVillagers {
    public static final ResourceKey<PoiType> ARMORY_POI_KEY = ResourceKey.create(
            Registries.POINT_OF_INTEREST_TYPE,
            ResourceLocation.fromNamespaceAndPath(MoreEasierTacz.MOD_ID, "armory_dealer"));

    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, MoreEasierTacz.MOD_ID);
    public static final DeferredRegister<VillagerProfession> PROFESSIONS = DeferredRegister.create(Registries.VILLAGER_PROFESSION, MoreEasierTacz.MOD_ID);

    public static final Supplier<PoiType> ARMORY_POI = POI_TYPES.register("armory_dealer", () -> new PoiType(
            Set.copyOf(ModBlocks.ARMORY_GUNTECH_TABLE.get().getStateDefinition().getPossibleStates()), 1, 1));

    public static final Supplier<VillagerProfession> ARMORY_DEALER = PROFESSIONS.register("armory_dealer", () ->
            new VillagerProfession("armory_dealer",
                    holder -> ShopConfig.isVillagerProfessionEnabled() && holder.is(ARMORY_POI_KEY),
                    holder -> ShopConfig.isVillagerProfessionEnabled() && holder.is(ARMORY_POI_KEY),
                    ImmutableSet.of(), ImmutableSet.of(), SoundEvents.VILLAGER_WORK_WEAPONSMITH));

    private ModVillagers() {}
}
