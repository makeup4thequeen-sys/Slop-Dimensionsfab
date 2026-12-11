# Runs every tick. Sneak while standing on a special block to travel.
# Crying Obsidian: Overworld <-> Blossomlands
execute as @a[predicate=slopdims:sneaking] at @s if dimension minecraft:overworld if block ~ ~-0.5 ~ minecraft:crying_obsidian run function slopdims:enter_blossomlands
execute as @a[predicate=slopdims:sneaking] at @s if dimension slopdims:blossomlands if block ~ ~-0.5 ~ minecraft:crying_obsidian run function slopdims:go_home
# Lodestone: Overworld <-> The Jumble
execute as @a[predicate=slopdims:sneaking] at @s if dimension minecraft:overworld if block ~ ~-0.5 ~ minecraft:lodestone run function slopdims:enter_jumble
execute as @a[predicate=slopdims:sneaking] at @s if dimension slopdims:jumble if block ~ ~-0.5 ~ minecraft:lodestone run function slopdims:go_home
