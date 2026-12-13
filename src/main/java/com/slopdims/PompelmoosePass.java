package com.slopdims;
import java.util.Random;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/** Rare, deterministic Overworld landmark inspired by Pompelmoose Pass. */
public final class PompelmoosePass {
    private static final int CELL = 1536;
    private PompelmoosePass() {}
    public static void initialize() { ServerTickEvents.END_SERVER_TICK.register(PompelmoosePass::tick); }
    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 40 != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level().dimension() != Level.OVERWORLD) continue;
            ServerLevel level = (ServerLevel) player.level();
            int cx = Math.floorDiv(player.blockPosition().getX(), CELL);
            int cz = Math.floorDiv(player.blockPosition().getZ(), CELL);
            for (int dx=-1; dx<=1; dx++) for (int dz=-1; dz<=1; dz++) {
                Candidate c = candidate(level,cx+dx,cz+dz);
                double px=player.getX()-(c.x+0.5), pz=player.getZ()-(c.z+0.5);
                if (px*px+pz*pz>128*128 || !level.hasChunkAt(new BlockPos(c.x,player.blockPosition().getY(),c.z))) continue;
                int y=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,c.x,c.z)-1;
                if (y<level.getMinY()+8 || y>level.getMaxY()-32) continue;
                if (level.getBlockState(new BlockPos(c.x,y-1,c.z)).is(Blocks.STRUCTURE_VOID)) continue;
                build(level,c.x,c.z,y,c.random);
            }
        }
    }
    private static Candidate candidate(ServerLevel level,int cx,int cz) {
        Random r=new Random(level.getSeed() ^ ((long)cx*341873128712L) ^ ((long)cz*132897987541L) ^ 0x504F4D50454C4D4FL);
        return new Candidate(cx*CELL+192+r.nextInt(CELL-384),cz*CELL+192+r.nextInt(CELL-384),r);
    }
    private static void build(ServerLevel level,int x,int z,int y,Random r) {
        // Pale winding trail through tall red-and-white ridges.
        for(int step=-18;step<=18;step++) {
            int rx=x+step, rz=z+(int)(Math.sin(step/5.0)*3.0);
            int gy=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,rx,rz)-1;
            for(int w=-2;w<=2;w++) level.setBlock(new BlockPos(rx,gy,rz+w),
                (Math.abs(w)==2?Blocks.RED_SANDSTONE:Blocks.SMOOTH_SANDSTONE).defaultBlockState(),3);
        }
        for(int side:new int[]{-1,1}) for(int dz=-12;dz<=12;dz++) {
            int rx=x+side*10, rz=z+dz, gy=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,rx,rz)-1;
            int height=8+r.nextInt(7)+(12-Math.abs(dz))/2;
            for(int h=0;h<height;h++) for(int depth=0;depth<3;depth++)
                level.setBlock(new BlockPos(rx+side*depth,gy+h,rz),
                    h%4==0?block("white_terracotta"):block("red_terracotta"),3);
            for(int cap=0;cap<3;cap++) level.setBlock(new BlockPos(rx+side*cap,gy+height,rz),Blocks.CALCITE.defaultBlockState(),3);
        }
        // Stone gateway marking the narrow pass.
        for(int side:new int[]{-3,3}) for(int h=0;h<6;h++)
            level.setBlock(new BlockPos(x+side,y+h,z),block("cut_red_sandstone"),3);
        for(int dx=-3;dx<=3;dx++) level.setBlock(new BlockPos(x+dx,y+6,z),Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState(),3);
        // A tiny abandoned camp beside the trail.
        level.setBlock(new BlockPos(x+7,y,z+7),Blocks.CAMPFIRE.defaultBlockState(),3);
        for(int dx=-2;dx<=2;dx++) level.setBlock(new BlockPos(x+7+dx,y,z+8),Blocks.SPRUCE_PLANKS.defaultBlockState(),3);
        level.setBlock(new BlockPos(x,y-1,z),Blocks.STRUCTURE_VOID.defaultBlockState(),3);
        // Existing creature model used for named Perilous Poozer patrols.
        if(level.getEntitiesOfClass(SlopCreature.class,new AABB(x-24,y-4,z-24,x+24,y+24,z+24),
            mob->mob.getCustomName()!=null && "Perilous Poozer".equals(mob.getCustomName().getString())).isEmpty()) {
            for(int i=0;i<3;i++) {
                int sx=x+r.nextInt(17)-8, sz=z+r.nextInt(17)-8;
                int sy=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,sx,sz);
                SlopCreature mob=new SlopCreature(SlopCreatures.THORNBACK,level,1);
                mob.snapTo(sx+0.5,sy,sz+0.5,r.nextFloat()*360.0F,0.0F);
                mob.setCustomName(Component.literal("Perilous Poozer"));
                mob.setCustomNameVisible(true); mob.setPersistenceRequired(); level.addFreshEntity(mob);
            }
        }
    }
    private static BlockState block(String path) {
        return BuiltInRegistries.BLOCK.getValue(
            Identifier.fromNamespaceAndPath("minecraft", path)).defaultBlockState();
    }
    private record Candidate(int x,int z,Random random) {}
}