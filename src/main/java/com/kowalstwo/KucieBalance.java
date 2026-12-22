package com.kowalstwo;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class KucieBalance {
    private KucieBalance() {
    }

    public static int getRequiredHits(ItemStack input) {
        if (input.is(Items.COPPER_INGOT)) {
            return 3;
        }
        if (input.is(Items.GOLD_INGOT)) {
            return 4;
        }
        if (input.is(KowalstwoMod.ROZGRZANA_SZTABKA.get())) {
            return 5;
        }
        if (input.is(KowalstwoMod.STALOWA_SZTABKA.get())) {
            return 6;
        }
        if (input.is(KowalstwoMod.HARTOWANE_OSTRZE.get())) {
            return 4;
        }
        return 5;
    }

    public static ItemStack getCraftResult(ItemStack input) {
        if (input.is(Items.COPPER_INGOT)) {
            return new ItemStack(KowalstwoMod.REKOJESC.get());
        }
        if (input.is(Items.GOLD_INGOT)) {
            return new ItemStack(KowalstwoMod.KILOF_KOWALSKI.get());
        }
        if (input.is(KowalstwoMod.ROZGRZANA_SZTABKA.get())) {
            return new ItemStack(KowalstwoMod.OSTRZE_MIECZA.get());
        }
        if (input.is(KowalstwoMod.HARTOWANE_OSTRZE.get())) {
            return new ItemStack(KowalstwoMod.KOWALSKI_MIECZ.get());
        }
        if (input.is(KowalstwoMod.STALOWA_SZTABKA.get())) {
            return new ItemStack(KowalstwoMod.TOPOR_KOWALSKI.get());
        }
        return ItemStack.EMPTY;
    }
}
