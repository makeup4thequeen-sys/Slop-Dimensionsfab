package com.slopdims;

import java.util.List;
import java.util.function.Function;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Slop Dimensions (Fabric): custom ores, Slopsteel gear and creative tab.
 * The dimensions, biomes, ore generation, loot, recipes and advancements are
 * data files under src/main/resources/data/slopdims.
 */
public final class SlopDims implements ModInitializer {
    public static final String MOD_ID = "slopdims";

    public static Identifier id(final String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    // ------------------------------------------------------------------ ores
    public static final Block ROSITE_ORE = registerBlock("rosite_ore",
        props -> new DropExperienceBlock(UniformInt.of(3, 7), props),
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PINK)
            .strength(4.0F, 4.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE));

    public static final Block CHAOSIUM_ORE = registerBlock("chaosium_ore",
        props -> new DropExperienceBlock(UniformInt.of(4, 9), props),
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PURPLE)
            .strength(5.0F, 5.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.STONE));

    // ------------------------------------------------------------- materials
    public static final Item ROSITE_GEM = registerItem("rosite_gem", Item::new, new Item.Properties());
    public static final Item CHAOSIUM_GEM = registerItem("chaosium_gem", Item::new, new Item.Properties());
    public static final Item SLOPSTEEL_INGOT = registerItem("slopsteel_ingot", Item::new, new Item.Properties());

    // ----------------------------------------------------------------- tools
    // The first argument of SlopMaterials.damage is netherite's own attack damage argument.
    public static final Item SLOPSTEEL_SWORD = registerItem("slopsteel_sword", Item::new,
        new Item.Properties().sword(SlopMaterials.TOOL, SlopMaterials.damage(3.0F), -2.4F).fireResistant());

    public static final Item SLOPSTEEL_PICKAXE = registerItem("slopsteel_pickaxe", Item::new,
        new Item.Properties().pickaxe(SlopMaterials.TOOL, SlopMaterials.damage(1.0F), -2.8F).fireResistant());

    public static final Item SLOPSTEEL_AXE = registerItem("slopsteel_axe", Item::new,
        new Item.Properties().axe(SlopMaterials.TOOL, SlopMaterials.damage(5.0F), -3.0F).fireResistant());

    public static final Item SLOPSTEEL_SHOVEL = registerItem("slopsteel_shovel", Item::new,
        new Item.Properties().shovel(SlopMaterials.TOOL, SlopMaterials.damage(1.5F), -3.0F).fireResistant());

    public static final Item SLOPSTEEL_HOE = registerItem("slopsteel_hoe", Item::new,
        new Item.Properties().hoe(SlopMaterials.TOOL, SlopMaterials.damage(-4.0F), 0.0F).fireResistant());

    // ----------------------------------------------------------------- armor
    public static final Item SLOPSTEEL_HELMET = registerItem("slopsteel_helmet", Item::new,
        new Item.Properties().humanoidArmor(SlopMaterials.ARMOR, ArmorType.HELMET).fireResistant());

    public static final Item SLOPSTEEL_CHESTPLATE = registerItem("slopsteel_chestplate", Item::new,
        new Item.Properties().humanoidArmor(SlopMaterials.ARMOR, ArmorType.CHESTPLATE).fireResistant());

    public static final Item SLOPSTEEL_LEGGINGS = registerItem("slopsteel_leggings", Item::new,
        new Item.Properties().humanoidArmor(SlopMaterials.ARMOR, ArmorType.LEGGINGS).fireResistant());

    public static final Item SLOPSTEEL_BOOTS = registerItem("slopsteel_boots", Item::new,
        new Item.Properties().humanoidArmor(SlopMaterials.ARMOR, ArmorType.BOOTS).fireResistant());

    // ------------------------------------------------------------------- tab
    public static final CreativeModeTab SLOP_TAB = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("slop_tab")),
        FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.slopdims"))
            .icon(() -> SLOPSTEEL_SWORD.getDefaultInstance())
            .displayItems((params, output) -> {
                for (final Item item : List.of(
                    ROSITE_ORE.asItem(), CHAOSIUM_ORE.asItem(),
                    ROSITE_GEM, CHAOSIUM_GEM, SLOPSTEEL_INGOT,
                    SLOPSTEEL_SWORD, SLOPSTEEL_PICKAXE, SLOPSTEEL_AXE, SLOPSTEEL_SHOVEL, SLOPSTEEL_HOE,
                    SLOPSTEEL_HELMET, SLOPSTEEL_CHESTPLATE, SLOPSTEEL_LEGGINGS, SLOPSTEEL_BOOTS
                )) {
                    output.accept(item);
                }
            })
            .build());

    @Override
    public void onInitialize() {
        // All registration happens in the static initializers above, which run
        // when Fabric loads this class. Nothing else to do.
    }

    // --------------------------------------------------------------- helpers
    private static Item registerItem(final String name, final Function<Item.Properties, Item> factory,
                                     final Item.Properties properties) {
        final ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    private static Block registerBlock(final String name, final Function<BlockBehaviour.Properties, Block> factory,
                                       final BlockBehaviour.Properties properties) {
        final ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
        final Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties.setId(blockKey)));

        final ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
        Registry.register(BuiltInRegistries.ITEM, itemKey,
            new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        return block;
    }
}
