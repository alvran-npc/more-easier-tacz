package com.example.moreeasiertacz.shop;

import net.minecraft.resources.ResourceLocation;

public record ShopEntry(ResourceLocation id, Type type, String category, int price, int outputCount) {
    public enum Type { GUN, AMMO }
}
