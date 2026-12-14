# Slop Dimensions 2.0.0 (Fabric, Minecraft 26.3)

Two custom dimensions, two custom ores, and Slopsteel armor and tools at 5.2x netherite.
Needs Fabric Loader 0.20.1+, Fabric API 0.169.0+26.3 and Java 25.

## Build
1. Install a JDK 25 (Temurin 25 works).
2. In this folder run `./gradlew build` (Windows: `gradlew.bat build`).
3. Your mod is `build/libs/slopdims-2.0.0.jar` (ignore the `-sources` jar). Put it in your `mods` folder next to Fabric API.
4. Remove any older slopdims jar first. Same mod id, they conflict.

To test without installing: `./gradlew runClient`.

## What's in it
- **Blossomlands**: pink sky, grass and water. Two biomes (Blossom Meadow, Rosewood Grove) with **Rosite Ore**.
  Enter: craft a **Blossom Key** and right-click the ground.
- **The Jumble**: amplified terrain, three wild biomes (Chaos Fields purple, Static Wastes orange, Glitch Marsh green) with **Chaosium Ore**.
  Enter: craft a **Jumble Key** and right-click the ground.
- **Portal keys** (no frame, no blocks needed): right-click the ground or a wall and a 3x3 portal appears.
  Walk into it to travel. Walking into a portal inside the dimension sends you back home. Keys are not used up.
  - Blossom Key: ender pearl + pink petals + cherry sapling (shapeless).
  - Jumble Key: ender pearl + amethyst shard + redstone (shapeless).
  - Commands also work: `/function slopdims:enter_blossomlands`, `enter_jumble`, `go_home`.
- **Fire**: an animated, very rare item found in dungeon chests in The Jumble (about 10% of them, 2 to 5 pieces).
  It brings back the old chainmail recipe: use Fire in the same shapes as iron armor to craft
  chainmail helmet, chestplate, leggings and boots. Tune `FIRE_CHANCE` in `SlopDims.java`.
- Rosite Gem + Chaosium Gem (shapeless) = Slopsteel Ingot, then craft sword, pickaxe, axe, shovel, hoe,
  helmet, chestplate, leggings, boots from ingots and sticks like netherite-tier gear.
- Advancements under the "Slop Dimensions" tab.
- **Alpha island**: a small floating island in The Jumble at x=128, y=270, z=128, built from five Alpha-textured blocks
  (Alpha Grass, Alpha Dirt, Alpha Wood, Alpha Leaf, Alpha Cobblestone). It builds itself the first time anyone
  is in The Jumble. Visit it with `/execute in slopdims:jumble run tp @s 128 272 128`. The textures are supplied
  by the mod's author from their own copy of the game. All five blocks are in the creative tab.
- **Wally West cutscene**: a 5 second fullscreen speedster cutscene made from a GIF. It plays when you arrive in
  The Jumble, and any time with the client command `/wally`.

## 5.2x netherite
Durability, mining speed, attack damage (total), enchantability, armor points, toughness and
knockback resistance are all netherite x 5.2. Vanilla hard caps still apply: armor stops at 30,
toughness at 20, knockback resistance at 1.0. Attack speed is unchanged.
Change `FACTOR` in `SlopMaterials.java` to rebalance.

## If something fails (written without being able to compile or run it)
- **Compile errors**: most likely in `SlopMaterials.java` (the `ToolMaterial` constructor is the one call
  I couldn't check against 26.3 sources). Send me the error text.
- **World won't load / dimension missing**: the error in `logs/latest.log` names the exact JSON field.
  Worldgen files are in `src/main/resources/data/slopdims/worldgen` and `dimension`.

## Build without installing anything (GitHub)
1. Make a free GitHub account and create a new empty repository.
2. Upload every file in this folder to it (drag and drop in the web page works, keep the `.github` folder).
3. Open the **Actions** tab, pick the **build** workflow, and wait for the green check (a few minutes).
   If it didn't start on its own, click **Run workflow**.
4. Open the finished run, scroll to **Artifacts**, and download **slopdims-mod-jar**.
   Unzip it once to get `slopdims-2.0.0.jar`, then drop that in your `mods` folder.
5. If the run is red, open it, copy the error text from the failed **build** step, and send it to me.
- **Hellsteel upgrade**: craft a Hellsteel Upgrade Smithing Template (7 Hell Slop Ingots, 1 Slopsteel Ingot, 1 Netherrack,
  shaped `HSH / HNH / HHH`). At a smithing table, template + Slopsteel tool or armor + Hell Slop Ingot gives the Hellsteel version.
