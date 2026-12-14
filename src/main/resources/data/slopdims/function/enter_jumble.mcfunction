execute in slopdims:jumble run spreadplayers 0 0 0 128 false @s
playsound minecraft:block.portal.travel ambient @s
title @s actionbar {"text":"Welcome to The Jumble. Nothing makes sense here.","color":"gold"}
tellraw @s {"text":"An old floating island hovers above you at x=128, y=270, z=128. Use /tp to visit it.","color":"gray"}
