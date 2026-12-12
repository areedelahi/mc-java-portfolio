package com.echoesofthevoid.echoes.worldgen.alpha;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.WorldGenLevel;
import java.util.Random;

public class MapGenBase {
    protected int range = 8;
    protected Random random = new Random();

    public void generate(WorldGenLevel level, int chunkX, int chunkZ, ChunkAccess chunkAccess) {
        int i = this.range;
        for (int x = chunkX - i; x <= chunkX + i; ++x) {
            for (int z = chunkZ - i; z <= chunkZ + i; ++z) {
                long seed = (long)x * 341873128712L + (long)z * 132897987541L;
                this.random.setSeed(seed);
                this.recursiveGenerate(level, x, z, chunkX, chunkZ, chunkAccess);
            }
        }
    }

    protected void recursiveGenerate(WorldGenLevel level, int x, int z, int chunkX, int chunkZ, ChunkAccess chunkAccess) {
    }
}
