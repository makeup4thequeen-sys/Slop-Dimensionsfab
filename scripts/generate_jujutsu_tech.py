#!/usr/bin/env python3
"""Generate Jujutsu Tech as a vanilla structure-template NBT file."""
import gzip
import os
import struct

def nbt_name(value):
    data=value.encode("utf-8")
    return struct.pack(">H",len(data))+data

def tag(tag_type,name,payload):
    return bytes([tag_type])+nbt_name(name)+payload

def string_tag(name,value):
    return tag(8,name,nbt_name(value))

def int_tag(name,value):
    return tag(3,name,struct.pack(">i",value))

def long_tag(name,value):
    return tag(4,name,struct.pack(">q",value))

def int_array_tag(name,values):
    return tag(11,name,struct.pack(">i",len(values))+b"".join(struct.pack(">i",v) for v in values))

def compound_payload(tags):
    return b"".join(tags)+b"\0"

def list_tag(name,element_type,values):
    return tag(9,name,bytes([element_type])+struct.pack(">i",len(values))+b"".join(values))

palette=[]
palette_index={}
def state(block_id,**properties):
    key=(block_id,tuple(sorted(properties.items())))
    if key not in palette_index:
        idx=len(palette)
        palette_index[key]=idx
        fields=[string_tag("Name",block_id)]
        if properties:
            fields.append(tag(10,"Properties",compound_payload([
                string_tag(k,v) for k,v in sorted(properties.items())
            ])))
        palette.append(compound_payload(fields))
    return palette_index[key]

AIR=state("minecraft:air")
GRASS=state("minecraft:grass_block",snowy="false")
STONE=state("minecraft:stone_bricks")
CRACKED_STONE=state("minecraft:cracked_stone_bricks")
MOSS_STONE=state("minecraft:mossy_stone_bricks")
COBBLE=state("minecraft:cobblestone")
POLISHED=state("minecraft:polished_andesite")
PATH=state("minecraft:gravel")
SPRUCE=state("minecraft:spruce_planks")
DARK=state("minecraft:dark_oak_planks")
STRIPPED=state("minecraft:stripped_spruce_log",axis="y")
DEEPSLATE=state("minecraft:deepslate_tiles")
DEEPSLATE_BRICK=state("minecraft:deepslate_bricks")
RED=state("minecraft:red_terracotta")
GLASS=state("minecraft:glass")
BOOKSHELF=state("minecraft:bookshelf")
CHISELED_BOOKSHELF=state("minecraft:chiseled_bookshelf",facing="north",slot_0_occupied="false",slot_1_occupied="false",slot_2_occupied="false",slot_3_occupied="false",slot_4_occupied="false",slot_5_occupied="false")
LANTERN=state("minecraft:lantern",hanging="false",waterlogged="false")
SOUL_LANTERN=state("minecraft:soul_lantern",hanging="true",waterlogged="false")
CHAIN=state("minecraft:chain",axis="y",waterlogged="false")
FENCE=state("minecraft:spruce_fence",east="false",north="false",south="false",waterlogged="false",west="false")
CARPET=state("minecraft:red_carpet")
TARGET=state("minecraft:target")
HAY=state("minecraft:hay_block",axis="y")
BARREL=state("minecraft:barrel",facing="north",open="false")
LECTERN=state("minecraft:lectern",facing="north",has_book="false")
CHERRY_LOG=state("minecraft:cherry_log",axis="y")
CHERRY_LEAVES=state("minecraft:cherry_leaves",distance="7",persistent="true",waterlogged="false")
PINK_PETALS=state("minecraft:pink_petals",flower_amount="4")

def stairs(block_id,facing,half="bottom"):
    return state(block_id,facing=facing,half=half,shape="straight",waterlogged="false")

def slab(block_id,typ="bottom"):
    return state(block_id,type=typ,waterlogged="false")

def door(half,hinge):
    return state("minecraft:dark_oak_door",facing="north",half=half,hinge=hinge,open="false",powered="false")

def trapdoor(facing="north",half="top",opened="false"):
    return state("minecraft:spruce_trapdoor",facing=facing,half=half,open=opened,powered="false",waterlogged="false")

W,H,D=65,29,61
Y_OFFSET=5
blocks={}
def put_raw(x,y,z,s):
    if 0<=x<W and 0<=y<H and 0<=z<D:
        blocks[(x,y,z)]=s
def put(x,y,z,s):
    put_raw(x,y+Y_OFFSET,z,s)
