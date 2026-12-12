package com.echoesofthevoid.echoes.worldgen.alpha;

import com.echoesofthevoid.echoes.block.EchoesBlocks;
import com.echoesofthevoid.echoes.fluid.EchoesFluids;
import com.echoesofthevoid.echoes.worldgen.alpha.noise.NoiseGeneratorOctaves;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class AlphaChunkGenerator extends ChunkGenerator {

    public static final MapCodec<AlphaChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> 
        instance.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(AlphaChunkGenerator::getBiomeSource)
        ).apply(instance, instance.stable(AlphaChunkGenerator::new))
    );

    private NoiseGeneratorOctaves minLimitPerlinNoise;
    private NoiseGeneratorOctaves maxLimitPerlinNoise;
    private NoiseGeneratorOctaves mainPerlinNoise;
    private NoiseGeneratorOctaves scaleNoise;
    private NoiseGeneratorOctaves depthNoise;
    private NoiseGeneratorOctaves beachNoise;
    private NoiseGeneratorOctaves surfaceNoise;

    private double[] noiseArray;
    private double[] mainNoiseBuffer;
    private double[] minLimitNoiseBuffer;
    private double[] maxLimitNoiseBuffer;
    private double[] scaleNoiseBuffer;
    private double[] depthNoiseBuffer;
    private double[] sandNoise = new double[256];
    private double[] gravelNoise = new double[256];
    private double[] soilNoise = new double[256];

    private boolean initialized = false;

    public AlphaChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
        this.minLimitPerlinNoise = new NoiseGeneratorOctaves(new Random(16), 16);
        this.maxLimitPerlinNoise = new NoiseGeneratorOctaves(new Random(16), 16);
        this.mainPerlinNoise = new NoiseGeneratorOctaves(new Random(8), 8);
        this.scaleNoise = new NoiseGeneratorOctaves(new Random(4), 4);
        this.depthNoise = new NoiseGeneratorOctaves(new Random(4), 4);
        this.beachNoise = new NoiseGeneratorOctaves(new Random(4), 4);
        this.surfaceNoise = new NoiseGeneratorOctaves(new Random(4), 4);
    }

    private void initNoise(long seed) {
        if (initialized) return;
        Random random = new Random(seed);
        this.minLimitPerlinNoise = new NoiseGeneratorOctaves(random, 16);
        this.maxLimitPerlinNoise = new NoiseGeneratorOctaves(random, 16);
        this.mainPerlinNoise = new NoiseGeneratorOctaves(random, 8);
        this.scaleNoise = new NoiseGeneratorOctaves(random, 10);
        this.depthNoise = new NoiseGeneratorOctaves(random, 16);
        this.beachNoise = new NoiseGeneratorOctaves(random, 4);
        this.surfaceNoise = new NoiseGeneratorOctaves(random, 4);
        initialized = true;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunkAccess) {
        initNoise(0L); 

        int chunkX = chunkAccess.getPos().x();
        int chunkZ = chunkAccess.getPos().z();

        byte xSize = 4;
        byte ySize = 64;
        int xSize1 = xSize + 1;
        byte ySize1 = 17;
        int zSize1 = xSize + 1;

        this.noiseArray = this.initializeNoiseField(this.noiseArray, chunkX * xSize, 0, chunkZ * xSize, xSize1, ySize1, zSize1);

        BlockState stone = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.STONE).defaultBlockState();
        BlockState water = EchoesFluids.ALPHA_WATER_BLOCK.defaultBlockState();
        BlockState ice = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.ICE).defaultBlockState();

        for (int i = 0; i < xSize; ++i) {
            for (int j = 0; j < xSize; ++j) {
                for (int k = 0; k < 16; ++k) {
                    double d0 = 0.125D;
                    double d1 = this.noiseArray[((i + 0) * zSize1 + j + 0) * ySize1 + k + 0];
                    double d2 = this.noiseArray[((i + 0) * zSize1 + j + 1) * ySize1 + k + 0];
                    double d3 = this.noiseArray[((i + 1) * zSize1 + j + 0) * ySize1 + k + 0];
                    double d4 = this.noiseArray[((i + 1) * zSize1 + j + 1) * ySize1 + k + 0];
                    double d5 = (this.noiseArray[((i + 0) * zSize1 + j + 0) * ySize1 + k + 1] - d1) * d0;
                    double d6 = (this.noiseArray[((i + 0) * zSize1 + j + 1) * ySize1 + k + 1] - d2) * d0;
                    double d7 = (this.noiseArray[((i + 1) * zSize1 + j + 0) * ySize1 + k + 1] - d3) * d0;
                    double d8 = (this.noiseArray[((i + 1) * zSize1 + j + 1) * ySize1 + k + 1] - d4) * d0;

                    for (int l = 0; l < 8; ++l) {
                        double d9 = 0.25D;
                        double d10 = d1;
                        double d11 = d2;
                        double d12 = (d3 - d1) * d9;
                        double d13 = (d4 - d2) * d9;

                        for (int i1 = 0; i1 < 4; ++i1) {
                            double d14 = 0.25D;
                            double d15 = d10;
                            double d16 = (d11 - d10) * d14;

                            for (int j1 = 0; j1 < 4; ++j1) {
                                int x = i * 4 + i1;
                                int y = k * 8 + l;
                                int z = j * 4 + j1;

                                BlockState state = Blocks.AIR.defaultBlockState();
                                if (y < ySize) {
                                    state = water;
                                }
                                if (d15 > 0.0D) {
                                    state = stone;
                                }

                                chunkAccess.setBlockState(new BlockPos(x, y, z), state);
                                d15 += d16;
                            }
                            d10 += d12;
                            d11 += d13;
                        }
                        d1 += d5;
                        d2 += d6;
                        d3 += d7;
                        d4 += d8;
                    }
                }
            }
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }

    private double[] initializeNoiseField(double[] outArray, int xOffset, int yOffset, int zOffset, int xSize, int ySize, int zSize) {
        if (outArray == null) {
            outArray = new double[xSize * ySize * zSize];
        }

        double d0 = 684.412D;
        double d1 = 684.412D;

        this.depthNoiseBuffer = this.scaleNoise.func_4109_a(this.depthNoiseBuffer, xOffset, zOffset, xSize, zSize, 1.121D, 1.121D, 0.5D);
        this.scaleNoiseBuffer = this.depthNoise.func_4109_a(this.scaleNoiseBuffer, xOffset, zOffset, xSize, zSize, 200.0D, 200.0D, 0.5D);
        this.mainNoiseBuffer = this.mainPerlinNoise.generateNoiseOctaves(this.mainNoiseBuffer, (double)xOffset, (double)yOffset, (double)zOffset, xSize, ySize, zSize, d0 / 80.0D, d1 / 160.0D, d0 / 80.0D);
        this.minLimitNoiseBuffer = this.minLimitPerlinNoise.generateNoiseOctaves(this.minLimitNoiseBuffer, (double)xOffset, (double)yOffset, (double)zOffset, xSize, ySize, zSize, d0, d1, d0);
        this.maxLimitNoiseBuffer = this.maxLimitPerlinNoise.generateNoiseOctaves(this.maxLimitNoiseBuffer, (double)xOffset, (double)yOffset, (double)zOffset, xSize, ySize, zSize, d0, d1, d0);

        int index1 = 0;
        int index2 = 0;
        int sizeRatio = 16 / xSize;

        for (int i = 0; i < xSize; ++i) {
            int j = i * sizeRatio + sizeRatio / 2;
            for (int k = 0; k < zSize; ++k) {
                int l = k * sizeRatio + sizeRatio / 2;

                double temp = 0.5D; 
                double hum = 0.5D;

                double d2 = temp * hum;
                double d3 = 1.0D - d2;
                d3 *= d3;
                d3 *= d3;
                d3 = 1.0D - d3;

                double d4 = (this.depthNoiseBuffer[index2] + 256.0D) / 512.0D;
                d4 *= d3;
                if (d4 > 1.0D) d4 = 1.0D;

                double d5 = this.scaleNoiseBuffer[index2] / 8000.0D;
                if (d5 < 0.0D) {
                    d5 = -d5 * 0.3D;
                }

                d5 = d5 * 3.0D - 2.0D;
                if (d5 < 0.0D) {
                    d5 /= 2.0D;
                    if (d5 < -1.0D) d5 = -1.0D;
                    d5 /= 1.4D;
                    d5 /= 2.0D;
                    d4 = 0.0D;
                } else {
                    if (d5 > 1.0D) d5 = 1.0D;
                    d5 /= 8.0D;
                }

                if (d4 < 0.0D) d4 = 0.0D;
                d4 += 0.5D;
                d5 = d5 * (double)ySize / 16.0D;
                double d6 = (double)ySize / 2.0D + d5 * 4.0D;
                ++index2;

                for (int i1 = 0; i1 < ySize; ++i1) {
                    double d7 = 0.0D;
                    double d8 = ((double)i1 - d6) * 12.0D / d4;
                    if (d8 < 0.0D) d8 *= 4.0D;

                    double d9 = this.minLimitNoiseBuffer[index1] / 512.0D;
                    double d10 = this.maxLimitNoiseBuffer[index1] / 512.0D;
                    double d11 = (this.mainNoiseBuffer[index1] / 10.0D + 1.0D) / 2.0D;

                    if (d11 < 0.0D) d7 = d9;
                    else if (d11 > 1.0D) d7 = d10;
                    else d7 = d9 + (d10 - d9) * d11;

                    d7 -= d8;
                    if (i1 > ySize - 4) {
                        double d12 = (double)((float)(i1 - (ySize - 4)) / 3.0F);
                        d7 = d7 * (1.0D - d12) + -10.0D * d12;
                    }

                    outArray[index1] = d7;
                    ++index1;
                }
            }
        }
        return outArray;
    }

    @Override
    public void applyBiomeDecoration(net.minecraft.world.level.WorldGenLevel worldGenLevel, ChunkAccess chunkAccess, StructureManager structureManager) {
        if (!initialized) {
            initNoise(worldGenLevel.getSeed());
        }

        super.applyBiomeDecoration(worldGenLevel, chunkAccess, structureManager);

        int chunkX = chunkAccess.getPos().x();
        int chunkZ = chunkAccess.getPos().z();
        Random treeRandom = new Random((long)chunkX * 341873128712L + (long)chunkZ * 132897987541L + worldGenLevel.getSeed());

        int treeCount = 0;
        if (treeRandom.nextInt(10) < 4) {
            treeCount = treeRandom.nextInt(2) + 1;
        }

        for (int t = 0; t < treeCount; t++) {
            int tx = chunkAccess.getPos().getMinBlockX() + treeRandom.nextInt(16);
            int tz = chunkAccess.getPos().getMinBlockZ() + treeRandom.nextInt(16);
            int ty = worldGenLevel.getHeight(Heightmap.Types.WORLD_SURFACE_WG, tx, tz);
            generateAlphaTree(worldGenLevel, treeRandom, tx, ty, tz);
        }

        net.minecraft.core.BlockPos.MutableBlockPos mutable = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = worldGenLevel.getMinY(); y < worldGenLevel.getMaxY(); y++) {
                    mutable.set(chunkAccess.getPos().getMinBlockX() + x, y, chunkAccess.getPos().getMinBlockZ() + z);
                    net.minecraft.world.level.block.state.BlockState state = worldGenLevel.getBlockState(mutable);
                    if (com.echoesofthevoid.echoes.block.EchoesBlocks.ALPHA_BLOCK_MAP.containsKey(state.getBlock())) {
                        worldGenLevel.setBlock(mutable, com.echoesofthevoid.echoes.block.EchoesBlocks.ALPHA_BLOCK_MAP.get(state.getBlock()).defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    private void generateAlphaTree(net.minecraft.world.level.WorldGenLevel level, Random random, int x, int y, int z) {
        int height = random.nextInt(3) + 4;
        if (y < 1 || y + height + 1 > 128) return;

        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        boolean canFit = true;
        for (int y1 = y; y1 <= y + 1 + height; ++y1) {
            int radius = 1;
            if (y1 == y) radius = 0;
            if (y1 >= y + 1 + height - 2) radius = 2;

            for (int x1 = x - radius; x1 <= x + radius && canFit; ++x1) {
                for (int z1 = z - radius; z1 <= z + radius && canFit; ++z1) {
                    mpos.set(x1, y1, z1);
                    BlockState bs = level.getBlockState(mpos);
                    if (!bs.isAir() && !bs.is(EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.OAK_LEAVES)) && !bs.is(Blocks.OAK_LEAVES)) {
                        canFit = false;
                    }
                }
            }
        }
        if (!canFit) return;

        mpos.set(x, y - 1, z);
        BlockState soil = level.getBlockState(mpos);
        BlockState grass = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState dirt = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.DIRT).defaultBlockState();
        BlockState log = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.OAK_LOG).defaultBlockState();
        BlockState leaves = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.OAK_LEAVES).defaultBlockState();

        if ((soil.is(grass.getBlock()) || soil.is(dirt.getBlock()) || soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.DIRT)) && y < 128 - height - 1) {
            level.setBlock(mpos, dirt, 3);

            for (int y1 = y - 3 + height; y1 <= y + height; ++y1) {
                int distFromTop = y1 - (y + height);
                int radius = 1 - distFromTop / 2;
                for (int x1 = x - radius; x1 <= x + radius; ++x1) {
                    int xDist = x1 - x;
                    for (int z1 = z - radius; z1 <= z + radius; ++z1) {
                        int zDist = z1 - z;
                        if (Math.abs(xDist) != radius || Math.abs(zDist) != radius || (random.nextInt(2) != 0 && distFromTop != 0)) {
                            mpos.set(x1, y1, z1);
                            if (level.getBlockState(mpos).isAir() || level.getBlockState(mpos).is(leaves.getBlock())) {
                                level.setBlock(mpos, leaves, 3);
                            }
                        }
                    }
                }
            }

            for (int y1 = 0; y1 < height; ++y1) {
                mpos.set(x, y + y1, z);
                BlockState bs = level.getBlockState(mpos);
                if (bs.isAir() || bs.is(leaves.getBlock()) || bs.is(Blocks.OAK_LEAVES)) {
                    level.setBlock(mpos, log, 3);
                }
            }
        }
    }

    @Override
    public void buildSurface(WorldGenRegion worldGenRegion, StructureManager structureManager, RandomState randomState, ChunkAccess chunkAccess) {
        initNoise(worldGenRegion.getSeed());
        int chunkX = chunkAccess.getPos().x();
        int chunkZ = chunkAccess.getPos().z();
        Random random = new Random((long)(chunkX * 341873128712L + chunkZ * 132897987541L));

        this.sandNoise = this.beachNoise.func_4109_a(this.sandNoise, chunkX * 16, chunkZ * 16, 16, 16, 0.03125D, 0.03125D, 1.0D);
        this.gravelNoise = this.beachNoise.func_4109_a(this.gravelNoise, chunkZ * 16, 109, 16, 16, 0.03125D, 1.0D, 0.03125D);
        this.soilNoise = this.surfaceNoise.func_4109_a(this.soilNoise, chunkX * 16, chunkZ * 16, 16, 16, 0.0625D, 0.0625D, 1.0D);

        BlockState dirt = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.DIRT).defaultBlockState();
        BlockState grass = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.GRASS_BLOCK).defaultBlockState();
        BlockState stone = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.STONE).defaultBlockState();
        BlockState bedrock = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.BEDROCK).defaultBlockState();
        BlockState sandBlock = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.SAND) != null ? EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.SAND).defaultBlockState() : Blocks.SAND.defaultBlockState();
        BlockState gravelBlock = EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.GRAVEL) != null ? EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.GRAVEL).defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
        BlockState water = EchoesFluids.ALPHA_WATER_BLOCK.defaultBlockState();

        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                boolean hasSandBeach = this.sandNoise[x + z * 16] + random.nextDouble() * 0.2D > 0.0D;
                boolean hasGravelBeach = this.gravelNoise[x + z * 16] + random.nextDouble() * 0.2D > 0.0D;
                int depth = (int)(this.soilNoise[x + z * 16] / 3.0D + 3.0D + random.nextDouble() * 0.25D);
                int run = -1;
                BlockState topBlock = grass;
                BlockState fillerBlock = dirt;

                for (int y = 127; y >= 0; --y) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (y <= random.nextInt(5)) {
                        chunkAccess.setBlockState(pos, bedrock);
                    } else {
                        BlockState current = chunkAccess.getBlockState(pos);
                        if (current.isAir()) {
                            run = -1;
                        } else if (current.is(stone.getBlock())) {
                            if (run == -1) {
                                if (depth <= 0) {
                                    topBlock = Blocks.AIR.defaultBlockState();
                                    fillerBlock = stone;
                                } else if (y >= 60 && y <= 65) {
                                    topBlock = grass;
                                    fillerBlock = dirt;
                                    if (hasGravelBeach) {
                                        topBlock = Blocks.AIR.defaultBlockState();
                                        fillerBlock = gravelBlock;
                                    }
                                    if (hasSandBeach) {
                                        topBlock = sandBlock;
                                        fillerBlock = sandBlock;
                                    }
                                }

                                if (y < 64 && topBlock.isAir()) {
                                    topBlock = water;
                                }

                                run = depth;
                                if (y >= 63) {
                                    chunkAccess.setBlockState(pos, topBlock);
                                } else {
                                    chunkAccess.setBlockState(pos, fillerBlock);
                                }
                            } else if (run > 0) {
                                --run;
                                chunkAccess.setBlockState(pos, fillerBlock);
                            }
                        }
                    }
                }
            }
        }
    }

    private final MapGenCaves caveGenerator = new MapGenCaves();

    @Override
    public void applyCarvers(WorldGenRegion worldGenRegion, long l, RandomState randomState, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunkAccess) {
        caveGenerator.generate(worldGenRegion, chunkAccess.getPos().x(), chunkAccess.getPos().z(), chunkAccess);
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion worldGenRegion) {}

    @Override
    public int getGenDepth() { return 128; }

    @Override
    public int getSeaLevel() { return 64; }

    @Override
    public int getMinY() { return 0; }

    @Override
    public int getBaseHeight(int i, int j, Heightmap.Types types, LevelHeightAccessor levelHeightAccessor, RandomState randomState) { return 64; }

    @Override
    public NoiseColumn getBaseColumn(int i, int j, LevelHeightAccessor levelHeightAccessor, RandomState randomState) { return new NoiseColumn(0, new BlockState[0]); }

    @Override
    public void addDebugScreenInfo(List<String> list, RandomState randomState, BlockPos blockPos) {}
}
