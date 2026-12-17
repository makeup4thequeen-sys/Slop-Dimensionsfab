package com.slopdims;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.slopdims.storage.TripleChestBlock;
import com.slopdims.storage.TripleChestBlockEntity;
import java.util.function.Function;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import com.slopdims.progression.EmeraldPrestige;
import com.slopdims.progression.RankUpTokenItem;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

/**
 * Slop Dimensions (Fabric): custom ores, Slopsteel gear, portal keys, the Fire item,
 * and a custom music disc.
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

    public static final Block HELL_SLOP_ORE = registerBlock("hell_slop_ore",
        props -> new DropExperienceBlock(UniformInt.of(3, 7), props),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(5.0F, 5.0F)
            .requiresCorrectToolForDrops().sound(SoundType.NETHER_GOLD_ORE));

    public static final Block HEART_CRYSTAL_ORE = registerBlock("heart_crystal_ore",
        props -> new DropExperienceBlock(UniformInt.of(1, 3), props),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(4.0F, 4.0F)
            .requiresCorrectToolForDrops().sound(SoundType.AMETHYST));

    // Deepslate counterparts for Overworld ores only. Hell Slop remains Nether-only.
    public static final Block DEEPSLATE_ROSITE_ORE = registerBlock("deepslate_rosite_ore",
        props -> new DropExperienceBlock(UniformInt.of(3, 7), props),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.5F, 4.5F)
            .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
    public static final Block DEEPSLATE_CHAOSIUM_ORE = registerBlock("deepslate_chaosium_ore",
        props -> new DropExperienceBlock(UniformInt.of(4, 9), props),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(5.5F, 5.5F)
            .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));
    public static final Block DEEPSLATE_HEART_CRYSTAL_ORE = registerBlock("deepslate_heart_crystal_ore",
        props -> new DropExperienceBlock(UniformInt.of(1, 3), props),
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(4.5F, 4.5F)
            .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE));

    // ----------------------------------------------------------- alpha blocks
    // Built from textures from the old Alpha era. They make up the Alpha island in The Jumble.
    public static final Block ALPHA_GRASS = registerBlock("alpha_grass", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).strength(0.6F).sound(SoundType.GRASS));

    public static final Block ALPHA_DIRT = registerBlock("alpha_dirt", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5F).sound(SoundType.GRAVEL));

    public static final Block ALPHA_WOOD = registerBlock("alpha_wood", RotatedPillarBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F).sound(SoundType.WOOD));

    /** Solid, opaque leaves like Alpha on Fast graphics. They do not decay. */
    public static final Block ALPHA_LEAF = registerBlock("alpha_leaf", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2F).sound(SoundType.GRASS));

    public static final Block ALPHA_COBBLESTONE = registerBlock("alpha_cobblestone", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F)
            .requiresCorrectToolForDrops().sound(SoundType.STONE));

    // ---------------------------------------------------------------- portals
    // Portal blocks have no item. They are summoned by the keys below.
    public static final Block BLOSSOM_PORTAL = registerBlockWithoutItem("blossom_portal",
        SlopPortalBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PINK)
            .noCollision()
            .noOcclusion()
            .instabreak()
            .lightLevel(state -> 11)
            .sound(SoundType.GLASS));

    public static final Block HELL_GATE_PORTAL = registerBlockWithoutItem("hell_gate_portal",
        SlopPortalBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .noCollision().noOcclusion().instabreak().lightLevel(state -> 13).sound(SoundType.GLASS));

    public static final Block JUMBLE_PORTAL = registerBlockWithoutItem("jumble_portal",
        SlopPortalBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_CYAN)
            .noCollision()
            .noOcclusion()
            .instabreak()
            .lightLevel(state -> 11)
            .sound(SoundType.GLASS));

    public static final Block WONDERLAND_PORTAL = registerBlockWithoutItem("wonderland_portal",
        SlopPortalBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GREEN)
            .noCollision()
            .noOcclusion()
            .instabreak()
            .lightLevel(state -> 11)
            .sound(SoundType.GLASS));

    /** Vanilla-traveling Nether portal that accepts non-rectangular frames. */
    public static final Block FLEXIBLE_NETHER_PORTAL = registerBlockWithoutItem("flexible_nether_portal",
        FlexibleNetherPortalBlock::new,
        BlockBehaviour.Properties.of().noCollision().noOcclusion().noLootTable()
            .lightLevel(state -> 11).sound(SoundType.GLASS));

    // ----------------------------------------------------------- Jumblewood
    public static final Block JUMBLEWOOD_LOG = registerBlock("jumblewood_log",
        RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
            .strength(2.0F).sound(SoundType.WOOD));
    public static final Block STRIPPED_JUMBLEWOOD_LOG = registerBlock("stripped_jumblewood_log",
        RotatedPillarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
            .strength(2.0F).sound(SoundType.WOOD));
    public static final Block JUMBLEWOOD_PLANKS = registerBlock("jumblewood_planks",
        Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
            .strength(2.0F).sound(SoundType.WOOD));

    // A single storage block with three full double-chest pages (162 slots).
    public static final Block TRIPLE_CHEST = registerBlock("triple_chest",
        TripleChestBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
            .strength(2.5F, 2.5F).sound(SoundType.WOOD));
    public static final BlockEntityType<TripleChestBlockEntity> TRIPLE_CHEST_ENTITY =
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, id("triple_chest")),
            new BlockEntityType<>(TripleChestBlockEntity::new, Set.of(TRIPLE_CHEST)));


    // ------------------------------------------------------------- materials
    public static final Item HEART_CRYSTAL = registerItem("heart_crystal", HeartCrystalItem::new,
        new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
    public static final Item ROSITE_GEM = registerItem("rosite_gem", Item::new, new Item.Properties());
    public static final Item CHAOSIUM_GEM = registerItem("chaosium_gem", Item::new, new Item.Properties());
    public static final Item SLOPSTEEL_INGOT = registerItem("slopsteel_ingot", Item::new, new Item.Properties().rarity(Rarity.EPIC));
    public static final Item HELL_SLOP = registerItem("hell_slop", Item::new, new Item.Properties());
    public static final Item HELL_SLOP_INGOT = registerItem("hell_slop_ingot", LegendaryItem::new, new Item.Properties().fireResistant());
    public static final Item HELLSTEEL_UPGRADE_SMITHING_TEMPLATE = registerItem("hellsteel_upgrade_smithing_template", Item::new, new Item.Properties().fireResistant());
    public static final Item RANK_UP_TOKEN = registerItem("rank_up_token", RankUpTokenItem::new, new Item.Properties().stacksTo(1));
    public static final Item HELL_GATE_KEY = registerItem("hell_gate_key", props -> new PortalKeyItem(props, HELL_GATE_PORTAL), new Item.Properties().stacksTo(1));
    public static final Item PIRATE_SHOP_TOKEN_2026 = registerItem("pirate_shop_token_2026", Item::new, new Item.Properties().stacksTo(2));
    public static final Item PIRATE_SHOP_TOKEN_2027 = registerItem("pirate_shop_token_2027", Item::new, new Item.Properties().stacksTo(2));
    /** Mythic relic discovered in the sealed archive beneath Jujutsu Tech. */
    public static final Item SHRINE_SCROLL = registerItem("shrine_scroll", ShrineScrollItem::new,
        new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

    /** The classic ingredient for chainmail armor. Found in Jumble and Bloom dungeon chests. */
    public static final Item FIRE = registerItem("fire", Item::new, new Item.Properties());
    public static final Item POPEYES_BISCUIT = registerItem("popeyes_biscuit", PopeyesBiscuitItem::new,
        new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    public static final Item MODEL_TRAIN = registerItem("model_train", Item::new, new Item.Properties().stacksTo(1));
    public static final Item GEIGER_COUNTER = registerItem("geiger_counter", Item::new, new Item.Properties().stacksTo(1));
    /** SCP-426: the toaster that makes its carrier speak as the toaster itself. */
    public static final Item SCP_426 = registerItem("scp_426", Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
    public static final Item GREEN_LANTERN_RING = registerItem("green_lantern_ring", Item::new, new Item.Properties().stacksTo(1));
    public static final FlowingFluid ALPHA_LAVA_FLOWING = Registry.register(BuiltInRegistries.FLUID,
        ResourceKey.create(Registries.FLUID, id("flowing_alpha_lava")), new AlphaLavaFluid.Flowing());
    public static final FlowingFluid ALPHA_LAVA_STILL = Registry.register(BuiltInRegistries.FLUID,
        ResourceKey.create(Registries.FLUID, id("alpha_lava")), new AlphaLavaFluid.Source());
    public static final Block ALPHA_LAVA = registerBlockWithoutItem("alpha_lava",
        props -> new LiquidBlock(ALPHA_LAVA_STILL, props), BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA));
    public static final Item ALPHA_LAVA_BUCKET = registerItem("alpha_lava_bucket",
        props -> new BucketItem(ALPHA_LAVA_STILL, props), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    // ----------------------------------------------------------- status effects
    // Popeyes Biscuit achievements are split between crafting and surviving Dry Mouth.
    public static final Holder<MobEffect> DRY_MOUTH = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT, id("dry_mouth"),
        new MobEffect(MobEffectCategory.HARMFUL, 0xD6B36A) {
            @Override
            public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
                // Include the final tick so surviving the complete effect can award the challenge.
                return duration <= 1 || duration % 40 == 0;
            }

            @Override
            public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
                // The final tick means the full 45-second effect elapsed without water.
                final var dryMouth = entity.getEffect(DRY_MOUTH);
                if (dryMouth != null && dryMouth.getDuration() <= 1
                        && entity instanceof ServerPlayer player && level.getServer() != null) {
                    final var advancement = level.getServer().getAdvancements().get(id("popeyes_biscuit"));
                    if (advancement != null) {
                        player.getAdvancements().award(advancement, "survived_dry_mouth");
                    }
                }
                // Dry Mouth removes half a heart every two seconds, but never
                // reduces the affected entity below two hearts.
                if (entity.getHealth() > 4.0F) {
                    entity.setHealth(Math.max(4.0F, entity.getHealth() - 1.0F));
                }
                return true;
            }
        });

    public static final Holder<MobEffect> SPINAL_SURGE = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT, id("spinal_surge"),
        new MobEffect(MobEffectCategory.BENEFICIAL, 0x8FD7E8) {
            @Override
            public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
                return duration % Math.max(1, 40 >> amplifier) == 0;
            }

            @Override
            public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
                entity.heal(1.0F + amplifier);
                return true;
            }
        });

    public static final Holder<MobEffect> NERVE_ROT = Registry.registerForHolder(
        BuiltInRegistries.MOB_EFFECT, id("nerve_rot"),
        new MobEffect(MobEffectCategory.HARMFUL, 0xA56B9B) {
            @Override
            public boolean shouldApplyEffectTickThisTick(final int duration, final int amplifier) {
                return duration % Math.max(1, 40 >> amplifier) == 0;
            }

            @Override
            public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
                entity.hurtServer(level, level.damageSources().magic(), 1.0F + amplifier);
                return true;
            }
        });

    // ------------------------------------------------------------------ keys
    public static final Item BLOSSOM_KEY = registerItem("blossom_key",
        props -> new PortalKeyItem(props, BLOSSOM_PORTAL), new Item.Properties().stacksTo(1));
    public static final Item JUMBLE_KEY = registerItem("jumble_key",
        props -> new PortalKeyItem(props, JUMBLE_PORTAL), new Item.Properties().stacksTo(1));
    public static final Item WONDERLAND_KEY = registerItem("wonderland_key",
        props -> new PortalKeyItem(props, WONDERLAND_PORTAL), new Item.Properties().stacksTo(1));

    // ----------------------------------------------------------------- tools
    // The first argument of SlopMaterials.damage is netherite's own attack damage argument.
    public static final Item SLOPSTEEL_SWORD = registerItem("slopsteel_sword", Item::new,
        new Item.Properties().sword(SlopMaterials.TOOL, SlopMaterials.damage(3.0F), -2.4F).fireResistant().rarity(Rarity.EPIC));

    public static final Item SLOPSTEEL_PICKAXE = registerItem("slopsteel_pickaxe", Item::new,
        new Item.Properties().pickaxe(SlopMaterials.TOOL, SlopMaterials.damage(1.0F), -2.8F).fireResistant().rarity(Rarity.EPIC));

    public static final Item SLOPSTEEL_AXE = registerItem("slopsteel_axe", Item::new,
        new Item.Properties().axe(SlopMaterials.TOOL, SlopMaterials.damage(5.0F), -3.0F).fireResistant().rarity(Rarity.EPIC));

    public static final Item SLOPSTEEL_SHOVEL = registerItem("slopsteel_shovel", Item::new,
        new Item.Properties().shovel(SlopMaterials.TOOL, SlopMaterials.damage(1.5F), -3.0F).fireResistant().rarity(Rarity.EPIC));

    public static final Item SLOPSTEEL_HOE = registerItem("slopsteel_hoe", Item::new,
        new Item.Properties().hoe(SlopMaterials.TOOL, SlopMaterials.damage(-4.0F), 0.0F).fireResistant().rarity(Rarity.EPIC));

    // ----------------------------------------------------------------- armor
    public static final Item SLOPSTEEL_HELMET = registerItem("slopsteel_helmet", Item::new,
        new Item.Properties().humanoidArmor(SlopMaterials.ARMOR, ArmorType.HELMET).fireResistant().rarity(Rarity.EPIC));

    public static final Item SLOPSTEEL_CHESTPLATE = registerItem("slopsteel_chestplate", Item::new,
        new Item.Properties().humanoidArmor(SlopMaterials.ARMOR, ArmorType.CHESTPLATE).fireResistant().rarity(Rarity.EPIC));

    public static final Item SLOPSTEEL_LEGGINGS = registerItem("slopsteel_leggings", Item::new,
        new Item.Properties().humanoidArmor(SlopMaterials.ARMOR, ArmorType.LEGGINGS).fireResistant().rarity(Rarity.EPIC));

    public static final Item SLOPSTEEL_BOOTS = registerItem("slopsteel_boots", Item::new,
        new Item.Properties().humanoidArmor(SlopMaterials.ARMOR, ArmorType.BOOTS).fireResistant().rarity(Rarity.EPIC));

    // Jujutsu weapons use authored 3D item geometry; both are below Sword of Rupture (EA).
    public static final Item PLAYFUL_CLOUD = registerItem("playful_cloud", Item::new,
        new Item.Properties().sword(SlopMaterials.HELLSTEEL_TOOL,
            SlopMaterials.damage(12.0F, SlopMaterials.HELLSTEEL_FACTOR), -2.8F)
            .fireResistant().rarity(Rarity.EPIC));
    public static final Item INVERTED_SPEAR_OF_HEAVEN = registerItem("inverted_spear_of_heaven", Item::new,
        new Item.Properties().sword(SlopMaterials.HELLSTEEL_TOOL,
            SlopMaterials.damage(8.0F, SlopMaterials.HELLSTEEL_FACTOR), -2.4F)
            .fireResistant().rarity(Rarity.EPIC));

    // Admin-only extreme-damage weapons. The damage values are stored as BigInteger,
    // not converted through Minecraft's float-based attack damage attribute.
    public static final Item BIT_64_ERASER = registerItem("bit_64_eraser", props ->
        new BigDamageWeaponItem(props, BigDamageWeaponItem.MAX_SIGNED_LONG, false),
        new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    public static final Item TREY_VIGINTILLION_HEARTBUSTER = registerItem("trey_vigintillion_heartbuster", props ->
        new BigDamageWeaponItem(props, BigDamageWeaponItem.TREY_VIGINTILLION, true),
        new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));

    public static final Item SWORD_OF_RUPTURE_EA = registerItem("sword_of_rupture_ea", LegendaryItem::new,
        new Item.Properties().sword(SlopMaterials.HELLSTEEL_TOOL, SlopMaterials.damage(100.0F, SlopMaterials.HELLSTEEL_FACTOR), -2.4F).fireResistant());
    public static final Item HELLSTEEL_SWORD = registerItem("hellsteel_sword", LegendaryItem::new, new Item.Properties().sword(SlopMaterials.HELLSTEEL_TOOL, SlopMaterials.damage(3.0F, SlopMaterials.HELLSTEEL_FACTOR), -2.4F).fireResistant());
    public static final Item HELLSTEEL_PICKAXE = registerItem("hellsteel_pickaxe", LegendaryItem::new, new Item.Properties().pickaxe(SlopMaterials.HELLSTEEL_TOOL, SlopMaterials.damage(1.0F, SlopMaterials.HELLSTEEL_FACTOR), -2.8F).fireResistant());
    public static final Item HELLSTEEL_AXE = registerItem("hellsteel_axe", LegendaryItem::new, new Item.Properties().axe(SlopMaterials.HELLSTEEL_TOOL, SlopMaterials.damage(5.0F, SlopMaterials.HELLSTEEL_FACTOR), -3.0F).fireResistant());
    public static final Item HELLSTEEL_SHOVEL = registerItem("hellsteel_shovel", LegendaryItem::new, new Item.Properties().shovel(SlopMaterials.HELLSTEEL_TOOL, SlopMaterials.damage(1.5F, SlopMaterials.HELLSTEEL_FACTOR), -3.0F).fireResistant());
    public static final Item HELLSTEEL_HOE = registerItem("hellsteel_hoe", LegendaryItem::new, new Item.Properties().hoe(SlopMaterials.HELLSTEEL_TOOL, SlopMaterials.damage(-4.0F, SlopMaterials.HELLSTEEL_FACTOR), 0.0F).fireResistant());
    public static final Item HELLSTEEL_HELMET = registerItem("hellsteel_helmet", LegendaryItem::new, new Item.Properties().humanoidArmor(SlopMaterials.HELLSTEEL_ARMOR, ArmorType.HELMET).fireResistant());
    public static final Item HELLSTEEL_CHESTPLATE = registerItem("hellsteel_chestplate", LegendaryItem::new, new Item.Properties().humanoidArmor(SlopMaterials.HELLSTEEL_ARMOR, ArmorType.CHESTPLATE).fireResistant());
    public static final Item HELLSTEEL_LEGGINGS = registerItem("hellsteel_leggings", LegendaryItem::new, new Item.Properties().humanoidArmor(SlopMaterials.HELLSTEEL_ARMOR, ArmorType.LEGGINGS).fireResistant());
    public static final Item HELLSTEEL_BOOTS = registerItem("hellsteel_boots", LegendaryItem::new, new Item.Properties().humanoidArmor(SlopMaterials.HELLSTEEL_ARMOR, ArmorType.BOOTS).fireResistant());

    // ------------------------------------------------------------ music disc
    public static final SoundEvent MUSIC_DISC_ADMIRING_YOU_SOUND = registerSoundEvent("music_disc.admiring_you");
    public static final SoundEvent BAZINGA_SOUND = registerSoundEvent("bazinga");

    public static final ResourceKey<JukeboxSong> ADMIRING_YOU_SONG =
        ResourceKey.create(Registries.JUKEBOX_SONG, id("admiring_you"));

    public static final Item MUSIC_DISC_ADMIRING_YOU = registerItem("music_disc_admiring_you",
        Item::new,
        new Item.Properties().stacksTo(1).jukeboxPlayable(ADMIRING_YOU_SONG));

    // ---------------------------------------------------------- creature eggs
    public static final Item PETAL_STALKER_SPAWN_EGG = registerItem("petal_stalker_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.PETAL_STALKER));
    public static final Item THORNBACK_SPAWN_EGG = registerItem("thornback_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.THORNBACK));
    public static final Item NECTAR_WISP_SPAWN_EGG = registerItem("nectar_wisp_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.NECTAR_WISP));
    public static final Item BRIARLING_SPAWN_EGG = registerItem("briarling_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.BRIARLING));
    public static final Item ROSEGUARD_SPAWN_EGG = registerItem("roseguard_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.ROSEGUARD));
    public static final Item STATIC_HOUND_SPAWN_EGG = registerItem("static_hound_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.STATIC_HOUND));
    public static final Item GLITCH_MITE_SPAWN_EGG = registerItem("glitch_mite_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.GLITCH_MITE));
    public static final Item NULL_WALKER_SPAWN_EGG = registerItem("null_walker_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.NULL_WALKER));
    public static final Item FRACTURE_BRUTE_SPAWN_EGG = registerItem("fracture_brute_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.FRACTURE_BRUTE));
    public static final Item ERROR_WRAITH_SPAWN_EGG = registerItem("error_wraith_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.ERROR_WRAITH));
    public static final Item SPINE_FLOATER_SPAWN_EGG = registerItem("spine_floater_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.SPINE_FLOATER));
    public static final Item SHELDON_SPAWN_EGG = registerItem("sheldon_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.SHELDON));
    public static final Item NETHERRACK_CREEPER_SPAWN_EGG = registerItem("netherrack_creeper_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SlopCreatures.NETHERRACK_CREEPER));

    // ------------------------------------------------------------------- tab
    public static final CreativeModeTab SLOP_TAB = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("slop_tab")),
        FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.slopdims"))
            .icon(() -> SLOPSTEEL_SWORD.getDefaultInstance())
            .displayItems((params, output) -> {
                for (final Item item : List.of(
                    BLOSSOM_KEY, JUMBLE_KEY, WONDERLAND_KEY, HELL_GATE_KEY, ALPHA_LAVA_BUCKET, GREEN_LANTERN_RING, GEIGER_COUNTER,
                    JUMBLEWOOD_LOG.asItem(), STRIPPED_JUMBLEWOOD_LOG.asItem(), JUMBLEWOOD_PLANKS.asItem(), TRIPLE_CHEST.asItem(),
                    ROSITE_ORE.asItem(), CHAOSIUM_ORE.asItem(),
                    ROSITE_GEM, CHAOSIUM_GEM, SLOPSTEEL_INGOT, HELL_SLOP_ORE.asItem(), HELL_SLOP, HELL_SLOP_INGOT, HELLSTEEL_UPGRADE_SMITHING_TEMPLATE, RANK_UP_TOKEN, PIRATE_SHOP_TOKEN_2026, PIRATE_SHOP_TOKEN_2027, FIRE,
                    MUSIC_DISC_ADMIRING_YOU, MODEL_TRAIN,
                    ALPHA_GRASS.asItem(), ALPHA_DIRT.asItem(), ALPHA_WOOD.asItem(),
                    ALPHA_LEAF.asItem(), ALPHA_COBBLESTONE.asItem(),
                    SLOPSTEEL_SWORD, SLOPSTEEL_PICKAXE, SLOPSTEEL_AXE, SLOPSTEEL_SHOVEL, SLOPSTEEL_HOE,
                    SLOPSTEEL_HELMET, SLOPSTEEL_CHESTPLATE, SLOPSTEEL_LEGGINGS, SLOPSTEEL_BOOTS,
                    SWORD_OF_RUPTURE_EA, PLAYFUL_CLOUD, INVERTED_SPEAR_OF_HEAVEN, HELLSTEEL_SWORD, HELLSTEEL_PICKAXE, HELLSTEEL_AXE, HELLSTEEL_SHOVEL, HELLSTEEL_HOE,
                    HELLSTEEL_HELMET, HELLSTEEL_CHESTPLATE, HELLSTEEL_LEGGINGS, HELLSTEEL_BOOTS, NETHERRACK_CREEPER_SPAWN_EGG,
                    PETAL_STALKER_SPAWN_EGG, THORNBACK_SPAWN_EGG, NECTAR_WISP_SPAWN_EGG,
                    BRIARLING_SPAWN_EGG, ROSEGUARD_SPAWN_EGG, STATIC_HOUND_SPAWN_EGG,
                    GLITCH_MITE_SPAWN_EGG, NULL_WALKER_SPAWN_EGG, FRACTURE_BRUTE_SPAWN_EGG,
                    ERROR_WRAITH_SPAWN_EGG, SPINE_FLOATER_SPAWN_EGG, SHELDON_SPAWN_EGG
                )) {
                    output.accept(item);
                }
            })
            .build());

    // ---------------------------------------------------------------- travel
    private static final ResourceKey<PlacedFeature> HELL_SLOP_PLACED_FEATURE = ResourceKey.create(Registries.PLACED_FEATURE, id("hell_slop_ore"));
    private static final ResourceKey<PlacedFeature> HEART_CRYSTAL_PLACED_FEATURE = ResourceKey.create(Registries.PLACED_FEATURE, id("heart_crystal_ore"));
    private static final ResourceKey<PlacedFeature> ROSITE_PLACED_FEATURE = ResourceKey.create(Registries.PLACED_FEATURE, id("rosite_ore"));
    private static final ResourceKey<PlacedFeature> CHAOSIUM_PLACED_FEATURE = ResourceKey.create(Registries.PLACED_FEATURE, id("chaosium_ore"));
    private static final ResourceKey<PlacedFeature> DEEPSLATE_ROSITE_PLACED_FEATURE = ResourceKey.create(Registries.PLACED_FEATURE, id("deepslate_rosite_ore"));
    private static final ResourceKey<PlacedFeature> DEEPSLATE_CHAOSIUM_PLACED_FEATURE = ResourceKey.create(Registries.PLACED_FEATURE, id("deepslate_chaosium_ore"));
    private static final ResourceKey<PlacedFeature> DEEPSLATE_HEART_CRYSTAL_PLACED_FEATURE = ResourceKey.create(Registries.PLACED_FEATURE, id("deepslate_heart_crystal_ore"));
    private static final ResourceKey<Level> BLOSSOMLANDS = ResourceKey.create(Registries.DIMENSION, id("blossomlands"));
    static final ResourceKey<Level> JUMBLE = ResourceKey.create(Registries.DIMENSION, id("jumble"));
    static final ResourceKey<Level> WONDERLAND = ResourceKey.create(Registries.DIMENSION, id("wonderland"));
    private static final ResourceKey<Level> LIMBO = ResourceKey.create(Registries.DIMENSION, id("limbo"));
    private static final ResourceKey<Level> LUST = ResourceKey.create(Registries.DIMENSION, id("lust"));
    private static final ResourceKey<Level> GLUTTONY = ResourceKey.create(Registries.DIMENSION, id("gluttony"));
    private static final ResourceKey<Level> GREED = ResourceKey.create(Registries.DIMENSION, id("greed"));
    private static final ResourceKey<Level> WRATH = ResourceKey.create(Registries.DIMENSION, id("wrath"));
    private static final ResourceKey<Level> HERESY = ResourceKey.create(Registries.DIMENSION, id("heresy"));
    private static final ResourceKey<Level> VIOLENCE = ResourceKey.create(Registries.DIMENSION, id("violence"));
    private static final ResourceKey<Level> FRAUD = ResourceKey.create(Registries.DIMENSION, id("fraud"));
    private static final ResourceKey<Level> TREACHERY = ResourceKey.create(Registries.DIMENSION, id("treachery"));
    private static final int TRAVEL_COOLDOWN_TICKS = 100;
    private static final Map<UUID, Integer> TRAVEL_COOLDOWN = new HashMap<>();

    // ------------------------------------------------------------------ fire
    /** Chance that a Jumble or Bloom dungeon chest contains Fire. */
    private static final float FIRE_CHANCE = 0.10F;
    private static final float PIRATE_TOKEN_CHANCE = 0.01F;
    private static final int FIRE_MIN = 2;
    private static final int FIRE_MAX = 5;

    @Override
    public void onInitialize() {
        BiomeModifications.addFeature(BiomeSelectors.foundInTheNether(), GenerationStep.Decoration.UNDERGROUND_ORES, HELL_SLOP_PLACED_FEATURE);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, HEART_CRYSTAL_PLACED_FEATURE);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, ROSITE_PLACED_FEATURE);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, CHAOSIUM_PLACED_FEATURE);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, DEEPSLATE_ROSITE_PLACED_FEATURE);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, DEEPSLATE_CHAOSIUM_PLACED_FEATURE);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, DEEPSLATE_HEART_CRYSTAL_PLACED_FEATURE);
        SlopCreatures.initialize();
        // Every vanilla and modded Mob receives the persistent 100x health modifier.
        MobHealthScaling.initialize();
        PompelmoosePass.initialize();
        SheldonVillage.initialize();
        registerVanillaCreativeTabs();
        // Registration happens in the static initializers above, which run when
        // Fabric loads this class. Here we hook up portals and the Fire drop.
        ServerTickEvents.END_SERVER_TICK.register(SlopDims::tickTravel);
        ServerTickEvents.END_SERVER_TICK.register(MaceBoost::tick);
        // Trigger the custom mace boost through Fabric's supported item-use event.
        // Keep the client and server results aligned so the interaction reaches the server.
        ItemEvents.USE.register((level, player, hand) -> {
            if (player.getItemInHand(hand).is(Items.MACE)) {
                if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                    MaceBoost.launch(serverPlayer);
                }
                return InteractionResult.SUCCESS;
            }
            return null;
        });
        // Use a persistent scoreboard value so the grant survives relogs and
        // applies to existing worlds without granting another token each join.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            net.minecraft.world.scores.Scoreboard scoreboard = server.getScoreboard();
            net.minecraft.world.scores.Objective objective =
                scoreboard.getObjective("slopdims_token_grant");
            if (objective == null) {
                objective = scoreboard.addObjective(
                    "slopdims_token_grant",
                    net.minecraft.world.scores.criteria.ObjectiveCriteria.DUMMY,
                    Component.literal("Slop Dimensions Token Grant"),
                    net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType.INTEGER,
                    false,
                    null
                );
            }
            net.minecraft.world.scores.ScoreAccess score =
                scoreboard.getOrCreatePlayerScore(player, objective);
            if (score.get() == 0) {
                ItemStack token = new ItemStack(RANK_UP_TOKEN);
                if (!player.getInventory().add(token)) {
                    player.level().addFreshEntity(new ItemEntity(
                        player.level(), player.getX(), player.getY(), player.getZ(), token));
                }
                score.set(1);
            }
        });

        UseBlockCallback.EVENT.register(FlexibleNetherPortalIgniter::onUseBlock);

        ServerTickEvents.END_SERVER_TICK.register(AlphaIsland::tick);
        ServerTickEvents.END_SERVER_TICK.register(EmeraldPrestige::tick);
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                int rank = EmeraldPrestige.getRank(serverPlayer);
                String entityId = EntityType.getKey(entity.getType()).getPath();
                if (rank >= 2 && (entityId.equals("villager")
                        || entityId.equals("wandering_trader"))) {
                    int amplifier = rank >= 5 ? 2 : rank >= 3 ? 1 : 0;
                    serverPlayer.addEffect(new MobEffectInstance(
                        MobEffects.HERO_OF_THE_VILLAGE, 200, amplifier));
                }
            }
            return net.minecraft.world.InteractionResult.PASS;
        });

        LootTableEvents.MODIFY_DROPS.register((holder, context, drops) -> {
            // Admiring You is an exceptionally rare find in End City treasure chests.
            if (holder.is(BuiltInLootTables.END_CITY_TREASURE)
                    && context.getRandom().nextFloat() < 0.05F) {
                drops.add(new ItemStack(MUSIC_DISC_ADMIRING_YOU));
            }
            final boolean simpleDungeon = holder.is(BuiltInLootTables.SIMPLE_DUNGEON);
            if (!simpleDungeon) return;
            final ServerLevel level = context.getLevel();
            if (level.dimension().equals(JUMBLE) || level.dimension().equals(LIMBO) || level.dimension().equals(LUST)
                    || level.dimension().equals(GLUTTONY) || level.dimension().equals(GREED) || level.dimension().equals(WRATH)
                    || level.dimension().equals(HERESY) || level.dimension().equals(VIOLENCE) || level.dimension().equals(FRAUD)) {
                if (context.getRandom().nextFloat() < 0.25F) drops.add(new ItemStack(HELL_GATE_KEY));
            }
            if (!simpleDungeon) return;
            if (!level.dimension().equals(JUMBLE) && !level.dimension().equals(BLOSSOMLANDS)) return;
            if (context.getRandom().nextFloat() < PIRATE_TOKEN_CHANCE) {
                drops.add(new ItemStack(PIRATE_SHOP_TOKEN_2026));
            }
            if (context.getRandom().nextFloat() < FIRE_CHANCE) {
                drops.add(new ItemStack(FIRE, FIRE_MIN + context.getRandom().nextInt(FIRE_MAX - FIRE_MIN + 1)));
            }
        });
    }


    /** Expose mod content in the vanilla creative inventory as well as the mod tab. */
    private static void registerVanillaCreativeTabs() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
            entries.accept(JUMBLEWOOD_LOG); entries.accept(STRIPPED_JUMBLEWOOD_LOG); entries.accept(JUMBLEWOOD_PLANKS); entries.accept(TRIPLE_CHEST);
            entries.accept(ALPHA_WOOD); entries.accept(ALPHA_COBBLESTONE);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(entries -> {
            entries.accept(ROSITE_ORE); entries.accept(CHAOSIUM_ORE); entries.accept(HELL_SLOP_ORE); entries.accept(HEART_CRYSTAL_ORE);
            entries.accept(ALPHA_GRASS); entries.accept(ALPHA_DIRT); entries.accept(ALPHA_LEAF);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
            entries.accept(HEART_CRYSTAL); entries.accept(ROSITE_GEM); entries.accept(CHAOSIUM_GEM); entries.accept(SLOPSTEEL_INGOT);
            entries.accept(HELL_SLOP); entries.accept(HELL_SLOP_INGOT); entries.accept(POPEYES_BISCUIT); entries.accept(HELLSTEEL_UPGRADE_SMITHING_TEMPLATE); entries.accept(RANK_UP_TOKEN); entries.accept(PIRATE_SHOP_TOKEN_2026); entries.accept(PIRATE_SHOP_TOKEN_2027); entries.accept(FIRE);
            entries.accept(BLOSSOM_KEY); entries.accept(JUMBLE_KEY); entries.accept(WONDERLAND_KEY); entries.accept(HELL_GATE_KEY);
            entries.accept(GREEN_LANTERN_RING); entries.accept(GEIGER_COUNTER); entries.accept(SCP_426); entries.accept(MODEL_TRAIN); entries.accept(ALPHA_LAVA_BUCKET); entries.accept(SHRINE_SCROLL);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(SLOPSTEEL_PICKAXE); entries.accept(SLOPSTEEL_AXE); entries.accept(SLOPSTEEL_SHOVEL); entries.accept(SLOPSTEEL_HOE);
            entries.accept(HELLSTEEL_PICKAXE); entries.accept(HELLSTEEL_AXE); entries.accept(HELLSTEEL_SHOVEL); entries.accept(HELLSTEEL_HOE);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(entries -> {
            entries.accept(SLOPSTEEL_SWORD); entries.accept(SWORD_OF_RUPTURE_EA); entries.accept(PLAYFUL_CLOUD); entries.accept(INVERTED_SPEAR_OF_HEAVEN); entries.accept(HELLSTEEL_SWORD);
            entries.accept(BIT_64_ERASER); entries.accept(TREY_VIGINTILLION_HEARTBUSTER);
            entries.accept(SLOPSTEEL_HELMET); entries.accept(SLOPSTEEL_CHESTPLATE); entries.accept(SLOPSTEEL_LEGGINGS); entries.accept(SLOPSTEEL_BOOTS);
            entries.accept(HELLSTEEL_HELMET); entries.accept(HELLSTEEL_CHESTPLATE); entries.accept(HELLSTEEL_LEGGINGS); entries.accept(HELLSTEEL_BOOTS);
        });
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
            entries.accept(PETAL_STALKER_SPAWN_EGG); entries.accept(THORNBACK_SPAWN_EGG); entries.accept(NECTAR_WISP_SPAWN_EGG);
            entries.accept(BRIARLING_SPAWN_EGG); entries.accept(ROSEGUARD_SPAWN_EGG); entries.accept(STATIC_HOUND_SPAWN_EGG);
            entries.accept(GLITCH_MITE_SPAWN_EGG); entries.accept(NULL_WALKER_SPAWN_EGG); entries.accept(FRACTURE_BRUTE_SPAWN_EGG);
            entries.accept(ERROR_WRAITH_SPAWN_EGG); entries.accept(SPINE_FLOATER_SPAWN_EGG); entries.accept(SHELDON_SPAWN_EGG);
            entries.accept(NETHERRACK_CREEPER_SPAWN_EGG);
        });
    }

    private static void tickTravel(final MinecraftServer server) {
        final int now = server.getTickCount();
        for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
            final Integer readyAt = TRAVEL_COOLDOWN.get(player.getUUID());
            if (readyAt != null && now < readyAt) {
                continue;
            }

            final Level level = player.level();
            final BlockPos feet = player.blockPosition();
            final BlockState atFeet = level.getBlockState(feet);
            final BlockState atHead = level.getBlockState(feet.above());

            final ResourceKey<Level> target;
            if (atFeet.is(BLOSSOM_PORTAL) || atHead.is(BLOSSOM_PORTAL)) {
                target = BLOSSOMLANDS;
            } else if (atFeet.is(HELL_GATE_PORTAL) || atHead.is(HELL_GATE_PORTAL)) {
                final ResourceKey<Level> current = level.dimension();
                if (current.equals(Level.OVERWORLD)) target = JUMBLE;
                else if (current.equals(JUMBLE)) target = LIMBO;
                else if (current.equals(LIMBO)) target = LUST;
                else if (current.equals(LUST)) target = GLUTTONY;
                else if (current.equals(GLUTTONY)) target = GREED;
                else if (current.equals(GREED)) target = WRATH;
                else if (current.equals(WRATH)) target = HERESY;
                else if (current.equals(HERESY)) target = VIOLENCE;
                else if (current.equals(VIOLENCE)) target = FRAUD;
                else if (current.equals(FRAUD)) target = TREACHERY;
                else continue;
            } else if (atFeet.is(JUMBLE_PORTAL) || atHead.is(JUMBLE_PORTAL)) {
                if (!level.dimension().equals(Level.OVERWORLD)) continue;
                target = JUMBLE;
            } else if (atFeet.is(WONDERLAND_PORTAL) || atHead.is(WONDERLAND_PORTAL)) {
                target = WONDERLAND;
            } else {
                continue;
            }

            // Teleport through the server's dimension API. Running spreadplayers
            // inside an execute/in context can move the player to the Nether roof
            // instead of changing the player's actual ServerLevel.
            final ServerLevel destination = server.getLevel(target);
            if (destination == null) {
                player.sendSystemMessage(Component.literal("That dimension is not available."));
                continue;
            }

            TRAVEL_COOLDOWN.put(player.getUUID(), now + TRAVEL_COOLDOWN_TICKS);
            // Use a known X/Z anchor and the destination world's surface height.
            // The 26.3 ServerLevel API no longer exposes getSharedSpawnPos().
            final int spawnX = 0;
            final int spawnZ = 0;
            // Generate/load the destination chunk before querying its surface.
            // Query WORLD_SURFACE so the arrival point is above the actual terrain,
            // not an ungenerated/empty heightmap entry near the bottom of the world.
            destination.getChunk(spawnX >> 4, spawnZ >> 4);
            final int safeY = destination.getHeight(
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,
                spawnX, spawnZ);
            player.teleportTo(destination, spawnX + 0.5, safeY + 1.0, spawnZ + 0.5,
                Set.of(), player.getYRot(), player.getXRot(), false);
        }
    }

    // --------------------------------------------------------------- helpers
    private static SoundEvent registerSoundEvent(final String name) {
        final Identifier id = id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    private static Item registerItem(final String name, final Function<Item.Properties, Item> factory,
                                     final Item.Properties properties) {
        final ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    private static Block registerBlockWithoutItem(final String name, final Function<BlockBehaviour.Properties, Block> factory,
                                                  final BlockBehaviour.Properties properties) {
        final ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
        return Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties.setId(blockKey)));
    }

    private static Block registerBlock(final String name, final Function<BlockBehaviour.Properties, Block> factory,
                                       final BlockBehaviour.Properties properties) {
        final Block block = registerBlockWithoutItem(name, factory, properties);

        final ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
        Registry.register(BuiltInRegistries.ITEM, itemKey,
            new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
        return block;
    }
}
