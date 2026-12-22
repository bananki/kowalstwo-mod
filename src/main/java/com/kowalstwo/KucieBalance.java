package com.kowalstwo;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public final class KucieBalance {
    private KucieBalance() {}

    public static int getRequiredHits(ItemStack output) {
        if (output.isEmpty()) {
            return 8;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(output.getItem());
        if (id == null) {
            return 8;
        }
        return switch (id.getPath()) {
            case "noz_kowalski", "sztylet" -> 4;
            case "toporek_drwala" -> 6;
            case "ostrze_miecza", "miecz_kowalski", "kowalski_miecz" -> 9;
            case "morgensztern", "buzdygan" -> 13;
            case "poltorak" -> 17;
            case "halabarda" -> 22;
            case "miecz_dwureczny" -> 28;
            default -> 8;
        };
    }
}
