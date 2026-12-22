package com.kowalstwo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;

public final class ModTiers {
    public static final Tier STEEL = TierSortingRegistry.registerTier(
            new ForgeTier(
                    3,          // harvestLevel (jak diament)
                    920,        // durability
                    7.2F,       // mining speed (szybciej niż żelazo 6.0F)
                    2.6F,       // attackDamageBonus
                    16,         // enchantmentValue
                    net.minecraft.tags.BlockTags.NEEDS_DIAMOND_TOOL,
                    () -> Ingredient.of(KowalstwoMod.STALOWA_SZTABKA.get())
            ),
            new ResourceLocation(KowalstwoMod.MOD_ID, "steel"),
            List.of(Tiers.IRON),
            List.of(Tiers.NETHERITE)
    );

    private ModTiers() {
    }
}
