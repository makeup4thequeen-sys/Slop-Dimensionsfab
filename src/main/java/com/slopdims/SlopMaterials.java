package com.slopdims;

import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Slopsteel stats. Every netherite number is multiplied by {@link #FACTOR}.
 *
 * Vanilla caps still apply in-game: the armor attribute stops at 30, armor
 * toughness at 20 and knockback resistance at 1.0, so the armor set maxes
 * those out well before the full 5.2x.
 */
public final class SlopMaterials {
    public static final float FACTOR = 5.2F;
    public static final float HELLSTEEL_FACTOR = 7.8F;

    // Netherite reference values
    private static final int NETHERITE_TOOL_DURABILITY = 2031;
    private static final float NETHERITE_TOOL_SPEED = 9.0F;
    private static final float NETHERITE_TOOL_BONUS = 4.0F;
    private static final int NETHERITE_ENCHANTABILITY = 15;
    private static final int NETHERITE_ARMOR_DURABILITY = 37;
    private static final float NETHERITE_TOUGHNESS = 3.0F;
    private static final float NETHERITE_KNOCKBACK_RESISTANCE = 0.1F;

    public static final TagKey<Item> REPAIRS_HELLSTEEL = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "repairs_hellsteel"));

    public static final TagKey<Item> REPAIRS_SLOPSTEEL =
        TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "repairs_slopsteel"));

    public static final ToolMaterial TOOL = new ToolMaterial(
        BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
        Math.round(NETHERITE_TOOL_DURABILITY * FACTOR),
        NETHERITE_TOOL_SPEED * FACTOR,
        NETHERITE_TOOL_BONUS * FACTOR,
        Math.round(NETHERITE_ENCHANTABILITY * FACTOR),
        REPAIRS_SLOPSTEEL
    );

    public static final ToolMaterial HELLSTEEL_TOOL = new ToolMaterial(
        BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
        Math.round(NETHERITE_TOOL_DURABILITY * HELLSTEEL_FACTOR),
        NETHERITE_TOOL_SPEED * HELLSTEEL_FACTOR,
        NETHERITE_TOOL_BONUS * HELLSTEEL_FACTOR,
        Math.round(NETHERITE_ENMERCHANTABILITY * HELLSTEEL_FACTOR),
        REPAIRS_HELLSTEEL
    );

    public static final ResourceKey<EquipmentAsset> HELLSTEEL_ARMOR_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "hellsteel"));

    public static final ArmorMaterial HELLSTEEL_ARMOR = new ArmorMaterial(
        Math.round(NETHERITE_ARMOR_DURABILITY * HELLSTEEL_FACTOR),
        Map.of(
            ArmorType.BOOTS, Math.round(3 * HELLSTEEL_FACTOR),
            ArmorType.LEGGINGS, Math.round(6 * HELLSTEEL_FACTOR),
            ArmorType.CHESTPLATE, Math.round(8 * HELLSTEEL_FACTOR),
            ArmorType.HELMET, Math.round(3 * HELLSTEEL_FACTOR),
            ArmorType.BODY, Math.round(19 * HELLSTEEL_FACTOR)
        ),
        Math.round(NETHERITE_ENMERCHANTABILITY * HELLSTEEL_FACTOR),
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        NETHERITE_TOUGHNESS * HELLSTEEL_FACTOR,
        NETHERITE_KNOCKBACK_RESISTANCE * HELLSTEEL_FACTOR,
        REPAIRS_HELLSTEEL,
        HELLSTEEL_ARMOR_ASSET
    );

    public static final ResourceKey<EquipmentAsset> ARMOR_ASSET = ResourceKey.create(
        EquipmentAssets.ROOT_ID,
        Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "slopsteel")
    );

    public static final ArmorMaterial ARMOR = new ArmorMaterial(
        Math.round(NETHERITE_ARMOR_DURABILITY * FACTOR),
        Map.of(
            ArmorType.BOOTS, Math.round(3 * FACTOR),
            ArmorType.LEGGINGS, Math.round(6 * FACTOR),
            ArmorType.CHESTPLATE, Math.round(8 * FACTOR),
            ArmorType.HELMET, Math.round(3 * FACTOR),
            ArmorType.BODY, Math.round(19 * FACTOR)
        ),
        Math.round(NETHERITE_ENCHANTABILITY * FACTOR),
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        NETHERITE_TOUGHNESS * FACTOR,
        NETHERITE_KNOCKBACK_RESISTANCE * FACTOR,
        REPAIRS_SLOPSTEEL,
        ARMOR_ASSET
    );

    /**
     * Converts a netherite tool's attack damage argument into the Slopsteel one.
     * Total damage = 1 (hand) + argument + material bonus, so this makes the
     * total exactly FACTOR times the netherite tool's total.
     */
    public static float damage(final float netheriteArgument) {
        return damage(netheriteArgument, FACTOR);
    }

    public static float damage(final float netheriteArgument, final float factor) {
        final float netheriteTotal = 1.0F + netheriteArgument + NETHERITE_TOOL_BONUS;
        return netheriteTotal * factor - 1.0F - NETHERITE_TOOL_BONUS * factor;
    }

    private SlopMaterials() {
    }
}