def fill_raw(x1,y1,z1,x2,y2,z2,s):
    for x in range(x1,x2+1):
        for y in range(y1,y2+1):
            for z in range(z1,z2+1):
                put_raw(x,y,z,s)
def raw_air_box(x1,y1,z1,x2,y2,z2):
    fill_raw(x1,y1,z1,x2,y2,z2,AIR)
def fill(x1,y1,z1,x2,y2,z2,s):
    for x in range(x1,x2+1):
        for y in range(y1,y2+1):
            for z in range(z1,z2+1):
                put(x,y,z,s)
def line_x(x1,x2,y,z,s):
    for x in range(x1,x2+1): put(x,y,z,s)
def line_z(x,y,z1,z2,s):
    for z in range(z1,z2+1): put(x,y,z,s)
def air_box(x1,y1,z1,x2,y2,z2):
    fill(x1,y1,z1,x2,y2,z2,AIR)

def tree(cx,cz):
    fill(cx,1,cz,cx,5,cz,CHERRY_LOG)
    for y,rad in ((4,2),(5,2),(6,1)):
        for x in range(cx-rad,cx+rad+1):
            for z in range(cz-rad,cz+rad+1):
                if abs(x-cx)+abs(z-cz)<=rad+1:
                    put(x,y,z,CHERRY_LEAVES)
    put(cx,6,cz,CHERRY_LEAVES)
    put(cx-1,1,cz,PINK_PETALS)
    put(cx+1,1,cz,PINK_PETALS)

