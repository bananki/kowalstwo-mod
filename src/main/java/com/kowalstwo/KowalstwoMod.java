package com.kowalstwo;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(KowalstwoMod.MOD_ID)
public class KowalstwoMod {
    public static final String MOD_ID = "kowalstwo";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<Item> MLOT_KOWALSKI = ITEMS.register("mlot_kowalski",
            () -> new Item(new Item.Properties().durability(250)));

    public static final RegistryObject<Item> ROZGRZANA_SZTABKA = ITEMS.register("rozgrzana_sztabka",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<CreativeModeTab> KOWALSTWO_TAB = CREATIVE_MODE_TABS.register("kowalstwo_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.kowalstwo"))
                    .icon(() -> new ItemStack(MLOT_KOWALSKI.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(MLOT_KOWALSKI.get());
                        output.accept(ROZGRZANA_SZTABKA.get());
                    }).build());

    public KowalstwoMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);
    }
}
