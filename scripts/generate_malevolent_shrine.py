#!/usr/bin/env python3
"""Generate the Malevolent Shrine jigsaw template as a compact vanilla NBT structure."""
import gzip
import os
import struct

def name(v):
    b=v.encode("utf-8")
    return struct.pack(">H",len(b))+b
def tag(t,n,p):
    return bytes([t])+name(n)+p
def string(n,v):
    return tag(8,n,name(v))
def integer(n,v):
    return tag(3,n,struct.pack(">i",v))
def int_array(n,values):
    return tag(11,n,struct.pack(">i",len(values))+b"".join(struct.pack(">i",v) for v in values))
def compound(tags):
    return b"".join(tags)+b"\0"
def list_tag(n,kind,values):
    return tag(9,n,bytes([kind])+struct.pack(">i",len(values))+b"".join(values))

palette=[]
indices={}
def block(identifier, **properties):
    key=(identifier,tuple(sorted(properties.items())))
    if key not in indices:
        indices[key]=len(palette)
        entry=[string("Name",identifier)]
        if properties:
            entry.append(tag(10,"Properties",compound([string(k,v) for k,v in sorted(properties.items())])))
        palette.append(compound(entry))
    return indices[key]

AIR=block("minecraft:air")
RED=block("minecraft:red_nether_bricks")
NETHER=block("minecraft:nether_bricks")
BLACK=block("minecraft:polished_blackstone_bricks")
CRACKED=block("minecraft:cracked_polished_blackstone_bricks")
BONE=block("minecraft:bone_block",axis="y")
CRYING=block("minecraft:crying_obsidian")
MAGMA=block("minecraft:magma_block")
LANTERN=block("minecraft:soul_lantern",hanging="true")
CHAIN=block("minecraft:chain",axis="y")
SKULL=block("minecraft:wither_skeleton_skull",rotation="0")
SKULL_BACK=block("minecraft:wither_skeleton_skull",rotation="8")

W,H,D=31,20,27
blocks={}
def put(x,y,z,state):
    if 0<=x<W and 0<=y<H and 0<=z<D and state!=AIR:
        blocks[(x,y,z)]=state
def fill(x1,y1,z1,x2,y2,z2,state):
    for x in range(x1,x2+1):
        for y in range(y1,y2+1):
            for z in range(z1,z2+1):
                put(x,y,z,state)
def row_x(x1,x2,y,z,state):
    for x in range(x1,x2+1): put(x,y,z,state)

# Broad ritual platform, black border, red floor and concentric markings.
fill(0,0,0,30,0,26,BLACK)
fill(1,1,1,29,1,25,RED)
for x in range(1,30):
    put(x,1,1,BLACK); put(x,1,25,BLACK)
for z in range(1,26):
    put(1,1,z,BLACK); put(29,1,z,BLACK)
for x in range(5,26):
    put(x,2,5,BLACK); put(x,2,21,BLACK)
for z in range(5,22):
    put(5,2,z,BLACK); put(25,2,z,BLACK)
for x,z in [(7,7),(23,7),(7,19),(23,19),(15,5),(15,21),(5,13),(25,13)]:
    put(x,2,z,MAGMA)

# Shrine foundation, raised altar and four monumental bone pillars.
fill(10,2,8,20,3,18,BLACK)
fill(11,4,9,19,4,17,RED)
fill(12,5,10,18,5,16,BLACK)
for x,z in [(11,9),(19,9),(11,17),(19,17)]:
    fill(x-1,2,z-1,x+1,3,z+1,CRACKED)
    fill(x,4,z,x,10,z,BONE)
    put(x,11,z,CRYING)
for x,z in [(15,8),(15,18)]:
    fill(x-1,2,z-1,x+1,3,z+1,BLACK)
    fill(x,4,z,x,8,z,BONE)

# Rear altar wall and central cursed core.
fill(12,6,17,18,10,17,NETHER)
fill(13,7,17,17,9,17,BLACK)
fill(14,7,17,16,8,17,CRYING)
fill(13,5,11,17,6,15,RED)
fill(14,7,12,16,8,14,BLACK)
put(15,9,13,CRYING); put(15,10,13,MAGMA)

# Entrance steps and a heavy crossbeam with bone uprights.
fill(12,2,6,18,2,8,NETHER)
fill(13,3,5,17,3,7,BLACK)
fill(14,4,4,16,4,6,RED)
row_x(9,21,10,8,BLACK)
row_x(9,21,11,8,RED)
for x in (9,10,20,21):
    fill(x,7,8,x,11,8,BONE)
    put(x,12,8,CRYING)

# Dramatic multi-tiered roof, wide eaves and raised crown.
fill(7,12,6,23,12,20,BLACK)
fill(8,13,7,22,13,19,RED)
fill(9,14,8,21,14,18,BLACK)
fill(10,15,9,20,15,17,RED)
fill(11,16,10,19,16,16,BLACK)
fill(12,17,11,18,17,15,CRYING)
for x in range(7,24):
    put(x,11,6,NETHER); put(x,11,20,NETHER)
for z in range(6,21):
    put(7,11,z,NETHER); put(23,11,z,NETHER)
for x,z in [(7,6),(23,6),(7,20),(23,20)]:
    fill(x,13,z,x,16,z,BONE)
    put(x,17,z,CRYING)
fill(12,18,12,18,18,14,RED)
fill(13,19,12,17,19,14,BLACK)
put(15,19,13,CRYING)

# Skull decorations, chains and hanging soul lanterns.
for x in (10,12,14,16,18,20):
    put(x,10,7,SKULL_BACK if x%4==0 else SKULL)
for x in (9,21):
    put(x,10,9,LANTERN); put(x,9,9,CHAIN)
for z in (10,12,14,16):
    put(10,9,z,SKULL_BACK); put(20,9,z,SKULL)

# Four detached ritual pylons frame the shrine.
for x,z in [(4,4),(26,4),(4,22),(26,22)]:
    fill(x-1,2,z-1,x+1,3,z+1,BLACK)
    fill(x,4,z,x,9,z,BONE)
    put(x,10,z,CRYING); put(x,11,z,LANTERN)

# Front gate and scattered cursed stones.
for x in (12,18):
    fill(x-1,2,3,x+1,4,4,RED)
    fill(x,5,3,x,8,3,BONE)
    put(x,9,3,CRYING)
row_x(12,18,8,3,BLACK)
for x,z in [(3,10),(3,16),(27,10),(27,16),(8,3),(22,3),(8,23),(22,23)]:
    fill(x,2,z,x,3,z,CRACKED)
    put(x,4,z,MAGMA)

entries=[integer("DataVersion",0),int_array("size",[W,H,D]),list_tag("palette",10,palette)]
block_entries=[]
for (x,y,z),state in sorted(blocks.items(),key=lambda item:(item[0][1],item[0][2],item[0][0])):
    block_entries.append(compound([integer("state",state),int_array("pos",[x,y,z])]))
entries.append(list_tag("blocks",10,block_entries))
entries.append(list_tag("entities",10,[]))
raw=bytes([10])+name("")+compound(entries)
output=os.environ.get("OUTPUT_FILE","build/generated/malevolent_shrine/data/slopdims/structures/malevolent_shrine.nbt")
os.makedirs(os.path.dirname(output),exist_ok=True)
with open(output,"wb") as stream:
    stream.write(gzip.compress(raw,compresslevel=9,mtime=0))
print(f"Generated Malevolent Shrine: {len(blocks)} blocks, {W}x{H}x{D}")
