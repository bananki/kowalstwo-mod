package com.kowalstwo;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.client.event.EntityRenderersEvent;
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

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<Item> MLOT_KOWALSKI = ITEMS.register("mlot_kowalski",
            () -> new Item(new Item.Properties().durability(250)));

    public static final RegistryObject<Item> ROZGRZANA_SZTABKA = ITEMS.register("rozgrzana_sztabka",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> STALOWA_SZTABKA = ITEMS.register("stalowa_sztabka",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> REKOJESC = ITEMS.register("rekojesc",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> OSTRZE_MIECZA = ITEMS.register("ostrze_miecza",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> HARTOWANE_OSTRZE = ITEMS.register("hartowane_ostrze",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> KOWALSKI_MIECZ = ITEMS.register("kowalski_miecz",
            () -> new SwordItem(Tiers.IRON, 9, -2.6F, new Item.Properties().durability(450)));

    public static final RegistryObject<Item> TOPOR_KOWALSKI = ITEMS.register("topor_kowalski",
            () -> new AxeItem(Tiers.IRON, 10.0F, -3.0F, new Item.Properties().durability(520)));

    public static final RegistryObject<Item> KILOF_KOWALSKI = ITEMS.register("kilof_kowalski",
            () -> new PickaxeItem(Tiers.IRON, 4, -2.8F, new Item.Properties().durability(560)));

    // Stalowy komplet: ~13 dmg i 1.2 attack speed na mieczu, szybsze kopanie/ścinanie
    public static final RegistryObject<Item> STALOWY_MIECZ = ITEMS.register("stalowy_miecz",
            () -> new SwordItem(ModTiers.STEEL, 9, -2.8F, new Item.Properties().durability(1150)));

    public static final RegistryObject<Item> STALOWY_KILOF = ITEMS.register("stalowy_kilof",
            () -> new PickaxeItem(ModTiers.STEEL, 3, -2.6F, new Item.Properties().durability(1250)));

    public static final RegistryObject<Item> STALOWA_SIEKIERA = ITEMS.register("stalowa_siekiera",
            () -> new AxeItem(ModTiers.STEEL, 7.5F, -2.8F, new Item.Properties().durability(1300)));

    public static final RegistryObject<Block> KOWADLO_KOWALSKIE = BLOCKS.register("kowadlo_kowalskie",
            () -> new KowadloBlock(BlockBehaviour.Properties.of()
                    .strength(4.0F, 1200.0F)
                    .sound(SoundType.ANVIL)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Item> KOWADLO_KOWALSKIE_ITEM = ITEMS.register("kowadlo_kowalskie",
            () -> new BlockItem(KOWADLO_KOWALSKIE.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<KowadloBlockEntity>> KOWADLO_BE =
            BLOCK_ENTITIES.register("kowadlo_kowalskie",
                    () -> BlockEntityType.Builder.of(KowadloBlockEntity::new, KOWADLO_KOWALSKIE.get()).build(null));

    public static final RegistryObject<Block> PIEC_HUTNICZY = BLOCKS.register("piec_hutniczy",
            () -> new PiecHutniczyBlock(BlockBehaviour.Properties.of()
                    .strength(3.5F, 600.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Item> PIEC_HUTNICZY_ITEM = ITEMS.register("piec_hutniczy",
            () -> new BlockItem(PIEC_HUTNICZY.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<PiecHutniczyBlockEntity>> PIEC_HUTNICZY_BE =
            BLOCK_ENTITIES.register("piec_hutniczy",
                    () -> BlockEntityType.Builder.of(PiecHutniczyBlockEntity::new, PIEC_HUTNICZY.get()).build(null));

    public static final RegistryObject<CreativeModeTab> KOWALSTWO_TAB = CREATIVE_MODE_TABS.register("kowalstwo_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.kowalstwo"))
                    .icon(() -> new ItemStack(PIEC_HUTNICZY_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(PIEC_HUTNICZY_ITEM.get());
                        output.accept(KOWADLO_KOWALSKIE_ITEM.get());
                        output.accept(MLOT_KOWALSKI.get());
                        output.accept(ROZGRZANA_SZTABKA.get());
                        output.accept(STALOWA_SZTABKA.get());
                        output.accept(REKOJESC.get());
                        output.accept(OSTRZE_MIECZA.get());
                        output.accept(HARTOWANE_OSTRZE.get());
                        output.accept(KOWALSKI_MIECZ.get());
                        output.accept(TOPOR_KOWALSKI.get());
                        output.accept(KILOF_KOWALSKI.get());
                        output.accept(STALOWY_MIECZ.get());
                        output.accept(STALOWY_KILOF.get());
                        output.accept(STALOWA_SIEKIERA.get());
                    }).build());

    public KowalstwoMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        modEventBus.addListener(this::onRegisterRenderers);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new HartowanieEvents());
    }

    private void onRegisterRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(KOWADLO_BE.get(), KowadloBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(PIEC_HUTNICZY_BE.get(), PiecHutniczyBlockEntityRenderer::new);
    }
}
