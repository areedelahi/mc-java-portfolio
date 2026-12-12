package com.echoesofthevoid.echoes.worldgen.alpha;

import com.echoesofthevoid.echoes.block.EchoesBlocks;
import com.echoesofthevoid.echoes.fluid.EchoesFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class MapGenCaves extends MapGenBase {
    protected void generateCaveNode(long seed, int chunkX, int chunkZ, ChunkAccess chunkAccess, double x, double y, double z, float radius, float angle, float pitch, int currentStep, int totalSteps, double scaleY) {
        double d0 = (double)(chunkX * 16 + 8);
        double d1 = (double)(chunkZ * 16 + 8);
        float f2 = 0.0F;
        float f3 = 0.0F;

        java.util.Random random = new java.util.Random(seed);

        if (totalSteps <= 0) {
            int i = this.range * 16 - 16;
            totalSteps = i - random.nextInt(i / 4);
        }

        boolean flag = false;
        if (currentStep == -1) {
            currentStep = totalSteps / 2;
            flag = true;
        }

        int j = random.nextInt(totalSteps / 2) + totalSteps / 4;
        for (boolean flag1 = random.nextInt(6) == 0; currentStep < totalSteps; ++currentStep) {
            double d2 = 1.5D + (double)(Mth.sin((float)currentStep * (float)Math.PI / (float)totalSteps) * radius * 1.0F);
            double d3 = d2 * scaleY;
            float f4 = Mth.cos(pitch);
            float f5 = Mth.sin(pitch);
            x += (double)(Mth.cos(angle) * f4);
            y += (double)f5;
            z += (double)(Mth.sin(angle) * f4);
            if (flag1) {
                pitch *= 0.92F;
            } else {
                pitch *= 0.7F;
            }

            pitch += f3 * 0.1F;
            angle += f2 * 0.1F;
            f3 *= 0.9F;
            f2 *= 0.75F;
            f3 += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            f2 += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;

            if (!flag && currentStep == j && radius > 1.0F && totalSteps > 0) {
                this.generateCaveNode(random.nextLong(), chunkX, chunkZ, chunkAccess, x, y, z, random.nextFloat() * 0.5F + 0.5F, angle - ((float)Math.PI / 2F), pitch / 3.0F, currentStep, totalSteps, 1.0D);
                this.generateCaveNode(random.nextLong(), chunkX, chunkZ, chunkAccess, x, y, z, random.nextFloat() * 0.5F + 0.5F, angle + ((float)Math.PI / 2F), pitch / 3.0F, currentStep, totalSteps, 1.0D);
                return;
            }

            if (flag || random.nextInt(4) != 0) {
                double d4 = x - d0;
                double d5 = z - d1;
                double d6 = (double)(totalSteps - currentStep);
                double d7 = (double)(radius + 2.0F + 16.0F);
                if (d4 * d4 + d5 * d5 - d6 * d6 > d7 * d7) {
                    return;
                }

                if (x >= d0 - 16.0D - d2 * 2.0D && z >= d1 - 16.0D - d2 * 2.0D && x <= d0 + 16.0D + d2 * 2.0D && z <= d1 + 16.0D + d2 * 2.0D) {
                    int k = Mth.floor(x - d2) - chunkX * 16 - 1;
                    int l = Mth.floor(x + d2) - chunkX * 16 + 1;
                    int i1 = Mth.floor(y - d3) - 1;
                    int j1 = Mth.floor(y + d3) + 1;
                    int k1 = Mth.floor(z - d2) - chunkZ * 16 - 1;
                    int l1 = Mth.floor(z + d2) - chunkZ * 16 + 1;
                    if (k < 0) k = 0;
                    if (l > 16) l = 16;
                    if (i1 < 1) i1 = 1;
                    if (j1 > 120) j1 = 120;
                    if (k1 < 0) k1 = 0;
                    if (l1 > 16) l1 = 16;

                    boolean flag2 = false;
                    for (int i2 = k; !flag2 && i2 < l; ++i2) {
                        for (int j2 = k1; !flag2 && j2 < l1; ++j2) {
                            for (int k2 = j1 + 1; !flag2 && k2 >= i1 - 1; --k2) {
                                if (k2 >= 0 && k2 < 128) {
                                    BlockState block = chunkAccess.getBlockState(new BlockPos(i2, k2, j2));
                                    if (block.is(Blocks.WATER) || block.is(EchoesFluids.ALPHA_WATER_BLOCK) || block.is(Blocks.LAVA)) {
                                        flag2 = true;
                                    }
                                    if (k2 != i1 - 1 && i2 != k && i2 != l - 1 && j2 != k1 && j2 != l1 - 1) {
                                        k2 = i1;
                                    }
                                }
                            }
                        }
                    }

                    if (!flag2) {
                        for (int l2 = k; l2 < l; ++l2) {
                            double d8 = ((double)(l2 + chunkX * 16) + 0.5D - x) / d2;
                            for (int i3 = k1; i3 < l1; ++i3) {
                                double d9 = ((double)(i3 + chunkZ * 16) + 0.5D - z) / d2;
                                if (d8 * d8 + d9 * d9 < 1.0D) {
                                    for (int j3 = j1; j3 > i1; --j3) {
                                        double d10 = ((double)(j3 - 1) + 0.5D - y) / d3;
                                        if (d10 > -0.7D && d8 * d8 + d10 * d10 + d9 * d9 < 1.0D) {
                                            BlockState blockState = chunkAccess.getBlockState(new BlockPos(l2, j3, i3));
                                            if (blockState.is(EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.STONE)) || blockState.is(EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.DIRT)) || blockState.is(EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.GRASS_BLOCK))) {
                                                if (j3 < 10) {
                                                    chunkAccess.setBlockState(new BlockPos(l2, j3, i3), Blocks.LAVA.defaultBlockState());
                                                } else {
                                                    chunkAccess.setBlockState(new BlockPos(l2, j3, i3), Blocks.AIR.defaultBlockState());
                                                    if (chunkAccess.getBlockState(new BlockPos(l2, j3 - 1, i3)).is(EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.DIRT))) {
                                                        chunkAccess.setBlockState(new BlockPos(l2, j3 - 1, i3), EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.GRASS_BLOCK).defaultBlockState());
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (flag) {
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void recursiveGenerate(WorldGenLevel level, int x, int z, int chunkX, int chunkZ, ChunkAccess chunkAccess) {
        int i = this.random.nextInt(this.random.nextInt(this.random.nextInt(40) + 1) + 1);
        if (this.random.nextInt(15) != 0) {
            i = 0;
        }

        for (int j = 0; j < i; ++j) {
            double d0 = (double)(x * 16 + this.random.nextInt(16));
            double d1 = (double)this.random.nextInt(this.random.nextInt(120) + 8);
            double d2 = (double)(z * 16 + this.random.nextInt(16));
            int k = 1;
            if (this.random.nextInt(4) == 0) {
                this.generateCaveNode(this.random.nextLong(), chunkX, chunkZ, chunkAccess, d0, d1, d2, 1.0F + this.random.nextFloat() * 6.0F, this.random.nextFloat() * (float)Math.PI * 2.0F, (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F, 0, 0, 1.0D);
                k += this.random.nextInt(4);
            }

            for (int l = 0; l < k; ++l) {
                float f = this.random.nextFloat() * (float)Math.PI * 2.0F;
                float f1 = (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float f2 = this.random.nextFloat() * 2.0F + this.random.nextFloat();
                if (this.random.nextInt(10) == 0) {
                    f2 *= this.random.nextFloat() * this.random.nextFloat() * 3.0F + 1.0F;
                }

                this.generateCaveNode(this.random.nextLong(), chunkX, chunkZ, chunkAccess, d0, d1, d2, f2, f, f1, 0, 0, 1.0D);
            }
        }
    }
}