def building(x1,z1,x2,z2,height,front="min",accent=SPRUCE):
    fill(x1,0,z1,x2,0,z2,STONE)
    fill(x1+1,1,z1+1,x2-1,1,z2-1,accent)
    air_box(x1+1,2,z1+1,x2-1,height,z2-1)
    for y in range(2,height+1):
        line_x(x1,x2,y,z1,accent); line_x(x1,x2,y,z2,accent)
        line_z(x1,y,z1,z2,accent); line_z(x2,y,z1,z2,accent)
    for x,z in ((x1,z1),(x1,z2),(x2,z1),(x2,z2)):
        fill(x,2,z,x,height+1,z,STRIPPED)
    mid=(x1+x2)//2
    front_z=z1 if front=="min" else z2
    for y in (2,3):
        put(mid,y,front_z,AIR); put(mid+1,y,front_z,AIR)
    put(mid,2,front_z,door("lower","left"))
    put(mid,3,front_z,door("upper","left"))
    put(mid+1,2,front_z,door("lower","right"))
    put(mid+1,3,front_z,door("upper","right"))
    for x in (x1+3,x2-3):
        put(x,3,z1,GLASS); put(x,4,z1,GLASS)
        put(x,3,z2,GLASS); put(x,4,z2,GLASS)
    for z in (z1+3,z2-3):
        put(x1,3,z,GLASS); put(x1,4,z,GLASS)
        put(x2,3,z,GLASS); put(x2,4,z,GLASS)
    fill(x1-1,height+1,z1-1,x2+1,height+1,z2+1,DEEPSLATE)
    for layer in range(1,5):
        xa=x1-1+layer; xb=x2+1-layer
        za=z1-1+layer; zb=z2+1-layer
        if xa<=xb and za<=zb:
            fill(xa,height+1+layer,za,xb,height+1+layer,zb,DEEPSLATE)
    line_x(x1+2,x2-2,height+5,(z1+z2)//2,slab("minecraft:deepslate_tile_slab","top"))
    for x in (x1+2,x2-2):
        put(x,height,(z1+z2)//2,SOUL_LANTERN)
    step_z=front_z-1 if front=="min" else front_z+1
    facing="north" if front=="min" else "south"
    put(mid,1,step_z,stairs("minecraft:stone_brick_stairs",facing))
    put(mid+1,1,step_z,stairs("minecraft:stone_brick_stairs",facing))
    put(mid,0,step_z,COBBLE); put(mid+1,0,step_z,COBBLE)
    put(mid,height-1,(z1+z2)//2,LANTERN)
    put(mid,height-1,(z1+z2)//2+2,LANTERN)

# Campus grounds and enclosing wall.
fill(2,0,2,62,0,58,GRASS)
line_x(2,62,1,2,STONE); line_x(2,62,1,58,STONE)
line_z(2,1,2,58,STONE); line_z(62,1,2,58,STONE)
# Open the main entrance in the northern perimeter wall.
air_box(27,1,2,38,4,2)
for x in range(2,63,4):
    if not 27<=x<=38:
        fill(x,2,2,x,4,2,CRACKED_STONE)
        put(x,5,2,LANTERN)
    fill(x,2,58,x,3,58,STONE)
for z in range(2,59,4):
    fill(2,2,z,2,3,z,CRACKED_STONE)
    fill(62,2,z,62,3,z,CRACKED_STONE)
for x,z in ((2,2),(62,2),(2,58),(62,58)):
    fill(x-1,1,z-1,x+1,5,z+1,STONE)
    put(x,6,z,LANTERN)

# Japanese-style red torii entrance.
for x in (26,38):
    fill(x,1,5,x+1,8,6,RED)
    put(x,9,5,DEEPSLATE); put(x+1,9,5,DEEPSLATE)
line_x(23,42,9,5,RED)
line_x(24,41,10,5,DEEPSLATE)
line_x(25,40,11,5,DEEPSLATE)
line_x(27,37,8,5,RED)

# Gravel approach and central courtyard paving.
for z in range(6,46):
    for x in range(29,36):
        put(x,0,z,PATH if (x+z)%4 else POLISHED)
for z in range(19,45):
    for x in range(21,44):
        if (x+z)%7==0: put(x,0,z,POLISHED)
for x in (8,18,46,56):
    for z in (8,50):
        fill(x,1,z,x,3,z,STRIPPED)
        put(x,4,z,LANTERN)
        put(x+1,1,z,PINK_PETALS)

# Four connected school buildings: dojo, dormitory, classrooms/library, and main hall.
building(23,7,41,21,7,front="max",accent=SPRUCE)
building(5,25,20,40,6,front="min",accent=DARK)
building(45,25,60,40,6,front="min",accent=SPRUCE)
building(23,43,41,56,8,front="min",accent=DARK)

# Dojo training floor, targets, and weapon racks.
fill(25,1,9,39,1,19,SPRUCE)
for x in (29,32,35):
    put(x,2,12,HAY); put(x,3,12,TARGET)
    put(x,2,17,HAY); put(x,3,17,TARGET)
for x in (26,38):
    fill(x,2,10,x,5,10,BOOKSHELF)
    put(x,6,10,LANTERN)
line_x(26,38,2,15,slab("minecraft:spruce_slab"))

# Dormitory sleeping bays and storage.
for x in (8,11,14,17):
    fill(x,2,29,x+1,2,31,CARPET)
    put(x,2,33,BARREL)
for z in (28,33,37):
    line_x(7,18,2,z,slab("minecraft:dark_oak_slab"))
put(10,3,27,LANTERN); put(15,3,27,LANTERN)

# Classrooms and library study area.
for x in (48,50,52,54,56,58):
    fill(x,2,27,x,4,27,BOOKSHELF)
    fill(x,2,37,x,4,37,CHISELED_BOOKSHELF)
for x in (48,51,54,57):
    put(x,2,31,LECTERN)
    line_x(x-1,x+1,2,33,slab("minecraft:spruce_slab"))
put(52,5,32,LANTERN)

# Main hall with a secluded archive alcove prepared for the Shrine Scroll.
fill(25,1,45,39,1,54,DARK)
for x in (26,28,30,34,36,38):
    fill(x,2,51,x,5,51,BOOKSHELF)
fill(30,2,47,34,2,49,DEEPSLATE_BRICK)
fill(31,3,48,33,4,48,POLISHED)
put(32,5,48,SOUL_LANTERN)
fill(28,2,53,31,6,53,DARK)
fill(34,2,53,36,6,53,DARK)
fill(28,5,53,36,6,53,DARK)
# Double door through the archive screen leads to the concealed floor hatch.
put(32,2,53,door("lower","left"))
put(32,3,53,door("upper","left"))
put(33,2,53,door("lower","right"))
put(33,3,53,door("upper","right"))
for x in (29,35):
    fill(x,2,52,x,5,52,BOOKSHELF)
put(34,2,54,BARREL)
put(32,3,54,CHAIN); put(32,4,54,SOUL_LANTERN)

# Covered connecting walkways between the wings and the central yard.
for z in range(29,36):
    fill(20,1,z,22,1,z,STONE)
    fill(42,1,z,44,1,z,STONE)
    for x in (21,43):
        put(x,2,z,STRIPPED)
        put(x,3,z,LANTERN if z in (30,34) else FENCE)
for x in (28,36):
    fill(x,1,21,x,4,42,STRIPPED)
    for z in (23,27,31,35,39):
        put(x,5,z,SOUL_LANTERN)
line_x(28,36,5,21,DEEPSLATE)
line_x(28,36,5,42,DEEPSLATE)

# Cherry trees and quiet garden corners.
for cx,cz in ((8,10),(56,10),(8,49),(56,49),(15,18),(49,18),(15,46),(49,46)):
    tree(cx,cz)
for x,z in ((22,23),(42,23),(22,42),(42,42)):
    fill(x,1,z,x+1,2,z+1,MOSS_STONE)
    put(x,3,z,LANTERN)

# Meditation platform in the central courtyard.
fill(29,0,23,35,0,41,PATH)
fill(27,0,30,37,0,34,POLISHED)
fill(29,1,29,35,1,35,STONE)
fill(30,2,30,34,2,34,SPRUCE)
put(32,3,32,SOUL_LANTERN)
for x,z in ((29,29),(35,29),(29,35),(35,35)):
    put(x,2,z,RED)

# Subterranean archive room, positioned below the surface-level main hall.
# The structure anchor is offset five blocks below the heightmap; the academy
# grounds are shifted up five blocks so this chamber is genuinely underground.
fill_raw(25,0,45,41,0,56,DEEPSLATE_BRICK)
raw_air_box(26,1,46,40,4,55)
fill_raw(25,1,45,41,4,45,DEEPSLATE_BRICK)
fill_raw(25,1,56,41,4,56,DEEPSLATE_BRICK)
fill_raw(25,1,45,25,4,56,DEEPSLATE_BRICK)
fill_raw(41,1,45,41,4,56,DEEPSLATE_BRICK)
fill_raw(25,5,45,41,5,56,DEEPSLATE)
# The hidden floor hatch opens into a five-step stone stair.
put_raw(32,6,54,trapdoor("north","top","false"))
put_raw(32,5,54,stairs("minecraft:stone_brick_stairs","north"))
put_raw(32,4,53,stairs("minecraft:stone_brick_stairs","north"))
put_raw(32,3,52,stairs("minecraft:stone_brick_stairs","north"))
put_raw(32,2,51,stairs("minecraft:stone_brick_stairs","north"))
put_raw(32,1,50,stairs("minecraft:stone_brick_stairs","north"))
# Clear the hatch opening through the main-hall floor and keep its approach free.
put_raw(32,6,54,trapdoor("north","top","false"))
put_raw(32,7,54,AIR)
put_raw(32,8,54,AIR)
# Ancient archive pedestal, lanterns, and storage waiting for the Shrine Scroll.
fill_raw(31,1,48,33,1,50,DEEPSLATE_BRICK)
fill_raw(31,2,49,33,2,49,STONE)
put_raw(32,3,49,SOUL_LANTERN)
put_raw(28,2,48,LANTERN)
put_raw(38,2,48,LANTERN)
put_raw(29,2,53,BOOKSHELF)
put_raw(35,2,53,BOOKSHELF)
put_raw(32,1,47,BARREL)
put_raw(32,2,47,CHAIN)
put_raw(32,3,47,SOUL_LANTERN)

# Encode vanilla structure NBT.
root=[
    int_tag("DataVersion",0),
    int_array_tag("size",[W,H,D]),
    list_tag("palette",10,palette)
]
palette_blocks=[]
for (x,y,z),block_state in sorted(blocks.items(),key=lambda item:(item[0][1],item[0][2],item[0][0])):
    block_tags = [
        int_tag("state",block_state),
        int_array_tag("pos",[x,y,z])
    ]
    # The sealed archive barrel rolls the Shrine Scroll loot table when opened.
    if (x,y,z) == (32,1,47):
        block_tags.append(tag(10,"nbt",compound_payload([
            string_tag("id","minecraft:barrel"),
            string_tag("LootTable","slopdims:chests/jujutsu_tech_archive"),
            long_tag("LootTableSeed",0)
        ])))
    palette_blocks.append(compound_payload(block_tags))
root.append(list_tag("blocks",10,palette_blocks))
root.append(list_tag("entities",10,[]))
raw=bytes([10])+nbt_name("")+compound_payload(root)
output=os.environ.get("OUTPUT_FILE","build/generated/jujutsu_tech/data/slopdims/structures/jujutsu_tech.nbt")
os.makedirs(os.path.dirname(output),exist_ok=True)
with open(output,"wb") as stream:
    stream.write(gzip.compress(raw,compresslevel=9,mtime=0))
print("Generated Jujutsu Tech: {} blocks, {}x{}x{}.".format(len(blocks),W,H,D))
