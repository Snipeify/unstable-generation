package net.unstablegeneration.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.unstablegeneration.FloatingFarlands;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.SpokelandsBridgesTerrain;
import net.unstablegeneration.SpokelandsSurfaceFunction;
import net.unstablegeneration.UnstableConfig;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(ChunkGenerator.class)
public class MixinChunkGenerator {

    private static final ConcurrentHashMap<Integer, BlockState[]> unstableGen$decaySourceCache = new ConcurrentHashMap<>();

    private boolean unstableGen$isExposedToAir(StructureWorldAccess world, int gx, int gy, int gz, int topY) {
        if (gy >= topY) return true;
        BlockPos.Mutable checkPos = new BlockPos.Mutable();
        if (world.getBlockState(checkPos.set(gx, gy + 1, gz)).isAir()) return true;
        if (world.getBlockState(checkPos.set(gx, gy, gz - 1)).isAir()) return true;
        if (world.getBlockState(checkPos.set(gx, gy, gz + 1)).isAir()) return true;
        if (world.getBlockState(checkPos.set(gx + 1, gy, gz)).isAir()) return true;
        if (world.getBlockState(checkPos.set(gx - 1, gy, gz)).isAir()) return true;
        return false;
    }

    @Inject(method = "generateFeatures", at = @At("HEAD"), cancellable = true)
    private void unstableGen$removeFurtherlandsFeatures(StructureWorldAccess world, Chunk chunk, StructureAccessor structureAccessor, CallbackInfo ci) {
        int startZ = chunk.getPos().getStartZ();
        long worldSeed = world.getSeed();

        boolean hasFlowerfield = (startZ + 15 >= 12_552_000 && startZ < 12_555_000);
        boolean hasWartsfield = (startZ + 15 >= 12_556_000 && startZ < 12_558_000);
        boolean hasWaveylands = (startZ + 15 >= 12_558_000 && startZ < 12_600_000);
        boolean hasRavenger = (startZ + 15 >= 12_600_000 && startZ < 12_620_000);
        boolean hasWarpforest = (startZ + 15 >= 12_620_000 && startZ < 12_670_000);

        if (hasFlowerfield || hasWartsfield || hasWaveylands || hasRavenger || hasWarpforest) {
            int botY = chunk.getBottomY();
            int topY = botY + chunk.getHeight() - 1;
            BlockPos.Mutable pos = new BlockPos.Mutable();

            for (int x = 0; x < 16; x++) {
                int gx = chunk.getPos().getStartX() + x;
                for (int z = 0; z < 16; z++) {
                    int gz = startZ + z;

                    if (gz >= 12_552_000 && gz < 12_555_000) {
                        // Flowerfield
                        double baseHeight = SpokelandsSurfaceFunction.getFlowerfieldBaseHeight(gx, gz);
                        double targetHeight = SpokelandsSurfaceFunction.getFlowerfieldSurfaceHeight(gx, gz);
                        int groundY = (int) Math.round(targetHeight);
                        boolean isMountain = (targetHeight - baseHeight > 3.0);

                        for (int y = topY; y >= botY; y--) {
                            pos.set(x, y, z);

                            if (y > groundY) {
                                if (y == groundY + 1 && !isMountain) {
                                    long flowerHash = (long) gx * 31298711L ^ (long) gz * 116129781L;
                                    double frand = (double) (Math.abs(flowerHash) % 100) / 100.0;
                                    if (frand < 0.75) {
                                        BlockState flower;
                                        if (frand < 0.25) {
                                            flower = Blocks.OXEYE_DAISY.getDefaultState();
                                        } else if (frand < 0.50) {
                                            flower = Blocks.ALLIUM.getDefaultState();
                                        } else {
                                            flower = Blocks.DANDELION.getDefaultState();
                                        }
                                        chunk.setBlockState(pos, flower, 0);
                                    } else {
                                        chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                    }
                                } else {
                                    chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                }
                            } else if (y == groundY) {
                                chunk.setBlockState(pos, Blocks.MOSS_BLOCK.getDefaultState(), 0);
                            } else {
                                if (isMountain) {
                                    if (y >= groundY - 15) {
                                        chunk.setBlockState(pos, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 0);
                                    } else if (y >= botY + 5) {
                                        chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                                    } else {
                                        chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                    }
                                } else {
                                    if (y >= groundY - 3) {
                                        chunk.setBlockState(pos, Blocks.DIRT.getDefaultState(), 0);
                                    } else if (y >= botY + 5) {
                                        chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                                    } else {
                                        chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                    }
                                }
                            }
                        }
                    } else if (gz >= 12_556_000 && gz < 12_558_000) {
                        for (int y = topY; y >= botY; y--) {
                            pos.set(x, y, z);
                            BlockState treeState = unstableGen$getWartsfieldTreeBlock(world, worldSeed, gx, y, gz);
                            if (treeState != null) {
                                chunk.setBlockState(pos, treeState, 0);
                            }
                        }
                    } else if (gz >= 12_558_000 && gz < 12_600_000) {
                        if (gz >= 12580000 && gz < 12590000) {
                            for (int y = topY; y >= botY; y--) {
                                pos.set(x, y, z);

                                int dist = 12590000 - gz;
                                if (dist > 0 && dist <= 25) {
                                    int wallY = (int) Math.round(unstableGen$getRainbowHeight(gx, 12590000));
                                    if (y <= wallY) {
                                        boolean inLedge = false;
                                        int cx = Math.floorDiv(gx, 16);
                                        int cy = Math.floorDiv(y, 16);

                                        for (int dx = -1; dx <= 1; dx++) {
                                            for (int dy = -1; dy <= 1; dy++) {
                                                int cellX = cx + dx;
                                                int cellY = cy + dy;

                                                long cellHash = (long) cellX * 73856093L ^ (long) cellY * 19349663L ^ 9999L;
                                                Random lr = new Random(cellHash);

                                                int numLedgesInCell = 1 + lr.nextInt(3);
                                                for (int l = 0; l < numLedgesInCell; l++) {
                                                    int ledgeX = cellX * 16 + lr.nextInt(16);
                                                    int ledgeTopY = cellY * 16 + lr.nextInt(16);
                                                    if (ledgeTopY > wallY) continue;

                                                    double bWidth = 3.0 + lr.nextDouble() * 6.0;
                                                    double bDepth = 2.0 + lr.nextDouble() * 6.0;
                                                    double bCorner = Math.min(bWidth, bDepth) * 0.5;
                                                    double bBot = ledgeTopY - (4.0 + lr.nextDouble() * 8.0);

                                                    if (y >= bBot && y <= ledgeTopY) {
                                                        double currentW = bWidth;
                                                        double currentD = bDepth;
                                                        double drop = y - bBot;

                                                        if (drop < 5.0) {
                                                            double shrink = (5.0 - drop) * 0.7;
                                                            currentW = Math.max(0.5, currentW - shrink);
                                                            currentD = Math.max(0.5, currentD - shrink);
                                                            bCorner = Math.min(currentW, currentD) * 0.5;
                                                        }

                                                        double ledgeCenterZ = 12590000;
                                                        double dxDist = Math.abs(gx + 0.5 - ledgeX);
                                                        double dzDist = Math.abs(gz + 0.5 - ledgeCenterZ);

                                                        if (dxDist < currentW && dzDist < currentD) {
                                                            double innerW = Math.max(0.0, currentW - bCorner);
                                                            double innerD = Math.max(0.0, currentD - bCorner);

                                                            if (dxDist > innerW && dzDist > innerD) {
                                                                double cdx2 = dxDist - innerW;
                                                                double cdz2 = dzDist - innerD;
                                                                if ((cdx2 * cdx2 + cdz2 * cdz2) <= (bCorner * bCorner)) {
                                                                    inLedge = true;
                                                                }
                                                            } else {
                                                                inLedge = true;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        double smoothBulge = (Math.sin(gx * 0.05) * 3.0 + Math.sin(y * 0.05) * 3.0 + Math.cos((gx + y) * 0.03) * 4.0);
                                        if (dist <= smoothBulge) inLedge = true;

                                        if (inLedge) {
                                            boolean blockAbove = false;
                                            if (y + 1 <= wallY) {
                                                double sbAbove = (Math.sin(gx * 0.05) * 3.0 + Math.sin((y+1) * 0.05) * 3.0 + Math.cos((gx + y + 1) * 0.03) * 4.0);
                                                if (dist <= sbAbove) blockAbove = true;
                                                else {
                                                    int cya = Math.floorDiv(y+1, 16);
                                                    for (int ddx = -1; ddx <= 1; ddx++) {
                                                        for (int ddy = -1; ddy <= 1; ddy++) {
                                                            int cellX = cx + ddx;
                                                            int cellY = cya + ddy;
                                                            long cellHash = (long) cellX * 73856093L ^ (long) cellY * 19349663L ^ 9999L;
                                                            Random lr = new Random(cellHash);
                                                            int numLedgesInCell = 1 + lr.nextInt(3);
                                                            for (int l = 0; l < numLedgesInCell; l++) {
                                                                int ledgeX = cellX * 16 + lr.nextInt(16);
                                                                int ledgeTopY = cellY * 16 + lr.nextInt(16);
                                                                if (ledgeTopY > wallY) continue;
                                                                double bWidth = 3.0 + lr.nextDouble() * 6.0;
                                                                double bDepth = 2.0 + lr.nextDouble() * 6.0;
                                                                double bCorner = Math.min(bWidth, bDepth) * 0.5;
                                                                double bBot = ledgeTopY - (4.0 + lr.nextDouble() * 8.0);

                                                                if (y+1 >= bBot && y+1 <= ledgeTopY) {
                                                                    double currentW = bWidth;
                                                                    double currentD = bDepth;
                                                                    double drop = (y+1) - bBot;
                                                                    if (drop < 5.0) {
                                                                        double shrink = (5.0 - drop) * 0.7;
                                                                        currentW = Math.max(0.5, currentW - shrink);
                                                                        currentD = Math.max(0.5, currentD - shrink);
                                                                        bCorner = Math.min(currentW, currentD) * 0.5;
                                                                    }
                                                                    double ledgeCenterZ = 12590000;
                                                                    double dxDist = Math.abs(gx + 0.5 - ledgeX);
                                                                    double dzDist = Math.abs(gz + 0.5 - ledgeCenterZ);
                                                                    if (dxDist < currentW && dzDist < currentD) {
                                                                        double innerW = Math.max(0.0, currentW - bCorner);
                                                                        double innerD = Math.max(0.0, currentD - bCorner);
                                                                        if (dxDist > innerW && dzDist > innerD) {
                                                                            double cdx2 = dxDist - innerW;
                                                                            double cdz2 = dzDist - innerD;
                                                                            if ((cdx2 * cdx2 + cdz2 * cdz2) <= (bCorner * bCorner)) {
                                                                                blockAbove = true;
                                                                            }
                                                                        } else {
                                                                            blockAbove = true;
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            if (!blockAbove) {
                                                chunk.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                            } else if (y >= wallY - 3) {
                                                chunk.setBlockState(pos, Blocks.DIRT.getDefaultState(), 0);
                                            } else {
                                                boolean deep = (y < 0);
                                                long oreHash = (long) gx * 31298711L ^ (long) y * 999983L ^ (long) gz * 116129781L;
                                                long oreVal = Math.abs(oreHash) % 1000;
                                                BlockState state;
                                                if (oreVal < 15) state = deep ? Blocks.DEEPSLATE_COAL_ORE.getDefaultState() : Blocks.COAL_ORE.getDefaultState();
                                                else if (oreVal < 25) state = deep ? Blocks.DEEPSLATE_IRON_ORE.getDefaultState() : Blocks.IRON_ORE.getDefaultState();
                                                else if (oreVal < 33) state = deep ? Blocks.DEEPSLATE_COPPER_ORE.getDefaultState() : Blocks.COPPER_ORE.getDefaultState();
                                                else if (oreVal < 37) state = deep ? Blocks.DEEPSLATE_GOLD_ORE.getDefaultState() : Blocks.GOLD_ORE.getDefaultState();
                                                else if (oreVal < 42) state = deep ? Blocks.DEEPSLATE_REDSTONE_ORE.getDefaultState() : Blocks.REDSTONE_ORE.getDefaultState();
                                                else if (oreVal < 44) state = deep ? Blocks.DEEPSLATE_LAPIS_ORE.getDefaultState() : Blocks.LAPIS_ORE.getDefaultState();
                                                else if (oreVal < 46 && y < 16) state = deep ? Blocks.DEEPSLATE_DIAMOND_ORE.getDefaultState() : Blocks.DIAMOND_ORE.getDefaultState();
                                                else state = deep ? Blocks.DEEPSLATE.getDefaultState() : Blocks.STONE.getDefaultState();
                                                chunk.setBlockState(pos, state, 0);
                                            }
                                            continue;
                                        }
                                    }
                                }

                                SpokelandsBridgesTerrain.generateBlock(chunk, pos, gx, y, gz, botY, topY);
                            }
                            continue;
                        }

                        if (gz >= 12_590_000 && gz < 12_600_000) {
                            // Rainbow field
                            double targetHeight = unstableGen$getRainbowHeight(gx, gz);
                            int groundY = (int) Math.round(targetHeight);

                            for (int y = topY; y >= botY; y--) {
                                pos.set(x, y, z);

                                 BlockState treeState = (gz < 12_599_970) ? unstableGen$getRainbowTreeBlock(gx, y, gz, topY) : null;
                                 if (treeState != null && y >= groundY) {
                                     chunk.setBlockState(pos, treeState, 0);
                                     continue;
                                 }

                                if (y > groundY) {
                                    if (y == groundY + 1) {
                                        long flowerHash = (long) gx * 31298711L ^ (long) gz * 116129781L;
                                        double frand = (double) (Math.abs(flowerHash) % 100) / 100.0;
                                        if (frand < 0.65) {
                                            if (frand < 0.40) {
                                                BlockState flower;
                                                int flowerChoice = (int) (Math.abs(flowerHash) % 6);
                                                if (flowerChoice == 0) {
                                                    flower = Blocks.ALLIUM.getDefaultState();
                                                } else if (flowerChoice == 1) {
                                                    flower = Blocks.TORCHFLOWER.getDefaultState();
                                                } else if (flowerChoice == 2) {
                                                    flower = Blocks.DANDELION.getDefaultState();
                                                } else if (flowerChoice == 3) {
                                                    flower = Blocks.POPPY.getDefaultState();
                                                } else if (flowerChoice == 4) {
                                                    flower = Blocks.OXEYE_DAISY.getDefaultState();
                                                } else {
                                                    flower = Blocks.CORNFLOWER.getDefaultState();
                                                }
                                                chunk.setBlockState(pos, flower, 0);
                                            } else {
                                                chunk.setBlockState(pos, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                            }
                                        } else {
                                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                        }
                                    } else {
                                        chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                    }
                                } else if (y == groundY) {
                                    chunk.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                } else if (y >= groundY - 3) {
                                    chunk.setBlockState(pos, Blocks.DIRT.getDefaultState(), 0);
                                } else if (y >= botY + 5) {
                                    // Stone with ores, deepslate versions below 0
                                    boolean deep = (y < 0);
                                    long oreHash = (long) gx * 31298711L ^ (long) y * 999983L ^ (long) gz * 116129781L;
                                    long oreVal = Math.abs(oreHash) % 1000;

                                    BlockState state;
                                    if (oreVal < 15) {
                                        state = deep ? Blocks.DEEPSLATE_COAL_ORE.getDefaultState() : Blocks.COAL_ORE.getDefaultState();
                                    } else if (oreVal < 25) {
                                        state = deep ? Blocks.DEEPSLATE_IRON_ORE.getDefaultState() : Blocks.IRON_ORE.getDefaultState();
                                    } else if (oreVal < 33) {
                                        state = deep ? Blocks.DEEPSLATE_COPPER_ORE.getDefaultState() : Blocks.COPPER_ORE.getDefaultState();
                                    } else if (oreVal < 37) {
                                        state = deep ? Blocks.DEEPSLATE_GOLD_ORE.getDefaultState() : Blocks.GOLD_ORE.getDefaultState();
                                    } else if (oreVal < 42) {
                                        state = deep ? Blocks.DEEPSLATE_REDSTONE_ORE.getDefaultState() : Blocks.REDSTONE_ORE.getDefaultState();
                                    } else if (oreVal < 44) {
                                        state = deep ? Blocks.DEEPSLATE_LAPIS_ORE.getDefaultState() : Blocks.LAPIS_ORE.getDefaultState();
                                    } else if (oreVal < 46 && y < 16) {
                                        state = deep ? Blocks.DEEPSLATE_DIAMOND_ORE.getDefaultState() : Blocks.DIAMOND_ORE.getDefaultState();
                                    } else {
                                        state = deep ? Blocks.DEEPSLATE.getDefaultState() : Blocks.STONE.getDefaultState();
                                    }
                                    chunk.setBlockState(pos, state, 0);
                                } else {
                                    chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                }
                            }
                            continue;
                        }

                        // Waveylands
                        if (gz < 12_558_200) {
                            // Entrance field
                            double targetHeight = SpokelandsSurfaceFunction.getWaveylandsEntranceHeight(gx, gz);
                            int groundY = (int) Math.round(targetHeight);

                            for (int y = topY; y >= botY; y--) {
                                pos.set(x, y, z);
                                if (y > groundY) {
                                    if (y == groundY + 1) {
                                        long grassHash = (long) gx * 31298711L ^ (long) gz * 116129781L;
                                        double grand = (double) (Math.abs(grassHash) % 100) / 100.0;
                                        if (grand < 0.60) {
                                            if (grand < 0.20) {
                                                chunk.setBlockState(pos, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                            } else {
                                                if (y + 1 <= topY) {
                                                    chunk.setBlockState(pos, Blocks.TALL_GRASS.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.LOWER), 0);
                                                    BlockPos above = pos.up();
                                                    chunk.setBlockState(above, Blocks.TALL_GRASS.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.UPPER), 0);
                                                } else {
                                                    chunk.setBlockState(pos, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                                }
                                            }
                                        } else {
                                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                        }
                                    } else {
                                        chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                    }
                                } else if (y == groundY) {
                                    chunk.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                } else if (y >= groundY - 15) { // thick dirt so stone doesn't show on slopes
                                    chunk.setBlockState(pos, Blocks.DIRT.getDefaultState(), 0);
                                } else if (y >= botY + 5) {
                                    chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                                } else {
                                    chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                }
                            }
                        } else if (gz < 12_559_000) {
                            // Ribbons over a flat floor at Y=62
                            for (int y = topY; y >= botY; y--) {
                                pos.set(x, y, z);

                                if (y <= 62) {
                                    if (y == 62) {
                                        chunk.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                        long grassHash = (long) gx * 31298711L ^ (long) gz * 116129781L;
                                        double grand = (double) (Math.abs(grassHash) % 100) / 100.0;
                                        if (grand < 0.60) {
                                            BlockPos above = pos.up();
                                            if (grand < 0.20) {
                                                chunk.setBlockState(above, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                            } else {
                                                if (above.getY() + 1 <= topY) {
                                                    chunk.setBlockState(above, Blocks.TALL_GRASS.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.LOWER), 0);
                                                    chunk.setBlockState(above.up(), Blocks.TALL_GRASS.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.UPPER), 0);
                                                } else {
                                                    chunk.setBlockState(above, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                                }
                                            }
                                        }
                                    } else if (y >= 59) {
                                        chunk.setBlockState(pos, Blocks.DIRT.getDefaultState(), 0);
                                    } else if (y >= botY + 5) {
                                        chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                                    } else {
                                        chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                    }
                                } else {
                                    boolean inRibbon = SpokelandsSurfaceFunction.isWaveylandsRibbon(gx, y, gz);
                                    if (inRibbon) {
                                        boolean hasAbove = SpokelandsSurfaceFunction.isWaveylandsRibbon(gx, y + 1, gz);
                                         if (!hasAbove) {
                                             double mossNoise = GreatSeaTerrain.noise2D(gx * 0.03, gz * 0.03, 987654L);
                                             if (mossNoise > 0.25) {
                                                 chunk.setBlockState(pos, Blocks.MOSS_BLOCK.getDefaultState(), 0);
                                             } else {
                                                 chunk.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                             }
                                             long grassHash = (long) gx * 31298711L ^ (long) gz * 116129781L ^ (long) y * 987123L;
                                            double grand = (double) (Math.abs(grassHash) % 100) / 100.0;
                                            if (grand < 0.60) {
                                                BlockPos above = pos.up();
                                                if (grand < 0.20) {
                                                    if (chunk.getBlockState(above).isAir()) {
                                                        chunk.setBlockState(above, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                                    }
                                                } else {
                                                    if (above.getY() + 1 <= topY && chunk.getBlockState(above).isAir() && chunk.getBlockState(above.up()).isAir()) {
                                                        chunk.setBlockState(above, Blocks.TALL_GRASS.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.LOWER), 0);
                                                        chunk.setBlockState(above.up(), Blocks.TALL_GRASS.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.UPPER), 0);
                                                    } else if (chunk.getBlockState(above).isAir()) {
                                                        chunk.setBlockState(above, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                                    }
                                                }
                                            }
                                        } else {
                                            boolean hasAbove2 = SpokelandsSurfaceFunction.isWaveylandsRibbon(gx, y + 2, gz);
                                            if (!hasAbove2) {
                                                chunk.setBlockState(pos, Blocks.DIRT.getDefaultState(), 0);
                                            } else {
                                                chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                                            }
                                        }
                                    } else {
                                        BlockState bs = chunk.getBlockState(pos);
                                        if (!bs.isOf(Blocks.SHORT_GRASS) && !bs.isOf(Blocks.TALL_GRASS)) {
                                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                        }
                                    }
                                }
                            }
                        } else {
                            // Dark forest: same terrain without the ribbons, plus a stair shaft down to Y=-50
                            double largeHills = Math.sin(gx * 0.015) * Math.sin(gz * 0.015) * 8.0;
                            double mediumHills = Math.sin(gx * 0.04) * Math.cos(gz * 0.04) * 4.0;
                            double smallHills = Math.cos(gx * 0.08) * Math.sin(gz * 0.08) * 1.5;
                            double targetHeight = 62.0 + largeHills + mediumHills + smallHills;
                            int groundY = (int) Math.round(targetHeight);

                            double largeEntrance = Math.sin(0.0) * Math.sin(12559500 * 0.015) * 8.0;
                            double mediumEntrance = Math.sin(0.0) * Math.cos(12559500 * 0.04) * 4.0;
                            double smallEntrance = Math.cos(0.0) * Math.sin(12559500 * 0.08) * 1.5;
                            int entranceY = (int) Math.round(62.0 + largeEntrance + mediumEntrance + smallEntrance);

                            // 3x3 shaft, 5x5 with walls. The trapdoor is in the NW corner at (0, 12559500)
                            boolean inOuterWall = (gx >= -1 && gx <= 3) && (gz >= 12559499 && gz <= 12559503);
                            boolean inInterior = (gx >= 0 && gx <= 2) && (gz >= 12559500 && gz <= 12559502);

                            for (int y = topY; y >= botY; y--) {
                                pos.set(x, y, z);

                                if (inOuterWall && y >= -63 && y <= topY) {
                                    if (y > entranceY) {
                                        chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                    } else if (y == entranceY) {
                                        if (gx == 0 && gz == 12559500) {
                                            chunk.setBlockState(pos, Blocks.PALE_OAK_TRAPDOOR.getDefaultState(), 0);
                                        } else {
                                            chunk.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                        }
                                    } else if (y >= entranceY - 2) {
                                        // Two empty blocks under the trapdoor for headroom
                                        if (inInterior) {
                                            boolean inPillar = (gx == 1) && (gz == 12559501);
                                            if (inPillar) {
                                                chunk.setBlockState(pos, Blocks.STONE_BRICKS.getDefaultState(), 0);
                                            } else {
                                                chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                            }
                                        } else {
                                            chunk.setBlockState(pos, Blocks.STONE_BRICKS.getDefaultState(), 0);
                                        }
                                    } else {
                                        if (inInterior) {
                                            if (y == -63) {
                                                chunk.setBlockState(pos, Blocks.STONE_BRICKS.getDefaultState(), 0);
                                            } else {
                                                // Center pillar
                                                boolean inPillar = (gx == 1) && (gz == 12559501);
                                                if (inPillar) {
                                                    chunk.setBlockState(pos, Blocks.STONE_BRICKS.getDefaultState(), 0);
                                                } else {
                                                    // Stairs spiral around the pillar, 8 blocks per loop
                                                    int i = -1;
                                                    Direction dir = null;

                                                    if (gz == 12559500) {
                                                        if (gx == 0) { i = 0; dir = Direction.WEST; } else if (gx == 1) { i = 1; dir = Direction.WEST; } else if (gx == 2) { i = 2; dir = Direction.NORTH; }
                                                    } else if (gx == 2) {
                                                        if (gz == 12559501) { i = 3; dir = Direction.NORTH; } else if (gz == 12559502) { i = 4; dir = Direction.EAST; }
                                                    } else if (gz == 12559502) {
                                                        if (gx == 1) { i = 5; dir = Direction.EAST; } else if (gx == 0) { i = 6; dir = Direction.SOUTH; }
                                                    } else if (gx == 0) {
                                                        if (gz == 12559501) { i = 7; dir = Direction.SOUTH; }
                                                    }

                                                    if (i != -1) {
                                                        int stepsFromTop = entranceY - 3 - y;
                                                        int posInLoop = ((stepsFromTop % 8) + 8) % 8;

                                                        if (posInLoop == i) {
                                                            chunk.setBlockState(pos, Blocks.STONE_BRICK_STAIRS.getDefaultState()
                                                                .with(StairsBlock.FACING, dir), 0);
                                                        } else if (i % 2 == 1 && posInLoop == (i + 1) % 8) {
                                                            // Stone brick under the edge stairs
                                                            chunk.setBlockState(pos, Blocks.STONE_BRICKS.getDefaultState(), 0);
                                                        } else {
                                                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                                        }
                                                    } else {
                                                        chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                                    }
                                                }
                                            }
                                        } else {
                                            if (gx == 0 && gz == 12559503 && (y == -62 || y == -61)) {
                                                chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                            } else {
                                                chunk.setBlockState(pos, Blocks.STONE_BRICKS.getDefaultState(), 0);
                                            }
                                        }
                                    }
                                } else {
                                    if (gz >= 12559000 && gz < 12570000 && y >= -63 && y <= 40) {
                                        double distToDoor = Math.sqrt(Math.pow(gx - 0, 2) + Math.pow(gz - 12559503, 2));
                                        int localFloorY = -63;
                                        if (distToDoor > 6.0) {
                                            double n1 = GreatSeaTerrain.noise2D(gx * 0.02, gz * 0.02, 12345L);
                                            double n2 = GreatSeaTerrain.noise2D(gx * 0.08, gz * 0.08, 54321L);
                                            double combined = (n1 + 0.5) * 4.0 + n2 * 1.5;
                                            if (combined > 0) {
                                                localFloorY = -63 + (int)Math.round(combined);
                                            }
                                        } else if (distToDoor > 3.0) {
                                            double n1 = GreatSeaTerrain.noise2D(gx * 0.02, gz * 0.02, 12345L);
                                            double n2 = GreatSeaTerrain.noise2D(gx * 0.08, gz * 0.08, 54321L);
                                            double combined = (n1 + 0.5) * 4.0 + n2 * 1.5;
                                            if (combined > 0) {
                                                double blend = (distToDoor - 3.0) / 3.0;
                                                localFloorY = -63 + (int)Math.round(combined * blend);
                                            }
                                        }

                                        if (y <= localFloorY) {
                                            if (y == localFloorY) {
                                                // Mostly mud with some bricks
                                                double mixNoise = GreatSeaTerrain.noise2D(gx * 0.1, gz * 0.1, 54321L);
                                                if (mixNoise > -0.2) {
                                                    chunk.setBlockState(pos, Blocks.MUD.getDefaultState(), 0);
                                                } else if (mixNoise > -0.5) {
                                                    chunk.setBlockState(pos, Blocks.CRACKED_DEEPSLATE_BRICKS.getDefaultState(), 0);
                                                } else {
                                                    chunk.setBlockState(pos, Blocks.DEEPSLATE_BRICKS.getDefaultState(), 0);
                                                }
                                            } else {
                                                // Bricks where the sides are exposed
                                                double mixNoise = GreatSeaTerrain.noise2D(gx * 0.1, gz * 0.1, 12345L);
                                                if (mixNoise > 0.0) {
                                                    chunk.setBlockState(pos, Blocks.DEEPSLATE_BRICKS.getDefaultState(), 0);
                                                } else {
                                                    chunk.setBlockState(pos, Blocks.CRACKED_DEEPSLATE_BRICKS.getDefaultState(), 0);
                                                }
                                            }
                                        } else {
                                            // Noodle caves
                                            double freq = 0.012;
                                            double n1 = GreatSeaTerrain.noise3D(gx * freq, y * freq, gz * freq, 123L);
                                            double n2 = GreatSeaTerrain.noise3D(gx * freq, y * freq, gz * freq, 456L);
                                            double distSq1 = n1 * n1 + n2 * n2;

                                            // Second network for more caves
                                            double n3 = GreatSeaTerrain.noise3D(gx * freq, y * freq, gz * freq, 111L);
                                            double n4 = GreatSeaTerrain.noise3D(gx * freq, y * freq, gz * freq, 222L);
                                            double distSq2 = n3 * n3 + n4 * n4;

                                            double thickNoise = GreatSeaTerrain.noise3D(gx * 0.01, y * 0.01, gz * 0.01, 789L);

                                            // Scaled so the tunnels keep their thickness
                                            double threshold = 0.0069 + (thickNoise * 0.0035);

                                            if ((distSq1 < threshold || distSq2 < threshold) && distToDoor > 4.0) {
                                                double blockNoise = GreatSeaTerrain.noise3D(gx * 0.1, y * 0.1, gz * 0.1, 999L);
                                                BlockState nState;
                                                if (blockNoise > 0.4) {
                                                    nState = Blocks.MUD.getDefaultState();
                                                } else if (blockNoise > 0.1) {
                                                    nState = Blocks.CRACKED_DEEPSLATE_BRICKS.getDefaultState();
                                                } else if (blockNoise > -0.2) {
                                                    nState = Blocks.DEEPSLATE_BRICKS.getDefaultState();
                                                } else {
                                                    nState = Blocks.DEEPSLATE.getDefaultState();
                                                }
                                                chunk.setBlockState(pos, nState, 0);
                                            } else {
                                                chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                            }
                                        }
                                    } else {
                                        BlockState treeState = unstableGen$getDarkforestTreeBlock(world, worldSeed, gx, y, gz);
                                        if (treeState != null && y >= groundY) {
                                            chunk.setBlockState(pos, treeState, 0);
                                            continue;
                                        }

                                        if (y > groundY) {
                                        if (y == groundY + 1) {
                                            long grassHash = (long) gx * 31298711L ^ (long) gz * 116129781L;
                                            double grand = (double) (Math.abs(grassHash) % 100) / 100.0;
                                            if (grand < 0.60) {
                                                if (grand < 0.20) {
                                                    chunk.setBlockState(pos, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                                } else {
                                                    if (y + 1 <= topY) {
                                                        chunk.setBlockState(pos, Blocks.TALL_GRASS.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.LOWER), 0);
                                                        BlockPos above = pos.up();
                                                        chunk.setBlockState(above, Blocks.TALL_GRASS.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.UPPER), 0);
                                                    } else {
                                                        chunk.setBlockState(pos, Blocks.SHORT_GRASS.getDefaultState(), 0);
                                                    }
                                                }
                                            } else {
                                                chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                            }
                                        } else {
                                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                        }
                                    } else if (y == groundY) {
                                        chunk.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                    } else if (y >= groundY - 15) {
                                        chunk.setBlockState(pos, Blocks.DIRT.getDefaultState(), 0);
                                    } else if (y >= botY + 5) {
                                        chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                                    } else {
                                        chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                    }
                                }
                            }
                        }
                    }
                }
            if (gz >= 12_600_000 && gz < 12_620_000) {
                            double targetHeight = unstableGen$getRavengerHeight(gx, gz);
                            int groundY = (int) Math.round(targetHeight);

                             double mountainTopY = unstableGen$getMountainHeight(gx, gz);

                             for (int y = topY; y >= botY; y--) {
                                 pos.set(x, y, z);

                                 // Sandstone roof
                                 if (gz >= 12_600_700 && gz <= 12_600_900) {
                                     double fade = 1.0;
                                     if (gz < 12_600_750) {
                                         fade = (gz - 12_600_700) / 50.0;
                                     } else if (gz > 12_600_850) {
                                         fade = (12_600_900 - gz) / 50.0;
                                     }

                                     if (fade > 0.0) {
                                         double targetRoofY = Math.min(265.0, topY - 15.0);
                                         double roofBase = targetRoofY + Math.sin(gx * 0.06) * Math.cos(gz * 0.06) * 10.0 + Math.cos(gx * 0.03) * 6.0;
                                         double thickness = (6.0 + Math.sin(gx * 0.04) * 3.0) * fade;

                                         int rLow = (int) Math.round(roofBase - thickness / 2.0);
                                         int rHigh = (int) Math.round(roofBase + thickness / 2.0);

                                         if (y >= rLow && y <= rHigh) {
                                             chunk.setBlockState(pos, Blocks.RED_SANDSTONE.getDefaultState(), 0);
                                             continue;
                                         }
                                     }
                                 }

                                 if (mountainTopY > 0 && y >= groundY && y <= mountainTopY) {
                                     chunk.setBlockState(pos, unstableGen$getMountainBlock(gx, y, gz), 0);
                                     continue;
                                 }

                                if (y > groundY) {
                                    chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                } else if (y == groundY) {
                                    long surfaceHash = (long) gx * 739391L ^ (long) gz * 91873111L;
                                    if ((Math.abs(surfaceHash) % 2) == 0) {
                                        chunk.setBlockState(pos, Blocks.RED_SAND.getDefaultState(), 0);
                                    } else {
                                        chunk.setBlockState(pos, Blocks.RED_SANDSTONE.getDefaultState(), 0);
                                    }
                                } else if (y >= groundY - 4) {
                                    chunk.setBlockState(pos, Blocks.RED_SANDSTONE.getDefaultState(), 0);
                                } else if (y >= botY + 5) {
                                    boolean deep = (y < 0);
                                    long oreHash = (long) gx * 31298711L ^ (long) y * 999983L ^ (long) gz * 116129781L;
                                    long oreVal = Math.abs(oreHash) % 1000;
                                    BlockState state;
                                    if (oreVal < 15) {
                                        state = deep ? Blocks.DEEPSLATE_COAL_ORE.getDefaultState() : Blocks.COAL_ORE.getDefaultState();
                                    } else if (oreVal < 25) {
                                        state = deep ? Blocks.DEEPSLATE_IRON_ORE.getDefaultState() : Blocks.IRON_ORE.getDefaultState();
                                    } else if (oreVal < 33) {
                                        state = deep ? Blocks.DEEPSLATE_COPPER_ORE.getDefaultState() : Blocks.COPPER_ORE.getDefaultState();
                                    } else if (oreVal < 37) {
                                        state = deep ? Blocks.DEEPSLATE_GOLD_ORE.getDefaultState() : Blocks.GOLD_ORE.getDefaultState();
                                    } else if (oreVal < 42) {
                                        state = deep ? Blocks.DEEPSLATE_REDSTONE_ORE.getDefaultState() : Blocks.REDSTONE_ORE.getDefaultState();
                                    } else if (oreVal < 44) {
                                        state = deep ? Blocks.DEEPSLATE_LAPIS_ORE.getDefaultState() : Blocks.LAPIS_ORE.getDefaultState();
                                    } else if (oreVal < 46 && y < 16) {
                                        state = deep ? Blocks.DEEPSLATE_DIAMOND_ORE.getDefaultState() : Blocks.DIAMOND_ORE.getDefaultState();
                                    } else {
                                        state = deep ? Blocks.DEEPSLATE.getDefaultState() : Blocks.STONE.getDefaultState();
                                    }
                                    chunk.setBlockState(pos, state, 0);
                                } else {
                                    chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                }
                            }
                        }

                        if (gz >= 12_620_000 && gz < 12_670_000) {
                            double targetHeight = unstableGen$getWarpforestHeight(gx, gz);
                            int groundY = (int) Math.round(targetHeight);

                            for (int y = topY; y >= botY; y--) {
                                pos.set(x, y, z);

                                BlockState treeState = unstableGen$getWarpforestTreeBlock(worldSeed, gx, y, gz);
                                if (treeState != null) {
                                    chunk.setBlockState(pos, treeState, 0);
                                } else if (y > groundY) {
                                    chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                } else if (y == groundY) {
                                    BlockState groundDecor = unstableGen$getWarpforestGroundBlock(worldSeed, gx, gz);
                                    if (groundDecor != null) {
                                        chunk.setBlockState(pos, groundDecor, 0);
                                    } else {
                                        chunk.setBlockState(pos, Blocks.WARPED_NYLIUM.getDefaultState(), 0);

                                        // Warped roots and fungus
                                        long plantHash = worldSeed ^ ((long) gx * 739391L) ^ ((long) gz * 91873111L);
                                        double prand = (double) (Math.abs(plantHash) % 100) / 100.0;
                                        if (prand < 0.12) {
                                            if (unstableGen$getWarpforestTreeBlock(worldSeed, gx, y + 1, gz) == null) {
                                                pos.set(x, y + 1, z);
                                                if (prand < 0.08) {
                                                    chunk.setBlockState(pos, Blocks.WARPED_ROOTS.getDefaultState(), 0);
                                                } else {
                                                    chunk.setBlockState(pos, Blocks.WARPED_FUNGUS.getDefaultState(), 0);
                                                }
                                            }
                                        }
                                    }
                                } else if (y >= groundY - 4) {
                                    chunk.setBlockState(pos, Blocks.NETHERRACK.getDefaultState(), 0);
                                } else if (y >= botY + 5) {
                                    chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                                } else {
                                    chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                }
                            }
                        }
                    }
                }

            // Second pass: grass on anything exposed
            BlockPos.Mutable pos2 = new BlockPos.Mutable();
            for (int x = 0; x < 16; x++) {
                int gx = chunk.getPos().getStartX() + x;
                for (int z = 0; z < 16; z++) {
                    int gz = startZ + z;
                    if (gz >= 12_558_000 && gz < 12_600_000) {
                        if (gz >= 12_580_000 && gz < 12_600_000) continue; // bridges and rainbow field
                        for (int y = topY; y >= botY; y--) {
                            pos2.set(x, y, z);
                            BlockState bs = chunk.getBlockState(pos2);
                            if (bs.isOf(Blocks.DIRT) || bs.isOf(Blocks.STONE)) {
                                if (unstableGen$isExposedToAir(world, gx, y, gz, topY)) {
                                    chunk.setBlockState(pos2, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                }
                            }
                        }
                    }
                }
            }

            if (startZ + 15 >= 12580000 && startZ < 12590000) {
                SpokelandsBridgesTerrain.generateHouses(world, chunk);
            }

            ci.cancel();
            return;
        }

        // No other features here, except in Wartsfield
        if (startZ + 15 >= 12_552_000 && startZ < 12_670_000) {
            if (!(startZ + 15 >= 12_556_000 && startZ < 12_558_000)) {
                ci.cancel();
                return;
            }
        }

        // Spikes Farlands: snow on the floor and spike tips
        if (chunk.getPos().getStartX() >= 12_575_000 && chunk.getPos().getStartX() < 12_580_000) {
            int botY = chunk.getBottomY();
            int topY = botY + chunk.getHeight() - 1;
            BlockPos.Mutable pos = new BlockPos.Mutable();
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    boolean isExposed = true;
                    for (int y = topY; y >= botY; y--) {
                        pos.set(x, y, z);
                        BlockState bs = chunk.getBlockState(pos);

                        if (bs.isOf(Blocks.WATER) || bs.isOf(Blocks.LAVA)) {
                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                            bs = Blocks.AIR.getDefaultState();
                        }

                        // Ignore plants when looking for the surface
                        if (bs.isAir() || bs.getBlock() instanceof PlantBlock) {
                            if (!isExposed) {
                                // Fill caves
                                chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                            } else {
                                isExposed = true;
                                if (!bs.isAir()) chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                            }
                        } else {
                            if (isExposed) {
                                chunk.setBlockState(pos, Blocks.SNOW_BLOCK.getDefaultState(), 0);
                                isExposed = false;
                            } else {
                                chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                            }
                        }
                    }
                }
            }
            ci.cancel();
        }

        // Flat plains: no features
        if (chunk.getPos().getStartX() >= 2_000_000 && chunk.getPos().getStartX() < 12_550_000) {
            ci.cancel();
        }

        // Copied Farlands: no vanilla features, trees are placed separately
        if (chunk.getPos().getStartX() >= 12_550_000 && chunk.getPos().getStartX() < 12_570_000) {
            ci.cancel();
        }

        // Grasshills and Sandhills: no features, flowers are added in MixinNoiseChunkGenerator
        if (chunk.getPos().getStartX() >= 12_630_000 && chunk.getPos().getStartX() < 12_650_000) {
            ci.cancel();
        }

        // No features from 12,800,902 on. Before that the repeating chunks still need their trees and flowers
        if (chunk.getPos().getStartX() >= 12_800_902) {
            int startX = chunk.getPos().getStartX();

            // One desert pyramid at (12803498, 102, 17550821)
            if (startX == 12803488 && startZ == 17550816) {
                UnstableGenerationMod.SERVER_TASKS.offer(() -> {
                    MinecraftServer server = UnstableGenerationMod.CACHED_SERVER;
                    if (server != null) {
                        ServerWorld w = server.getWorld(World.OVERWORLD);
                        if (w != null) {
                            String cmd = "place structure minecraft:desert_pyramid 12803498 102 17550821";
                            try {
                                server.getCommandManager().getDispatcher().execute(cmd, server.getCommandSource().withWorld(w).withSilent());
                            } catch (Exception e) {
                                UnstableGenerationMod.LOGGER.error("Failed to place pyramid at 12803498 102 17550821", e);
                            }
                        }
                    }
                });
            }

            // Ocean: fill everything in so there are no carver holes or gaps
            if (startX >= 12_801_940) {
                int botY  = chunk.getBottomY();
                int topY  = botY + chunk.getHeight() - 1;
                BlockPos.Mutable pos = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    int gx = startX + x;

                    // Beyond Farlands: remove water and lava
                    if (gx >= 12_802_100) {
                        for (int z = 0; z < 16; z++) {
                            for (int y = botY; y <= topY; y++) {
                                pos.set(x, y, z);
                                BlockState bs = chunk.getBlockState(pos);
                                if (bs.isOf(Blocks.WATER) || bs.isOf(Blocks.LAVA)) {
                                    chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                }
                            }
                        }
                        continue;
                    }

                    for (int z = 0; z < 16; z++) {
                        for (int y = botY; y <= topY; y++) {
                            pos.set(x, y, z);
                            BlockState bs = chunk.getBlockState(pos);
                            if (y >= 60 && y <= 62) {
                                // 3 deep water layer
                                if (!bs.isOf(Blocks.WATER)) {
                                    chunk.setBlockState(pos, Blocks.WATER.getDefaultState(), 0);
                                }
                            } else {
                                if (!bs.isAir()) {
                                    chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                }
                            }
                        }
                    }
                }
            }

            ci.cancel();
        }
    }

    @Inject(method = "generateFeatures", at = @At("HEAD"), cancellable = true)
    private void unstableGen$removeConfigStructures(StructureWorldAccess world, Chunk chunk, StructureAccessor structureAccessor, CallbackInfo ci) {
        int startZ = chunk.getPos().getStartZ();
        if (startZ + 15 >= 12580000 && startZ < 12590000) return; // Spokelands Bridges

        UnstableConfig cfg = UnstableConfig.getInstance();
        if (!cfg.removeVillages && !cfg.removeOminousVaults) return;
        boolean shouldWipe = false;
        for (var entry : chunk.getStructureStarts().entrySet()) {
            Structure structure = entry.getKey();
            String id = Registries.STRUCTURE_TYPE.getId(structure.getType()).toString();
            if (cfg.removeVillages && id.contains("village")) { shouldWipe = true; break; }
            if (cfg.removeOminousVaults && id.contains("trial_chamber")) { shouldWipe = true; break; }
        }
        if (shouldWipe) {
            chunk.setStructureStarts(Collections.emptyMap());
            chunk.setStructureReferences(Collections.emptyMap());
        }
    }

    @Inject(method = "generateFeatures", at = @At("HEAD"), cancellable = true)
    private void unstableGen$beachStructureCleanup(StructureWorldAccess world, Chunk chunk, StructureAccessor structureAccessor, CallbackInfo ci) {
        int startX = chunk.getPos().getStartX();
        int startZ = chunk.getPos().getStartZ();
        // Great Sea beaches
        boolean inXDonut = startX >= GreatSeaTerrain.FAR_BEACH_END && startX <= GreatSeaTerrain.BEACH_START;
        boolean inZDonut = startZ >= GreatSeaTerrain.NORTH_BEACH_INLAND && startZ <= GreatSeaTerrain.SOUTH_BEACH_INLAND;
        boolean isXBeach = inXDonut && inZDonut && (startX >= GreatSeaTerrain.OCEAN_X_MAX || startX <= GreatSeaTerrain.OCEAN_X_MIN);
        boolean isZBeach = inXDonut && inZDonut && (startZ <= GreatSeaTerrain.OCEAN_Z_MIN || startZ >= GreatSeaTerrain.OCEAN_Z_MAX);
        // No structures in the Repeating Farlands
        boolean isRepeatingFarlands = startX >= 12_580_000 && startX < 12_600_000;
        boolean isCopiedFarlands = startX >= 12_550_000 && startX < 12_570_000;
        // Same for Spokelands, except the bridges
        boolean isSpokelands = startZ + 15 >= 12_552_000 && startZ < 12_600_000;
        boolean isSpokelandsBridges = startZ + 15 >= 12_580_000 && startZ < 12_590_000;

        if (isXBeach || isZBeach || isRepeatingFarlands || isCopiedFarlands || (isSpokelands && !isSpokelandsBridges)) {
            chunk.setStructureStarts(Collections.emptyMap());
            chunk.setStructureReferences(Collections.emptyMap());
        }
    }

    @Inject(method = "generateFeatures", at = @At("RETURN"))
    private void unstableGen$farlandsPostFeatureCleanup(StructureWorldAccess world, Chunk chunk, StructureAccessor structureAccessor, CallbackInfo ci) {
        int startX = chunk.getPos().getStartX();
        int startZ = chunk.getPos().getStartZ();
        int botY = chunk.getBottomY();
        int topY = botY + chunk.getHeight() - 1;

        // Underworld: put the floor back after features
        if (botY <= -100) {
            BlockPos.Mutable pos = new BlockPos.Mutable();
            for (int x = 0; x < 16; x++) {
                int gx = startX + x;
                for (int z = 0; z < 16; z++) {
                    int gz = startZ + z;

                    double soulNoise = GreatSeaTerrain.noise2D(gx / 30.0, gz / 30.0, 4444L);
                    boolean soul = soulNoise > 0.65;
                    BlockState base = soul
                            ? Blocks.SOUL_SAND.getDefaultState()
                            : Blocks.MUD.getDefaultState();

                    for (int y = botY; y <= -508; y++) {
                        pos.set(x, y, z);
                        if (!chunk.getBlockState(pos).isOf(Blocks.BEDROCK)) {
                            chunk.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                        }
                    }

                    for (int y = -507; y <= -480; y++) {
                        pos.set(x, y, z);
                        BlockState bs = chunk.getBlockState(pos);
                        if (bs.isAir() || bs.isOf(Blocks.LAVA) || bs.isOf(Blocks.WATER)) {
                            chunk.setBlockState(pos, base, 0);
                        }
                    }
                }
            }
        }

        // Keep a copy of the source chunk for the decay pass
        if (startX == 12_799_984) {
            int cz = Math.floorDiv(startZ, 16);
            BlockState[] cache = new BlockState[16 * 16 * chunk.getHeight()];
            BlockPos.Mutable pos = new BlockPos.Mutable();
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = botY; y <= topY; y++) {
                        pos.set(x, y, z);
                        int idx = x | (z << 4) | ((y - botY) << 8);
                        cache[idx] = chunk.getBlockState(pos);
                    }
                }
            }
            unstableGen$decaySourceCache.put(cz, cache);
        }

        // Decay: copy the source chunk and remove more of it further out
        if (startX >= 12_800_000 && startX < 12_802_000) {
            BlockPos.Mutable pos = new BlockPos.Mutable();
            int cz = Math.floorDiv(startZ, 16);
            BlockState[] cache = unstableGen$decaySourceCache.get(cz);

            for (int x = 0; x < 16; x++) {
                int gx = startX + x;
                int srcGx = 12_799_984 + x;

                for (int z = 0; z < 16; z++) {
                    int gz = startZ + z;

                    // 0 at 12,800,800, 1 at 12,802,000
                    double fadeAlpha = (gx - 12_800_800.0) / (12_802_000.0 - 12_800_800.0);
                    fadeAlpha = Math.max(0.0, Math.min(1.0, fadeAlpha));

                    double cellSizeD = Math.pow(32.0, fadeAlpha);
                    int cellSize = Math.max(1, (int) cellSizeD);
                    double steepness = fadeAlpha * fadeAlpha * 2.5;

                    // Fallback height if the source chunk isn't cached
                    int fallbackSurfY = -999;
                    BlockState topBlock = Blocks.GRASS_BLOCK.getDefaultState();
                    BlockState fillBlock = Blocks.STONE.getDefaultState();
                    if (cache == null) {
                        int czDecay = Math.floorDiv(gz, 16);
                        long hd = (long) 799_999 * 2654435761L ^ (long) czDecay * 2246822519L;
                        hd ^= hd >>> 17; hd *= 0xbf58476d1ce4e5b9L;
                        hd ^= hd >>> 31; hd *= 0x94d049bb133111ebL;
                        hd ^= hd >>> 33;

                        double tH = (double)(hd & 0x7FFF_FFFFL) / (double)0x7FFF_FFFFL;
                        double pillarTop = 200.0 + tH * 30.0;

                        double rand1 = (double)((hd       & 0xFFFFL)) / 65535.0;
                        double rand2 = (double)(((hd>>16) & 0xFFFFL)) / 65535.0;
                        double rand3 = (double)(((hd>>32) & 0xFFFFL)) / 65535.0;
                        double rand4 = (double)(((hd>>48) & 0xFFFFL)) / 65535.0;

                        double f1 = 0.04 + rand1 * 0.06,  a1 = 4.0  + rand2 * 15.0;
                        double f2 = 0.15 + rand3 * 0.1,   a2 = 1.0  + rand4 * 5.0;
                        double px1 = rand2*100.0, pz1 = rand3*100.0;
                        double px2 = rand4*100.0, pz2 = rand1*100.0;

                        double tNoise = a1 * Math.sin((srcGx+px1)*f1) * Math.cos((gz+pz1)*f1)
                                      + a2 * Math.sin((srcGx+px2)*f2) * Math.cos((gz+pz2)*f2);

                        int archetype = (int)(rand1 * 5.0);
                        if      (archetype == 0) { tNoise *= 0.3; } else if (archetype == 1) { tNoise = tNoise * 2.5 + 5.0; } else if (archetype == 2) { tNoise = -Math.abs(tNoise) * 2.0; } else if (archetype == 3) { tNoise *= 1.2; } else {
                            double f3 = 0.4 + rand1*0.2, a3 = 3.0 + rand2*3.0;
                            tNoise += a3 * Math.sin((srcGx+px1)*f3) * Math.cos((gz+pz1)*f3);
                        }

                        double terrainHeight = pillarTop + tNoise;
                        int patternZ = Math.floorMod(czDecay, 3);
                        if (patternZ == 2) {
                            int localZ = gz - czDecay * 16;
                            terrainHeight -= (15 - localZ) * 2.5;
                        }
                        fallbackSurfY = (int) terrainHeight;

                        int biomeIdx = (int) (Math.abs(hd) % 20);
                        if (biomeIdx == 8)                         { topBlock = Blocks.SAND.getDefaultState();      fillBlock = Blocks.SANDSTONE.getDefaultState(); } else if (biomeIdx == 9 || biomeIdx == 19)  { topBlock = Blocks.RED_SAND.getDefaultState(); fillBlock = Blocks.TERRACOTTA.getDefaultState(); } else if (biomeIdx == 5 || biomeIdx == 6)   { topBlock = Blocks.SNOW_BLOCK.getDefaultState(); } else if (biomeIdx == 17)                   { topBlock = Blocks.MYCELIUM.getDefaultState(); }
                    }

                    for (int y = botY; y <= topY; y++) {
                        pos.set(x, y, z);

                        BlockState srcBs;
                        if (cache != null) {
                            int idx = x | (z << 4) | ((y - botY) << 8);
                            srcBs = cache[idx];
                        } else {
                            if (y <= fallbackSurfY) {
                                if (y == fallbackSurfY) {
                                    srcBs = topBlock;
                                } else if (y >= fallbackSurfY - 4) {
                                    srcBs = fillBlock;
                                } else {
                                    srcBs = Blocks.STONE.getDefaultState();
                                }
                            } else {
                                srcBs = Blocks.AIR.getDefaultState();
                            }
                        }

                        if (srcBs == null) {
                            srcBs = Blocks.AIR.getDefaultState();
                        }

                        if (srcBs.isOf(Blocks.LAVA)) {
                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                            continue;
                        }

                        if (srcBs.isAir()) {
                            if (!chunk.getBlockState(pos).isAir()) {
                                chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                            }
                            continue;
                        }

                        // Distance to the nearest grid node
                        int modX = Math.floorMod(gx, cellSize);
                        int modZ = Math.floorMod(gz, cellSize);
                        int modY = Math.floorMod(y,  cellSize);
                        int distX = Math.min(modX, cellSize - modX);
                        int distZ = Math.min(modZ, cellSize - modZ);
                        int distY = Math.min(modY, cellSize - modY);
                        int chebDist = Math.max(distX, Math.max(distY, distZ));

                        double survivalProb = Math.max(0.0, 1.0 - chebDist * steepness);

                        // Per-block hash so it doesn't look striped
                        long bh = (long) gx * 73856093L ^ (long) y * 19349663L ^ (long) gz * 83492791L;
                        bh ^= bh >>> 16; bh *= 0x85ebca6bL;
                        bh ^= bh >>> 13; bh *= 0xc2b2ae35L;
                        bh ^= bh >>> 16;
                        double rand = (double)(bh & 0x7FFF_FFFFL) / (double)0x7FFF_FFFFL;

                        if (rand >= survivalProb) {
                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                        } else {
                            chunk.setBlockState(pos, srcBs, 0);
                        }
                    }
                }
            }
        }

        // Repeating Farlands: fill in what the carvers removed
        if (startX >= 12_580_000 && startX < 12_600_000) {
            BlockPos.Mutable pos = new BlockPos.Mutable();
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int gz = startZ + z;
                    boolean inValley = Math.abs(gz) < 64;
                    int surfY = inValley ? 246 : 256;
                    for (int y = botY; y <= surfY; y++) {
                        pos.set(x, y, z);
                        if (chunk.getBlockState(pos).isAir()) {
                            BlockState fill;
                            if (y < surfY - 3)  fill = Blocks.STONE.getDefaultState();
                            else if (y < surfY) fill = Blocks.DIRT.getDefaultState();
                            else                fill = Blocks.GRASS_BLOCK.getDefaultState();
                            chunk.setBlockState(pos, fill, 0);
                        }
                    }
                    // Carvers can leave floating stone above the surface
                    for (int y = surfY + 1; y <= topY; y++) {
                        pos.set(x, y, z);
                        BlockState bs = chunk.getBlockState(pos);
                        if (!bs.isAir() && !bs.isOf(Blocks.BIRCH_LEAVES)
                                       && !bs.isOf(Blocks.CHERRY_LEAVES)
                                       && !bs.isOf(Blocks.DARK_OAK_LEAVES)
                                       && !bs.isOf(Blocks.OAK_LEAVES)
                                       && !bs.isOf(Blocks.SPRUCE_LEAVES)
                                       && !bs.isOf(Blocks.BIRCH_LOG)
                                       && !bs.isOf(Blocks.CHERRY_LOG)
                                       && !bs.isOf(Blocks.DARK_OAK_LOG)
                                       && !bs.isOf(Blocks.OAK_LOG)
                                       && !bs.isOf(Blocks.SPRUCE_LOG)
                                       && !bs.isOf(Blocks.SNOW)) {
                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                        }
                    }
                }
            }
        }

        // Great Sea cleanup
        if (startX < GreatSeaTerrain.BEACH_START + 500 && startX >= GreatSeaTerrain.FAR_BEACH_END - 500) {
            BlockPos.Mutable pos = new BlockPos.Mutable();
            for (int x = 0; x < 16; x++) {
                int gx = startX + x;
                for (int z = 0; z < 16; z++) {
                    int gz = startZ + z;
                    boolean inXDonut = gx >= GreatSeaTerrain.FAR_BEACH_END && gx <= GreatSeaTerrain.BEACH_START;
                    boolean inZDonut = gz >= GreatSeaTerrain.NORTH_BEACH_INLAND && gz <= GreatSeaTerrain.SOUTH_BEACH_INLAND;
                    if (!inXDonut || !inZDonut) continue;

                    boolean inOcean = gx < GreatSeaTerrain.OCEAN_X_MAX && gx > GreatSeaTerrain.OCEAN_X_MIN
                                   && gz > GreatSeaTerrain.OCEAN_Z_MIN && gz < GreatSeaTerrain.OCEAN_Z_MAX;
                    boolean inXBeach = inZDonut && (gx >= GreatSeaTerrain.OCEAN_X_MAX || gx <= GreatSeaTerrain.OCEAN_X_MIN);
                    boolean inZBeach = inXDonut && (gz <= GreatSeaTerrain.OCEAN_Z_MIN || gz >= GreatSeaTerrain.OCEAN_Z_MAX);
                    boolean onBeach  = inXBeach || inZBeach;

                    // Water between the beach peaks
                    boolean betweenPeaks = gx <= GreatSeaTerrain.PEAK_X && gx >= GreatSeaTerrain.FAR_BEACH_PEAK_X
                                       && gz > GreatSeaTerrain.OCEAN_Z_MIN && gz < GreatSeaTerrain.OCEAN_Z_MAX;
                    // Same for north and south
                    boolean betweenNSPeaks = gz >= GreatSeaTerrain.OCEAN_Z_MIN - GreatSeaTerrain.DOWN_SLOPE_W && gz <= GreatSeaTerrain.OCEAN_Z_MAX + GreatSeaTerrain.DOWN_SLOPE_W
                                         && gx < GreatSeaTerrain.OCEAN_X_MAX && gx > GreatSeaTerrain.OCEAN_X_MIN;
                    boolean shouldFillWater = (betweenPeaks || betweenNSPeaks) && (inOcean || inZBeach || inXBeach);

                    if (shouldFillWater) {
                        for (int y = botY; y <= 125; y++) {
                            pos.set(x, y, z);
                            BlockState bs = chunk.getBlockState(pos);
                            // Remove glow lichen, geodes, spawners and so on
                            if (bs.isOf(Blocks.GLOW_LICHEN)
                                    || bs.isOf(Blocks.SCULK)
                                    || bs.isOf(Blocks.SCULK_VEIN)
                                    || bs.isOf(Blocks.DRIPSTONE_BLOCK)
                                    || bs.isOf(Blocks.POINTED_DRIPSTONE)
                                    || bs.isOf(Blocks.CAVE_VINES)
                                    || bs.isOf(Blocks.CAVE_VINES_PLANT)
                                    || bs.isOf(Blocks.SPORE_BLOSSOM)
                                    || bs.isOf(Blocks.AMETHYST_CLUSTER)
                                    || bs.isOf(Blocks.SMALL_AMETHYST_BUD)
                                    || bs.isOf(Blocks.MEDIUM_AMETHYST_BUD)
                                    || bs.isOf(Blocks.LARGE_AMETHYST_BUD)
                                    || bs.isOf(Blocks.BUDDING_AMETHYST)
                                    || bs.isOf(Blocks.AMETHYST_BLOCK)
                                    || bs.isOf(Blocks.CALCITE)
                                    || bs.isOf(Blocks.SMOOTH_BASALT)
                                    || bs.isOf(Blocks.SPAWNER)
                                    || bs.isOf(Blocks.BIG_DRIPLEAF)
                                    || bs.isOf(Blocks.SMALL_DRIPLEAF)) {
                                chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                bs = Blocks.AIR.getDefaultState();
                            }
                            if (bs.isAir() || bs.isOf(Blocks.LAVA)) {
                                chunk.setBlockState(pos, Blocks.WATER.getDefaultState(), 0);
                            }
                        }
                    }

                    // Cave decorations at every height, ocean and beach. Glow lichen isn't a PlantBlock, so the
                    // check below misses it
                    for (int y = botY; y <= topY; y++) {
                        pos.set(x, y, z);
                        BlockState bs = chunk.getBlockState(pos);
                        if (bs.isOf(Blocks.GLOW_LICHEN)
                                || bs.isOf(Blocks.SCULK)
                                || bs.isOf(Blocks.SCULK_VEIN)
                                || bs.isOf(Blocks.DRIPSTONE_BLOCK)
                                || bs.isOf(Blocks.POINTED_DRIPSTONE)
                                || bs.isOf(Blocks.CAVE_VINES)
                                || bs.isOf(Blocks.CAVE_VINES_PLANT)
                                || bs.isOf(Blocks.SPORE_BLOSSOM)
                                || bs.isOf(Blocks.AMETHYST_CLUSTER)
                                || bs.isOf(Blocks.SMALL_AMETHYST_BUD)
                                || bs.isOf(Blocks.MEDIUM_AMETHYST_BUD)
                                || bs.isOf(Blocks.LARGE_AMETHYST_BUD)
                                || bs.isOf(Blocks.BUDDING_AMETHYST)
                                || bs.isOf(Blocks.AMETHYST_BLOCK)
                                || bs.isOf(Blocks.CALCITE)
                                || bs.isOf(Blocks.SMOOTH_BASALT)
                                || bs.isOf(Blocks.SPAWNER)
                                || bs.isOf(Blocks.BIG_DRIPLEAF)
                                || bs.isOf(Blocks.SMALL_DRIPLEAF)) {
                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                        }
                    }

                    // Beach surface
                    if (onBeach) {
                        boolean hitSurface = false;
                        for (int y = 160; y >= botY; y--) {
                            pos.set(x, y, z);
                            BlockState bs = chunk.getBlockState(pos);

                            boolean isUnderwater = shouldFillWater && y <= 125;
                            BlockState emptyState = isUnderwater
                                ? Blocks.WATER.getDefaultState()
                                : Blocks.AIR.getDefaultState();

                            if (bs.getBlock() instanceof PlantBlock || bs.isOf(Blocks.CACTUS) || bs.isOf(Blocks.SUGAR_CANE)) {
                                if (bs.isOf(Blocks.DEAD_BUSH)) {
                                    boolean isOceanSide = shouldFillWater;
                                    if (isOceanSide || Math.random() > 0.15) {
                                        chunk.setBlockState(pos, emptyState, 0);
                                    }
                                } else {
                                    chunk.setBlockState(pos, emptyState, 0);
                                }
                                continue;
                            }

                            if (bs.isOf(Blocks.GRASS_BLOCK) || bs.isOf(Blocks.DIRT) || bs.isOf(Blocks.GRAVEL)) {
                                chunk.setBlockState(pos, Blocks.SAND.getDefaultState(), 0);
                            }

                            if (!bs.isAir() && !bs.isOf(Blocks.WATER) && !(bs.getBlock() instanceof PlantBlock)) {
                                hitSurface = true;
                            }

                            if (hitSurface && (bs.isAir() || bs.isOf(Blocks.LAVA) || bs.isOf(Blocks.WATER))) {
                                chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                            }
                        }
                    }
                }
            }
        }

        // Clear out leftovers past 12.55M
        if (Math.max(Math.abs(startX), Math.abs(startZ)) >= 12_550_000) {
            BlockPos.Mutable pos = new BlockPos.Mutable();
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int gx = startX + x;
                    int gz = startZ + z;

                    if (Math.max(Math.abs(gx), Math.abs(gz)) < 12_550_821) continue;
                    if (gx >= 12_801_940 && gx < 12_802_100) continue; // ocean
                    if (FloatingFarlands.contains(gx)) continue; // vanilla terrain

                    for (int y = botY; y <= topY; y++) {
                        pos.set(x, y, z);
                        BlockState bs = chunk.getBlockState(pos);

                        // No water or lava outside the ocean
                        if (bs.isOf(Blocks.WATER) || bs.isOf(Blocks.LAVA)) {
                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                            bs = Blocks.AIR.getDefaultState();
                        }
                        if (bs.isOf(Blocks.GLOW_LICHEN)
                                || bs.isOf(Blocks.SCULK)
                                || bs.isOf(Blocks.SCULK_VEIN)
                                || bs.isOf(Blocks.DRIPSTONE_BLOCK)
                                || bs.isOf(Blocks.POINTED_DRIPSTONE)
                                || bs.isOf(Blocks.CAVE_VINES)
                                || bs.isOf(Blocks.CAVE_VINES_PLANT)
                                || bs.isOf(Blocks.SPORE_BLOSSOM)
                                || bs.isOf(Blocks.AMETHYST_CLUSTER)
                                || bs.isOf(Blocks.SMALL_AMETHYST_BUD)
                                || bs.isOf(Blocks.MEDIUM_AMETHYST_BUD)
                                || bs.isOf(Blocks.LARGE_AMETHYST_BUD)
                                || bs.isOf(Blocks.BUDDING_AMETHYST)
                                || bs.isOf(Blocks.AMETHYST_BLOCK)
                                || bs.isOf(Blocks.CALCITE)
                                || bs.isOf(Blocks.SMOOTH_BASALT)
                                || bs.isOf(Blocks.SPAWNER)
                                || bs.isOf(Blocks.BIG_DRIPLEAF)
                                || bs.isOf(Blocks.SMALL_DRIPLEAF)) {
                            chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                        }
                    }
                }
            }
        }

        // Cherry Farlands: stone instead of dirt on the cliff walls
        if (startX >= 12_600_000 && startX < 12_630_000) {
            BlockPos.Mutable pos = new BlockPos.Mutable();
            BlockPos.Mutable nPos = new BlockPos.Mutable();

            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = botY; y <= topY; y++) {
                        pos.set(x, y, z);
                        BlockState bs = chunk.getBlockState(pos);

                        if (bs.isOf(Blocks.DIRT) || bs.isOf(Blocks.GRASS_BLOCK)) {
                            boolean isExposed = false;

                            if (x > 0) { nPos.set(x - 1, y, z); if (chunk.getBlockState(nPos).isAir()) isExposed = true; } else { isExposed = true; }

                            if (!isExposed && x < 15) { nPos.set(x + 1, y, z); if (chunk.getBlockState(nPos).isAir()) isExposed = true; } else if (x == 15) isExposed = true;

                            if (!isExposed && z > 0) { nPos.set(x, y, z - 1); if (chunk.getBlockState(nPos).isAir()) isExposed = true; } else if (z == 0) isExposed = true;

                            if (!isExposed && z < 15) { nPos.set(x, y, z + 1); if (chunk.getBlockState(nPos).isAir()) isExposed = true; } else if (z == 15) isExposed = true;

                            if (isExposed) {
                                chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                            }
                        }
                    }
                }
            }
        }
    }

    private static BlockState unstableGen$getRainbowTreeBlock(int gx, int y, int gz, int topY) {
        int cellX = Math.floorDiv(gx, 13);
        int cellZ = Math.floorDiv(gz, 13);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;

                long cellSeed = (long) cx * 73856093L ^ (long) cz * 19349663L ^ 5555L;
                Random rand = new Random(cellSeed);

                if (rand.nextDouble() < 0.95) {
                    int tcX = cx * 13 + 2 + rand.nextInt(9);
                    int tcZ = cz * 13 + 2 + rand.nextInt(9);
                    int tcY = (int) Math.round(unstableGen$getRainbowHeight(tcX, tcZ));

                    int treeType = rand.nextInt(7);
                    int variant = (treeType == 2) ? rand.nextInt(2) : rand.nextInt(3);

                    int H = 22 + rand.nextInt(10);
                    if (treeType == 0) H = (variant == 0) ? 15 + rand.nextInt(5) : 24 + rand.nextInt(8); // Dark Oak
                    if (treeType == 1) H = (variant == 1) ? 35 + rand.nextInt(10) : 25 + rand.nextInt(8); // Pale Oak
                    if (treeType == 2) H = 25 + rand.nextInt(10); // Birch
                    if (treeType == 3) H = (variant == 2) ? 15 + rand.nextInt(5) : 20 + rand.nextInt(8); // Cherry
                    if (treeType == 4) H = (variant == 2) ? 35 + rand.nextInt(15) : 30 + rand.nextInt(15); // Spruce
                    if (treeType == 5) H = (variant == 2) ? 45 + rand.nextInt(10) : 32 + rand.nextInt(12); // Jungle
                    if (treeType == 6) H = (variant == 1) ? 28 + rand.nextInt(10) : 20 + rand.nextInt(8); // Acacia

                    if (y < tcY - 5 || y > tcY + H + 20) continue;

                    long treeSeed = (long) tcX * 31298711L ^ (long) tcZ * 116129781L ^ cellSeed;
                    Random tr = new Random(treeSeed);

                    long leafHash = (long) gx * 19349663L ^ (long) y * 83492791L ^ (long) gz * 73856093L;
                    double leafNoise = (double) (Math.abs(leafHash) % 100) / 100.0;

                    BlockState state = unstableGen$getDetailedBlock(tr, treeType, variant, tcX, tcY, tcZ, H, gx, y, gz, leafNoise, treeSeed);
                    if (state != null) {
                        return state;
                    }
                }
            }
        }
        return null;
    }

    private static int unstableGen$getTreeCenters(
        int treeType, int variant, int tcX, int tcY, int tcZ, int H, int targetY, Random tr,
        double[] outX, double[] outZ, double[] outRad
    ) {
        // Keep trunks below the leaves. Spruce has a thin tip so it stops 10 blocks lower
        int capOffset = (treeType == 4) ? 10 : 3;
        if (targetY > tcY + H - capOffset) {
            return 0;
        }
        int count = 0;

        if (treeType == 0) { // Dark Oak
            if (variant == 1) { // ring, 4 trunks curving outward
                for (int b = 0; b < 4; b++) {
                    double angle = (b * Math.PI / 2.0);
                    double spread = (double)(targetY - tcY) * 0.25;
                    if (spread < 0) spread = 0;
                    outX[count] = tcX + Math.cos(angle) * spread;
                    outZ[count] = tcZ + Math.sin(angle) * spread;
                    outRad[count] = 0.32;
                    count++;
                }
            } else if (variant == 0) { // mushroom
                outX[count] = tcX;
                outZ[count] = tcZ;
                outRad[count] = 0.4;
                count++;
            } else { // one trunk, 6 branches
                int splitY = tcY + 8;
                if (targetY <= splitY) {
                    outX[count] = tcX;
                    outZ[count] = tcZ;
                    outRad[count] = 0.4;
                    count++;
                } else {
                    for (int b = 0; b < 6; b++) {
                        double angle = (b * Math.PI / 3.0) + (tr.nextDouble() * 0.2);
                        double bHeight = H - 8;
                        double spreadMax = bHeight * 0.8;
                        double progress = (double)(targetY - splitY) / (H - 8);
                        if (progress > 1.0) progress = 1.0;
                        if (progress >= 0.0) {
                            outX[count] = tcX + Math.cos(angle) * spreadMax * progress;
                            outZ[count] = tcZ + Math.sin(angle) * spreadMax * progress;
                            outRad[count] = 0.22;
                            count++;
                        }
                    }
                }
            }
        } else if (treeType == 1) { // Pale Oak
            double progress = (double)(targetY - tcY) / H;
            double curveOffset = Math.sin(progress * Math.PI) * 2.5;
            double slantX = (variant == 0 ? -3.0 : (variant == 2 ? 3.0 : 1.5));
            double slantZ = (variant == 0 ? 3.0 : (variant == 2 ? -3.0 : -1.5));
            outX[count] = tcX + progress * slantX + curveOffset;
            outZ[count] = tcZ + progress * slantZ - curveOffset;
            outRad[count] = 0.32;
            count++;
        } else if (treeType == 2) { // Birch
            int numBoughs = (variant == 1 ? 2 : (variant == 0 ? 6 : 4));
            double spreadMax = H * (variant == 1 ? 0.8 : 0.5);
            for (int b = 0; b < numBoughs; b++) {
                double angle = (b * Math.PI * 2.0 / numBoughs) + (tr.nextDouble() * 0.1);
                if (variant == 2) { // spiral
                    double progress = (double)(targetY - tcY) / H;
                    double spiralAngle = angle + (double)(targetY - tcY) * 0.06;
                    double spiralSpread = Math.pow(progress, 1.2) * spreadMax;
                    outX[count] = tcX + Math.cos(spiralAngle) * spiralSpread;
                    outZ[count] = tcZ + Math.sin(spiralAngle) * spiralSpread;
                    outRad[count] = 0.32;
                    count++;
                } else {
                    double progress = (double)(targetY - tcY) / H;
                    if (progress >= 0.0) {
                        outX[count] = tcX + Math.cos(angle) * spreadMax * Math.pow(progress, 0.7);
                        outZ[count] = tcZ + Math.sin(angle) * spreadMax * Math.pow(progress, 0.7);
                        outRad[count] = 0.3 * (1.0 - progress * 0.5);
                        count++;
                    }
                }
            }
        } else if (treeType == 3) { // Cherry
            // One trunk that splits into 2 or 3
            int splitY = tcY + H / 3;
            double progress = (double)(targetY - tcY) / H;
            double bendMax = (variant == 2 ? 8.0 : 4.0);
            double slantX = (tr.nextBoolean() ? 1.0 : -1.0);
            double slantZ = (tr.nextBoolean() ? 1.0 : -1.0);

            double progressSplit = (double)(splitY - tcY) / H;
            double splitX = tcX + Math.sin(progressSplit * 2.0 * Math.PI) * bendMax * 0.5 * slantX;
            double splitZ = tcZ + (1.0 - Math.cos(progressSplit * 1.5 * Math.PI)) * bendMax * 0.5 * slantZ;

            if (targetY <= splitY) {
                outX[count] = tcX + Math.sin(progress * 2.0 * Math.PI) * bendMax * 0.5 * slantX;
                outZ[count] = tcZ + (1.0 - Math.cos(progress * 1.5 * Math.PI)) * bendMax * 0.5 * slantZ;
                outRad[count] = 0.35;
                count++;
            } else {
                int numBranches = (variant == 1 ? 2 : 1);
                double progressAbove = (double)(targetY - splitY) / (H - splitY);
                for (int b = 0; b < numBranches; b++) {
                    double mul = (b == 1 ? -1.0 : 1.0);
                    outX[count] = splitX + Math.sin(progressAbove * 0.5 * Math.PI) * bendMax * 0.8 * slantX * mul;
                    outZ[count] = splitZ + progressAbove * bendMax * 0.8 * slantZ * mul;
                    outRad[count] = 0.26;
                    count++;
                }
            }
        } else if (treeType == 4) { // Spruce
            int numSpires = (variant == 2 ? 2 : 1);
            for (int s = 0; s < numSpires; s++) {
                int btcX = tcX + (s == 1 ? 4 : 0);
                int btcZ = tcZ + (s == 1 ? 4 : 0);
                double progress = (double)(targetY - tcY) / H;
                double slantX = (variant == 1 ? 4.0 : 0.0);
                double slantZ = (variant == 1 ? 4.0 : 0.0);
                outX[count] = btcX + slantX * progress;
                outZ[count] = btcZ + slantZ * progress;
                outRad[count] = (targetY >= tcY + H - 6) ? 0.22 : 0.35;
                count++;
            }
        } else if (treeType == 5) { // Jungle
            if (variant == 2) { // arc
                double progress = (double)(targetY - tcY) / H;
                outX[count] = tcX + Math.cos(progress * Math.PI) * 6.0;
                outZ[count] = tcZ;
                outRad[count] = 0.35;
                count++;
            } else {
                int numCanopies = (variant == 1 ? 3 : 1);
                for (int c = 0; c < numCanopies; c++) {
                    double cx = tcX + (variant == 1 ? (c==0?0:(c==1?5:-5)) : 0);
                    double cz = tcZ + (variant == 1 ? (c==0?-5:(c==1?3:3)) : 0);
                    outX[count] = cx;
                    outZ[count] = cz;
                    outRad[count] = 0.35;
                    count++;
                }
            }
        } else if (treeType == 6) { // Acacia
            int splitY = tcY + H / 3;
            if (targetY <= splitY) {
                outX[count] = tcX;
                outZ[count] = tcZ;
                outRad[count] = 0.32;
                count++;
            } else {
                for (int b = 0; b < 3; b++) {
                    int bTopY = tcY + H - (b * 3);
                    if (targetY <= bTopY) {
                        double angle = (variant == 2) ? 0.5 + (tr.nextDouble() * 0.3) : (b * (Math.PI * 2.0 / 3.0) + (tr.nextDouble() * 0.2));
                        double spreadMax = 8.0 + tr.nextDouble() * 2.0;
                        if (variant == 1) {
                            angle = (b % 2 == 0) ? 0 : Math.PI;
                            spreadMax = 5.0;
                        }
                        double progress = (double)(targetY - splitY) / (bTopY - splitY);
                        if (progress > 1.0) progress = 1.0;
                        outX[count] = tcX + Math.cos(angle) * spreadMax * progress;
                        outZ[count] = tcZ + Math.sin(angle) * spreadMax * progress;
                        outRad[count] = 0.22;
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private static boolean unstableGen$isLeafBlock(
        int treeType, int variant, int tcX, int tcY, int tcZ, int H, int gx, int y, int gz,
        double leafNoise, long treeSeed
    ) {
        Random tr = new Random(treeSeed);

        if (treeType == 0) { // Dark Oak
            if (variant == 1) { // ring
                for (int b = 0; b < 4; b++) {
                    double angle = (b * Math.PI / 2.0);
                    double spread = (double)(H) * 0.25;
                    int endX = tcX + (int) Math.round(Math.cos(angle) * spread);
                    int endZ = tcZ + (int) Math.round(Math.sin(angle) * spread);
                    if (y >= tcY + H - 2 && y <= tcY + H + 2) {
                        double cdx = gx - endX;
                        double cdz = gz - endZ;
                        if (cdx*cdx + cdz*cdz <= 25.0 + leafNoise * 10.0) return true;
                    }
                }
            } else if (variant == 0) { // mushroom
                if (y >= tcY + H && y <= tcY + H + 2) {
                    double cdx = gx - tcX;
                    double cdz = gz - tcZ;
                    if (cdx*cdx + cdz*cdz <= 100.0 + leafNoise * 20.0) return true;
                }
            } else {
                int splitY = tcY + 8;
                for (int b = 0; b < 6; b++) {
                    double angle = (b * Math.PI / 3.0) + (tr.nextDouble() * 0.5);
                    double bHeight = H - 8;
                    double spreadMax = bHeight * 0.8;
                    int endX = tcX + (int) Math.round(Math.cos(angle) * spreadMax);
                    int endZ = tcZ + (int) Math.round(Math.sin(angle) * spreadMax);
                    int endY = tcY + H;

                    if (y >= endY - 2 && y <= endY + 4) {
                        double cdx = gx - endX;
                        double cdy = y - endY;
                        double cdz = gz - endZ;
                        if (cdx*cdx + cdy*cdy*1.5 + cdz*cdz <= 35.0 + leafNoise*10.0) return true;
                    }
                }
                if (y >= tcY + H - 2 && y <= tcY + H + 6) {
                    double cdx = gx - tcX;
                    double cdz = gz - tcZ;
                    double cdy = y - (tcY + H);
                    if (cdx*cdx + cdy*cdy*2.0 + cdz*cdz <= 50.0 + leafNoise*15.0) return true;
                }
            }
        } else if (treeType == 1) { // Pale Oak
            double progress = (double)(H - 3) / H;
            double curveOffset = Math.sin(progress * Math.PI) * 2.5;
            double slantX = (variant == 0 ? -3.0 : (variant == 2 ? 3.0 : 1.5));
            double slantZ = (variant == 0 ? 3.0 : (variant == 2 ? -3.0 : -1.5));
            int endX = (int) Math.round(tcX + progress * slantX + curveOffset);
            int endZ = (int) Math.round(tcZ + progress * slantZ - curveOffset);

            if (y >= tcY + H - 3 && y <= tcY + H + 4) {
                double cdx = gx - endX;
                double cdy = y - (tcY + H);
                double cdz = gz - endZ;
                if (cdx*cdx + cdy*cdy*1.5 + cdz*cdz <= 35.0 + leafNoise * 15.0) return true;
            }
        } else if (treeType == 2) { // Birch
            int numBoughs = (variant == 1 ? 2 : (variant == 0 ? 6 : 4));
            double spreadMax = H * (variant == 1 ? 0.8 : 0.5);
            for (int b = 0; b < numBoughs; b++) {
                double angle = (b * Math.PI * 2.0 / numBoughs) + (tr.nextDouble() * 0.3);
                int endX = tcX + (int) Math.round(Math.cos(angle) * spreadMax);
                int endZ = tcZ + (int) Math.round(Math.sin(angle) * spreadMax);

                if (variant == 2) { // spiral
                    double spiralAngle = angle + (double)(H) * 0.2;
                    double spiralSpread = spreadMax;
                    endX = tcX + (int) Math.round(Math.cos(spiralAngle) * spiralSpread);
                    endZ = tcZ + (int) Math.round(Math.sin(spiralAngle) * spiralSpread);
                }

                if (y >= tcY + H - 2 && y <= tcY + H + 4) {
                    double cdx = gx - endX;
                    double cdy = y - (tcY + H);
                    double cdz = gz - endZ;
                    if (cdx*cdx + cdy*cdy*2.0 + cdz*cdz <= 20.0 + leafNoise * 8.0) return true;
                }

                if (variant != 2) {
                    for (int py = tcY + H/3; py <= tcY + H - 4; py += 5) {
                        long plateHash = (long) py * 1337L ^ (long) tcX * 73L ^ (long) b * 91L;
                        Random pr = new Random(plateHash);
                        if (pr.nextDouble() < 0.8) {
                            double pProg = (double)(py - tcY) / H;
                            int px = tcX + (int) Math.round(Math.cos(angle) * spreadMax * Math.pow(pProg, 0.7));
                            int pz = tcZ + (int) Math.round(Math.sin(angle) * spreadMax * Math.pow(pProg, 0.7));

                            if (y >= py - 1 && y <= py + 1) {
                                double pdx = gx - px;
                                double pdy = y - py;
                                double pdz = gz - pz;
                                if (pdx*pdx + pdy*pdy*3.0 + pdz*pdz <= 15.0 + pr.nextDouble() * 10.0) return true;
                            }
                        }
                    }
                }
            }
        } else if (treeType == 3) { // Cherry
            if (y >= tcY + H/3 && y <= tcY + H + 4) {
                double[] activeX = new double[12];
                double[] activeZ = new double[12];
                double[] activeRad = new double[12];
                int checkY = Math.min(y, tcY + H - 3);
                int numCenters = unstableGen$getTreeCenters(treeType, variant, tcX, tcY, tcZ, H, checkY, new Random(treeSeed), activeX, activeZ, activeRad);
                for (int i = 0; i < numCenters; i++) {
                    double dx = gx - activeX[i];
                    double dz = gz - activeZ[i];
                    double leafRadius = 4.2 + leafNoise * 3.0;
                    if (dx*dx + dz*dz <= leafRadius * leafRadius) return true;
                }
            }
        } else if (treeType == 4) { // Spruce
            int numSpires = (variant == 2 ? 2 : 1);
            for (int s = 0; s < numSpires; s++) {
                int btcX = tcX + (s == 1 ? 4 : 0);
                int btcZ = tcZ + (s == 1 ? 4 : 0);
                int slantX = (variant == 1 ? 4 : 0);
                int slantZ = (variant == 1 ? 4 : 0);
                int canopyStart = tcY + H / 3;
                int canopyTop = tcY + H + 4;

                if (y >= canopyStart && y <= canopyTop) {
                    double progressC = (double)(y - canopyStart) / (canopyTop - canopyStart);
                    double progressT = (double)(y - tcY) / H;
                    int curX = btcX + (int) Math.round(slantX * progressT);
                    int curZ = btcZ + (int) Math.round(slantZ * progressT);

                    double radius = 8.5 * (1.0 - progressC);
                    double layerMod = Math.abs(Math.sin((y - tcY) * 1.5)) * 1.5;
                    radius -= layerMod;
                    if (radius < 0.5) radius = 0.5;

                    double cdx = gx - (curX + 0.5);
                    double cdz = gz - (curZ + 0.5);
                    if (cdx * cdx + cdz * cdz <= radius * radius) return true;
                }
            }
        } else if (treeType == 5) { // Jungle
            if (variant == 2) { // arc
                int curX = tcX - 10;
                if (y >= tcY + H - 2 && y <= tcY + H + 4) {
                    double cdx = gx - curX;
                    double cdy = y - (tcY + H);
                    double cdz = gz - tcZ;
                    if (cdx*cdx + cdy*cdy*2.0 + cdz*cdz <= 60.0 + leafNoise * 20.0) return true;
                }
            } else {
                int numCanopies = (variant == 1 ? 3 : 1);
                for (int c = 0; c < numCanopies; c++) {
                    int canopyX = tcX + (variant == 1 ? (c==0?0:(c==1?5:-5)) : 0);
                    int canopyZ = tcZ + (variant == 1 ? (c==0?-5:(c==1?3:3)) : 0);
                    if (y >= tcY + H && y <= tcY + H + 8) {
                        double cdx = gx - canopyX;
                        double cdy = y - (tcY + H);
                        double cdz = gz - canopyZ;
                        if (cdx*cdx + cdy*cdy*2.0 + cdz*cdz <= 60.0 + leafNoise * 20.0) return true;
                    }
                }
            }
        } else if (treeType == 6) { // Acacia
            int splitY = tcY + H / 3;
            for (int b = 0; b < 3; b++) {
                int bTopY = tcY + H - (b * 3);
                double angle = (variant == 2) ? 0.5 + (tr.nextDouble() * 0.3) : (b * (Math.PI * 2.0 / 3.0) + (tr.nextDouble() * 0.2));
                double spreadMax = 8.0 + tr.nextDouble() * 2.0;
                if (variant == 1) {
                    angle = (b % 2 == 0) ? 0 : Math.PI;
                    spreadMax = 5.0;
                }
                int bEndX = tcX + (int) Math.round(Math.cos(angle) * spreadMax);
                int bEndZ = tcZ + (int) Math.round(Math.sin(angle) * spreadMax);

                if (y >= bTopY - 1 && y <= bTopY + 1) {
                    double cdx = gx - bEndX;
                    double cdz = gz - bEndZ;
                    if (cdx*cdx + cdz*cdz <= 25.0 + leafNoise * 10.0) return true;
                }
            }
        }
        return false;
    }

    private static BlockState unstableGen$getDetailedBlock(
        Random tr, int treeType, int variant, int tcX, int tcY, int tcZ, int H,
        int gx, int y, int gz, double leafNoise, long treeSeed
    ) {
        Random lr = new Random(treeSeed ^ (long) gx * 31298711L ^ (long) y * 999983L ^ (long) gz * 116129781L);

        boolean isLeaf = unstableGen$isLeafBlock(treeType, variant, tcX, tcY, tcZ, H, gx, y, gz, leafNoise, treeSeed);

        double[] activeX = new double[12];
        double[] activeZ = new double[12];
        double[] activeRad = new double[12];
        int numCenters = unstableGen$getTreeCenters(treeType, variant, tcX, tcY, tcZ, H, y, new Random(treeSeed), activeX, activeZ, activeRad);

        boolean inTrunkCore = false;
        boolean inTrunkShell = false;
        boolean inTrunkOuter = false;
        double closestDx = 0;
        double closestDz = 0;

        for (int i = 0; i < numCenters; i++) {
            double dx = gx - activeX[i];
            double dz = gz - activeZ[i];
            double distSq = dx*dx + dz*dz;
            double rad = activeRad[i];

            if (distSq <= rad * rad) {
                inTrunkCore = true;
                closestDx = dx;
                closestDz = dz;
            } else if (distSq <= (rad + 0.6) * (rad + 0.6)) {
                inTrunkShell = true;
                closestDx = dx;
                closestDz = dz;
            } else if (distSq <= (rad + 1.2) * (rad + 1.2)) {
                inTrunkOuter = true;
                closestDx = dx;
                closestDz = dz;
            }
        }

        // Face away from the trunk
        Direction dir = Direction.NORTH;
        int dxInt = (int) Math.round(closestDx);
        int dzInt = (int) Math.round(closestDz);
        if (Math.abs(dxInt) > Math.abs(dzInt)) {
            dir = (dxInt > 0) ? Direction.EAST : Direction.WEST;
        } else {
            dir = (dzInt > 0) ? Direction.SOUTH : Direction.NORTH;
        }

        if (inTrunkCore) {
            // Trunk blocks
            double roll = lr.nextDouble();
            if (treeType == 0) { // Dark Oak
                if (roll < 0.60) return Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState();
                if (roll < 0.85) return Blocks.DARK_OAK_LOG.getDefaultState();
                return Blocks.DARK_OAK_WOOD.getDefaultState();
            } else if (treeType == 1) { // Pale Oak
                if (roll < 0.60) return Blocks.STRIPPED_PALE_OAK_LOG.getDefaultState();
                if (roll < 0.85) return Blocks.PALE_OAK_LOG.getDefaultState();
                return Blocks.PALE_OAK_WOOD.getDefaultState();
            } else if (treeType == 2) { // Birch
                if (roll < 0.60) return Blocks.STRIPPED_BIRCH_LOG.getDefaultState();
                if (roll < 0.85) return Blocks.BIRCH_LOG.getDefaultState();
                return Blocks.BIRCH_WOOD.getDefaultState();
            } else if (treeType == 3) { // Cherry
                if (roll < 0.60) return Blocks.STRIPPED_CHERRY_LOG.getDefaultState();
                if (roll < 0.85) return Blocks.CHERRY_LOG.getDefaultState();
                return Blocks.CHERRY_WOOD.getDefaultState();
            } else if (treeType == 4) { // Spruce
                if (roll < 0.60) return Blocks.STRIPPED_SPRUCE_LOG.getDefaultState();
                if (roll < 0.85) return Blocks.SPRUCE_LOG.getDefaultState();
                return Blocks.SPRUCE_WOOD.getDefaultState();
            } else if (treeType == 5) { // Jungle
                if (roll < 0.60) return Blocks.STRIPPED_JUNGLE_LOG.getDefaultState();
                if (roll < 0.85) return Blocks.JUNGLE_LOG.getDefaultState();
                return Blocks.JUNGLE_WOOD.getDefaultState();
            } else { // Acacia
                if (roll < 0.60) return Blocks.STRIPPED_ACACIA_LOG.getDefaultState();
                if (roll < 0.85) return Blocks.ACACIA_LOG.getDefaultState();
                return Blocks.ACACIA_WOOD.getDefaultState();
            }
        }

        if (inTrunkShell) {
            double roll = lr.nextDouble();
            if (treeType == 0) { // Dark Oak
                if (y <= tcY + 2) { // roots
                    if (roll < 0.15) return Blocks.DARK_OAK_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.25) return Blocks.MANGROVE_ROOTS.getDefaultState();
                    if (roll < 0.35) return Blocks.DARK_OAK_SLAB.getDefaultState();
                    if (roll < 0.45) return Blocks.MOSS_BLOCK.getDefaultState();
                    return (roll < 0.75) ? Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState() : Blocks.DARK_OAK_LOG.getDefaultState();
                } else {
                    if (roll < 0.04) return Blocks.DARK_OAK_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.08) return Blocks.DARK_OAK_SLAB.getDefaultState();
                    if (roll < 0.12) return Blocks.DARK_OAK_TRAPDOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.15) return Blocks.DARK_OAK_BUTTON.getDefaultState();
                    if (roll < 0.55) return Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState();
                    if (roll < 0.85) return Blocks.DARK_OAK_LOG.getDefaultState();
                    return Blocks.DARK_OAK_WOOD.getDefaultState();
                }
            } else if (treeType == 1) { // Pale Oak
                if (y <= tcY + 2) {
                    if (roll < 0.15) return Blocks.PALE_OAK_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.30) return Blocks.PALE_OAK_SLAB.getDefaultState();
                    return (roll < 0.70) ? Blocks.STRIPPED_PALE_OAK_LOG.getDefaultState() : Blocks.PALE_OAK_LOG.getDefaultState();
                } else {
                    if (roll < 0.04) return Blocks.PALE_OAK_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.08) return Blocks.PALE_OAK_SLAB.getDefaultState();
                    if (roll < 0.12) return Blocks.PALE_OAK_TRAPDOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.15) return Blocks.PALE_OAK_BUTTON.getDefaultState();
                    if (roll < 0.55) return Blocks.STRIPPED_PALE_OAK_LOG.getDefaultState();
                    if (roll < 0.85) return Blocks.PALE_OAK_LOG.getDefaultState();
                    return Blocks.PALE_OAK_WOOD.getDefaultState();
                }
            } else if (treeType == 2) { // Birch
                if (y <= tcY + 2) {
                    if (roll < 0.15) return Blocks.BIRCH_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.30) return Blocks.BIRCH_SLAB.getDefaultState();
                    return (roll < 0.70) ? Blocks.STRIPPED_BIRCH_LOG.getDefaultState() : Blocks.BIRCH_LOG.getDefaultState();
                } else {
                    if (roll < 0.04) return Blocks.BIRCH_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.08) return Blocks.BIRCH_SLAB.getDefaultState();
                    if (roll < 0.12) return Blocks.BIRCH_TRAPDOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.15) return Blocks.BIRCH_BUTTON.getDefaultState();
                    if (roll < 0.55) return Blocks.STRIPPED_BIRCH_LOG.getDefaultState();
                    if (roll < 0.85) return Blocks.BIRCH_LOG.getDefaultState();
                    return Blocks.BIRCH_WOOD.getDefaultState();
                }
            } else if (treeType == 3) { // Cherry
                if (y <= tcY + 2) {
                    if (roll < 0.15) return Blocks.CHERRY_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.30) return Blocks.CHERRY_SLAB.getDefaultState();
                    return (roll < 0.70) ? Blocks.STRIPPED_CHERRY_LOG.getDefaultState() : Blocks.CHERRY_LOG.getDefaultState();
                } else {
                    if (roll < 0.04) return Blocks.CHERRY_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.08) return Blocks.CHERRY_SLAB.getDefaultState();
                    if (roll < 0.12) return Blocks.CHERRY_TRAPDOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.15) return Blocks.CHERRY_BUTTON.getDefaultState();
                    if (roll < 0.55) return Blocks.STRIPPED_CHERRY_LOG.getDefaultState();
                    if (roll < 0.85) return Blocks.CHERRY_LOG.getDefaultState();
                    return Blocks.CHERRY_WOOD.getDefaultState();
                }
            } else if (treeType == 4) { // Spruce
                if (y <= tcY + 2) {
                    if (roll < 0.15) return Blocks.SPRUCE_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.25) return Blocks.MUD.getDefaultState();
                    if (roll < 0.35) return Blocks.SPRUCE_SLAB.getDefaultState();
                    return (roll < 0.70) ? Blocks.STRIPPED_SPRUCE_LOG.getDefaultState() : Blocks.SPRUCE_LOG.getDefaultState();
                } else {
                    if (roll < 0.04) return Blocks.SPRUCE_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.08) return Blocks.SPRUCE_SLAB.getDefaultState();
                    if (roll < 0.12) return Blocks.SPRUCE_TRAPDOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.15) return Blocks.SPRUCE_BUTTON.getDefaultState();
                    if (roll < 0.55) return Blocks.STRIPPED_SPRUCE_LOG.getDefaultState();
                    if (roll < 0.85) return Blocks.SPRUCE_LOG.getDefaultState();
                    return Blocks.SPRUCE_WOOD.getDefaultState();
                }
            } else if (treeType == 5) { // Jungle
                if (y <= tcY + 2) {
                    if (roll < 0.15) return Blocks.JUNGLE_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.30) return Blocks.MANGROVE_ROOTS.getDefaultState();
                    return (roll < 0.70) ? Blocks.STRIPPED_JUNGLE_LOG.getDefaultState() : Blocks.JUNGLE_LOG.getDefaultState();
                } else {
                    if (roll < 0.04) return Blocks.JUNGLE_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.08) return Blocks.JUNGLE_SLAB.getDefaultState();
                    if (roll < 0.12) return Blocks.JUNGLE_TRAPDOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.15) return Blocks.JUNGLE_BUTTON.getDefaultState();
                    if (roll < 0.55) return Blocks.STRIPPED_JUNGLE_LOG.getDefaultState();
                    if (roll < 0.85) return Blocks.JUNGLE_LOG.getDefaultState();
                    return Blocks.JUNGLE_WOOD.getDefaultState();
                }
            } else { // Acacia
                if (y <= tcY + 2) {
                    if (roll < 0.15) return Blocks.ACACIA_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.30) return Blocks.ACACIA_SLAB.getDefaultState();
                    return (roll < 0.70) ? Blocks.STRIPPED_ACACIA_LOG.getDefaultState() : Blocks.ACACIA_LOG.getDefaultState();
                } else {
                    if (roll < 0.04) return Blocks.ACACIA_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.08) return Blocks.ACACIA_SLAB.getDefaultState();
                    if (roll < 0.12) return Blocks.ACACIA_TRAPDOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (roll < 0.15) return Blocks.ACACIA_BUTTON.getDefaultState();
                    if (roll < 0.55) return Blocks.STRIPPED_ACACIA_LOG.getDefaultState();
                    if (roll < 0.85) return Blocks.ACACIA_LOG.getDefaultState();
                    return Blocks.ACACIA_WOOD.getDefaultState();
                }
            }
        }

        if (inTrunkOuter) {
            double roll = lr.nextDouble();
            if (y > tcY + H/2) {
                if (roll < 0.03) {
                    if (treeType == 0) return Blocks.DARK_OAK_FENCE.getDefaultState();
                    if (treeType == 1) return Blocks.PALE_OAK_FENCE.getDefaultState();
                    if (treeType == 2) return Blocks.BIRCH_FENCE.getDefaultState();
                    if (treeType == 3) return Blocks.CHERRY_FENCE.getDefaultState();
                    if (treeType == 4) return Blocks.SPRUCE_FENCE.getDefaultState();
                    if (treeType == 5) return Blocks.JUNGLE_FENCE.getDefaultState();
                    return Blocks.ACACIA_FENCE.getDefaultState();
                }
                if (roll < 0.05) {
                    if (treeType == 0) return Blocks.DARK_OAK_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (treeType == 1) return Blocks.PALE_OAK_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (treeType == 2) return Blocks.BIRCH_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (treeType == 3) return Blocks.CHERRY_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (treeType == 4) return Blocks.SPRUCE_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    if (treeType == 5) return Blocks.JUNGLE_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                    return Blocks.ACACIA_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, dir);
                }
                if (roll < 0.07) {
                    if (treeType == 0) return Blocks.MUD_BRICK_WALL.getDefaultState();
                    if (treeType == 1) return Blocks.COBBLESTONE_WALL.getDefaultState();
                    if (treeType == 2) return Blocks.DIORITE_WALL.getDefaultState();
                    if (treeType == 3) return Blocks.BLACKSTONE_WALL.getDefaultState();
                    if (treeType == 4) return Blocks.MOSSY_COBBLESTONE_WALL.getDefaultState();
                    if (treeType == 5) return Blocks.MANGROVE_ROOTS.getDefaultState();
                    return Blocks.GRANITE_WALL.getDefaultState();
                }
                if (roll < 0.09) { // coral as twigs
                    if (treeType == 2) return Blocks.BIRCH_FENCE.getDefaultState();
                    if (treeType == 3) return Blocks.CHERRY_FENCE.getDefaultState();
                }
                if (roll < 0.10) {
                    return Blocks.IRON_CHAIN.getDefaultState();
                }
            } else if (y <= tcY) { // roots and debris
                if (roll < 0.03) {
                    if (treeType == 0) return Blocks.DARK_OAK_SLAB.getDefaultState();
                    if (treeType == 1) return Blocks.PALE_OAK_SLAB.getDefaultState();
                    if (treeType == 2) return Blocks.BIRCH_SLAB.getDefaultState();
                    if (treeType == 3) return Blocks.CHERRY_SLAB.getDefaultState();
                    if (treeType == 4) return Blocks.SPRUCE_SLAB.getDefaultState();
                    if (treeType == 5) return Blocks.JUNGLE_SLAB.getDefaultState();
                    return Blocks.ACACIA_SLAB.getDefaultState();
                }
                if (roll < 0.05) return Blocks.MOSS_CARPET.getDefaultState();
            }
            return null;
        }

        if (isLeaf) {
            // Leaves
            double roll = lr.nextDouble();
            if (treeType == 0) { // Dark Oak
                if (roll < 0.60) return Blocks.DARK_OAK_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.80) return Blocks.FLOWERING_AZALEA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.92) return Blocks.AZALEA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                return Blocks.MOSS_BLOCK.getDefaultState();
            } else if (treeType == 1) { // Pale Oak
                if (gz >= 12_556_000 && gz < 12_558_000) {
                    return Blocks.PALE_OAK_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                }
                if (roll < 0.70) return Blocks.PALE_OAK_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.88) return Blocks.BIRCH_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                return Blocks.MOSS_BLOCK.getDefaultState();
            } else if (treeType == 2) { // Birch
                if (roll < 0.65) return Blocks.BIRCH_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.80) return Blocks.AZALEA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.92) return Blocks.FLOWERING_AZALEA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                return Blocks.MOSS_BLOCK.getDefaultState();
            } else if (treeType == 3) { // Cherry
                if (roll < 0.70) return Blocks.CHERRY_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.85) return Blocks.FLOWERING_AZALEA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.95) return Blocks.PINK_PETALS.getDefaultState();
                return Blocks.MOSS_BLOCK.getDefaultState();
            } else if (treeType == 4) { // Spruce
                if (roll < 0.70) return Blocks.SPRUCE_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.85) return Blocks.AZALEA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.95) return Blocks.OAK_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                return Blocks.MOSS_BLOCK.getDefaultState();
            } else if (treeType == 5) { // Jungle
                if (roll < 0.65) return Blocks.JUNGLE_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.80) return Blocks.AZALEA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.92) return Blocks.OAK_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                return Blocks.MOSS_BLOCK.getDefaultState();
            } else { // Acacia
                if (roll < 0.70) return Blocks.ACACIA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.85) return Blocks.FLOWERING_AZALEA_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                if (roll < 0.95) return Blocks.JUNGLE_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                return Blocks.MOSS_BLOCK.getDefaultState();
            }
        }

        // Stuff hanging under the leaves
        boolean leafAbove = unstableGen$isLeafBlock(treeType, variant, tcX, tcY, tcZ, H, gx, y + 1, gz, leafNoise, treeSeed);
        if (leafAbove) {
            double roll = lr.nextDouble();
            if (treeType == 0) { // Dark Oak
                boolean isDarkforest = (gz >= 12_558_000 && gz < 12_580_000);
                if (roll < 0.12) return Blocks.CAVE_VINES.getDefaultState();
                if (roll < 0.17 && !isDarkforest) return Blocks.LANTERN.getDefaultState();
                if (roll < 0.25) return Blocks.GLOW_LICHEN.getDefaultState();
            } else if (treeType == 1) { // Pale Oak
                if (!(gz >= 12_556_000 && gz < 12_558_000)) {
                    if (roll < 0.20) return Blocks.WEEPING_VINES.getDefaultState();
                    if (roll < 0.30) return Blocks.SPORE_BLOSSOM.getDefaultState();
                }
            } else if (treeType == 2) { // Birch
                if (roll < 0.18) return Blocks.VINE.getDefaultState();
                if (roll < 0.28) return Blocks.GLOW_LICHEN.getDefaultState();
            } else if (treeType == 3) { // Cherry
                if (roll < 0.08) return Blocks.SPORE_BLOSSOM.getDefaultState();
                if (roll < 0.22) return Blocks.PINK_PETALS.getDefaultState();
                if (roll < 0.30) return Blocks.HANGING_ROOTS.getDefaultState();
            } else if (treeType == 4) { // Spruce
                if (roll < 0.08) return Blocks.LANTERN.getDefaultState();
                if (roll < 0.18) return Blocks.HANGING_ROOTS.getDefaultState();
            } else if (treeType == 5) { // Jungle
                if (roll < 0.22) return Blocks.VINE.getDefaultState();
                if (roll < 0.30) return Blocks.HANGING_ROOTS.getDefaultState();
            } else if (treeType == 6) { // Acacia
                if (roll < 0.08) return Blocks.SPORE_BLOSSOM.getDefaultState();
                if (roll < 0.18) return Blocks.HANGING_ROOTS.getDefaultState();
            }
        }

        return null;
    }

    private static double unstableGen$getRainbowHeight(int gx, int gz) {
        double largeHills = Math.sin(gx * 0.01) * Math.sin(gz * 0.01) * 22.0;
        double mediumHills = Math.sin(gx * 0.03 + 1.0) * Math.cos(gz * 0.03 + 2.0) * 8.0;
        double smallHills = Math.cos(gx * 0.07) * Math.sin(gz * 0.07) * 2.0;
        return 80.0 + largeHills + mediumHills + smallHills;
    }

    private static double unstableGen$getRavengerHeight(int gx, int gz) {
        double largeHills = Math.sin(gx * 0.01) * Math.sin(gz * 0.01) * 22.0;
        double mediumHills = Math.sin(gx * 0.03 + 1.0) * Math.cos(gz * 0.03 + 2.0) * 8.0;
        double smallHills = Math.cos(gx * 0.07) * Math.sin(gz * 0.07) * 2.0;
        return 80.0 + largeHills + mediumHills + smallHills;
    }

    private static double unstableGen$getWarpforestHeight(int gx, int gz) {
        double largeHills = Math.sin(gx * 0.015) * Math.sin(gz * 0.015) * 20.0;
        double mediumHills = Math.sin(gx * 0.04 + 1.0) * Math.cos(gz * 0.04 + 2.0) * 10.0;
        double smallHills = Math.cos(gx * 0.08) * Math.sin(gz * 0.08) * 3.0;
        double warpHeight = 90.0 + largeHills + mediumHills + smallHills;

        int transitionStart = 12_620_000;
        int transitionEnd = 12_620_100;

        if (gz < transitionEnd) {
            double ravengerHeight = unstableGen$getRavengerHeight(gx, gz);
            double progress = (double) (gz - transitionStart) / (transitionEnd - transitionStart);
            if (progress < 0) progress = 0;
            return ravengerHeight * (1.0 - progress) + warpHeight * progress;
        }

        return warpHeight;
    }

    private static BlockState unstableGen$getWarpforestGroundBlock(long worldSeed, int gx, int gz) {
        int cellX = Math.floorDiv(gx, 85);
        int cellZ = Math.floorDiv(gz - 12_620_000, 85);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;

                long cellSeed = worldSeed ^ ((long) cx * 3249871L) ^ ((long) cz * 91873111L) ^ 999988L;
                Random cr = new Random(cellSeed);

                if (cr.nextDouble() < 0.45) {
                    int centerX = cx * 85 + 20 + cr.nextInt(45);
                    int centerZ = 12_620_000 + cz * 85 + 20 + cr.nextInt(45);
                    double baseRadius = 12.0 + cr.nextDouble() * 12.0;

                    double dx2 = gx - centerX;
                    double dz2 = gz - centerZ;
                    double distH = Math.sqrt(dx2 * dx2 + dz2 * dz2);

                    if (distH <= baseRadius + 10.0) {
                        double noise = Math.sin(gx * 0.3) * Math.cos(gz * 0.3);
                        if (distH <= baseRadius + 4.0 + noise * 6.0) {
                            double sculkNoise = Math.sin(gx * 0.6) * Math.cos(gz * 0.6);
                            if (sculkNoise > 0.65) {
                                return Blocks.SCULK.getDefaultState();
                            }
                            return Blocks.MUD.getDefaultState();
                        }
                    }
                }
            }
        }
        return null;
    }
    private static BlockState unstableGen$getDarkforestTreeBlock(StructureWorldAccess world, long worldSeed, int gx, int y, int gz) {
        int cellX = Math.floorDiv(gx, 13);
        int cellZ = Math.floorDiv(gz, 13);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;

                long cellSeed = worldSeed ^ ((long) cx * 31298711L) ^ ((long) cz * 116129781L) ^ 8888L;
                Random rand = new Random(cellSeed);

                if (rand.nextDouble() < 0.60) {
                    int tcX = cx * 13 + 2 + rand.nextInt(9);
                    int tcZ = cz * 13 + 2 + rand.nextInt(9);

                    if (tcZ < 12559100) continue;

                    double largeHills = Math.sin(tcX * 0.015) * Math.sin(tcZ * 0.015) * 8.0;
                    double mediumHills = Math.sin(tcX * 0.04) * Math.cos(tcZ * 0.04) * 4.0;
                    double smallHills = Math.cos(tcX * 0.08) * Math.sin(tcZ * 0.08) * 1.5;
                    double targetHeight = 62.0 + largeHills + mediumHills + smallHills;
                    int tcY = (int) Math.round(targetHeight);

                    if (tcY < 30) continue;

                    int treeType = 0; // Dark Oak
                    int variant = rand.nextInt(3);

                    int H = (variant == 0) ? 15 + rand.nextInt(5) : 24 + rand.nextInt(8);

                    if (y < tcY - 5 || y > tcY + H + 20) continue;

                    long treeSeed = worldSeed ^ ((long) tcX * 73856093L) ^ ((long) tcZ * 19349663L) ^ 7777L;
                    Random tr = new Random(treeSeed);

                    long leafHash = worldSeed ^ ((long) gx * 19349663L) ^ ((long) y * 83492791L) ^ ((long) gz * 73856093L);
                    double leafNoise = (double) (Math.abs(leafHash) % 100) / 100.0;

                    BlockState state = unstableGen$getDetailedBlock(tr, treeType, variant, tcX, tcY, tcZ, H, gx, y, gz, leafNoise, treeSeed);
                    if (state != null) {
                        return state;
                    }
                }
            }
        }
        return null;
    }

    private static BlockState unstableGen$getWartsfieldTreeBlock(StructureWorldAccess world, long worldSeed, int gx, int y, int gz) {
        int cellX = Math.floorDiv(gx, 13);
        int cellZ = Math.floorDiv(gz, 13);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;

                long cellSeed = worldSeed ^ ((long) cx * 31298711L) ^ ((long) cz * 116129781L) ^ 8888L;
                Random rand = new Random(cellSeed);

                if (rand.nextDouble() < 0.60) {
                    int tcX = cx * 13 + 2 + rand.nextInt(9);
                    int tcZ = cz * 13 + 2 + rand.nextInt(9);

                    int tcY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, tcX, tcZ);
                    if (tcY < 30) continue; // heightmap lookup failed

                    int treeType = 1; // Pale Oak
                    int variant = rand.nextInt(3);

                    // Smaller than the rainbow forest ones
                    int H = (variant == 1) ? 20 + rand.nextInt(5) : 12 + rand.nextInt(8);

                    if (y < tcY - 5 || y > tcY + H + 20) continue;

                    long treeSeed = worldSeed ^ ((long) tcX * 73856093L) ^ ((long) tcZ * 19349663L) ^ 7777L;
                    Random tr = new Random(treeSeed);

                    long leafHash = worldSeed ^ ((long) gx * 19349663L) ^ ((long) y * 83492791L) ^ ((long) gz * 73856093L);
                    double leafNoise = (double) (Math.abs(leafHash) % 100) / 100.0;

                    BlockState state = unstableGen$getDetailedBlock(tr, treeType, variant, tcX, tcY, tcZ, H, gx, y, gz, leafNoise, treeSeed);
                    if (state != null) {
                        return state;
                    }
                }
            }
        }
        return null;
    }

    private static BlockState unstableGen$getWarpforestTreeBlock(long worldSeed, int gx, int y, int gz) {
        int cellX = Math.floorDiv(gx, 85);
        int cellZ = Math.floorDiv(gz - 12_620_000, 85);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;

                long cellSeed = worldSeed ^ ((long) cx * 3249871L) ^ ((long) cz * 91873111L) ^ 999988L;
                Random cr = new Random(cellSeed);

                if (cr.nextDouble() < 0.45) {
                    int centerX = cx * 85 + 20 + cr.nextInt(45);
                    int centerZ = 12_620_000 + cz * 85 + 20 + cr.nextInt(45);

                    // Huge trees, kept below the height limit
                    double baseRadius = 12.0 + cr.nextDouble() * 12.0; // 12 to 24
                    int height = 120 + cr.nextInt(40); // 120 to 160

                    // Skip early if we're too far away, the rest is expensive
                    double dx2 = gx - centerX;
                    double dz2 = gz - centerZ;
                    double distSq = dx2 * dx2 + dz2 * dz2;
                    double distH = Math.sqrt(distSq);

                    double maxBranchReach = 25.0 + 25.0;
                    if (distH > baseRadius + maxBranchReach + 10.0) {
                        continue;
                    }

                    double centerGround = unstableGen$getWarpforestHeight(centerX, centerZ);

                    if (y < centerGround - 20 || y > centerGround + height + 110) {
                        continue;
                    }

                    double taperRate = 0.10 + (new Random(cellSeed + 77L)).nextDouble() * 0.08;
                    int numBranches = 6 + cr.nextInt(3); // 6 to 8
                    double topRadius = baseRadius * (1.0 - taperRate);

                    // Shared by the trunk and branch checks
                    double[] branchThetas = new double[numBranches];
                    double[] branchMaxOuts = new double[numBranches];
                    int[] branchLengths = new int[numBranches];

                    for (int i = 0; i < numBranches; i++) {
                        Random br = new Random(cellSeed + 200L + i * 37L);
                        branchThetas[i] = i * 2.0 * Math.PI / numBranches + br.nextDouble() * 0.2;
                        branchMaxOuts[i] = 25.0 + br.nextDouble() * 15.0; // 25 to 40
                        branchLengths[i] = 40 + br.nextInt(20); // 40 to 60
                    }

                    if (y >= centerGround - 20 && y <= centerGround + height) {
                        double progress = (y - centerGround) / (double) height;
                        if (progress < 0.0) progress = 0.0;

                        double radius = baseRadius * (1.0 - progress * taperRate);
                        if (radius < 1.0) radius = 1.0;

                        // Wider at the roots
                        double angle = Math.atan2(dz2, dx2);
                        double rootFlare = 0.0;
                        if (progress < 0.25) {
                            double flareStrength = (1.0 - progress / 0.25);
                            rootFlare = (Math.sin(angle * 6.0 + (new Random(cellSeed + 99L)).nextDouble() * 2.0) * 3.5
                                       + Math.cos(angle * 4.0) * 1.5) * flareStrength;
                        }

                        // Cut gaps between the branches near the top so the trunk runs into them instead of ending
                        // flat
                        double effectiveRadius = radius + rootFlare;
                        boolean inTrunk = distH <= effectiveRadius;

                        if (inTrunk && progress >= 0.82) {
                            // 0 at the start of the split, 1 at the top
                            double splitZone = (progress - 0.82) / 0.18;

                            double minBranchAngleDiff = Math.PI;
                            for (int i = 0; i < numBranches; i++) {
                                double bTheta = branchThetas[i];
                                double diff = Math.abs(Math.atan2(Math.sin(angle - bTheta), Math.cos(angle - bTheta)));
                                if (diff < minBranchAngleDiff) minBranchAngleDiff = diff;
                            }

                            double halfGap = Math.PI / numBranches;

                            // 0 on a branch, 1 halfway between two
                            double betweenFactor = Math.min(minBranchAngleDiff / halfGap, 1.0);

                            double erosion = splitZone * splitZone * betweenFactor * effectiveRadius * 1.1;

                            if (distH > effectiveRadius - erosion) {
                                inTrunk = false;
                            }
                        }

                        if (progress < 1.0 && inTrunk) {
                            // Lightning veins
                            int numBolts = 2 + cr.nextInt(3); // 2 to 4
                            boolean isLightning = false;
                            boolean isFroglight = false;

                            for (int j = 0; j < numBolts; j++) {
                                long boltSeed = cellSeed + j * 1000L;
                                Random br = new Random(boltSeed);

                                double boltAngleBase = j * 2.0 * Math.PI / numBolts + br.nextDouble() * 0.8;
                                double wiggleFreq1 = 0.04 + br.nextDouble() * 0.05;
                                double wiggleFreq2 = 0.10 + br.nextDouble() * 0.10;
                                double boltAngle = boltAngleBase + Math.sin(y * wiggleFreq1) * 0.6
                                                 + Math.cos(y * wiggleFreq2) * 0.3 + Math.sin(y * 0.015) * 0.9;

                                double angle2 = Math.atan2(dz2, dx2);
                                double angleDiff = Math.abs(Math.atan2(Math.sin(angle2 - boltAngle), Math.cos(angle2 - boltAngle)));
                                double linearDist = angleDiff * effectiveRadius;

                                double boltThickness = 2.0 + Math.sin(y * 0.05) * 0.8;
                                if (linearDist <= boltThickness) {
                                    if (distH > effectiveRadius - 1.4) {
                                        isLightning = true;
                                    } else if (distH > effectiveRadius - 3.2) {
                                        isFroglight = true;
                                    }
                                    break;
                                }

                                // Side veins
                                if (y > centerGround + height * 0.15 && y < centerGround + height * 0.85) {
                                    double branchStartVal = Math.sin(y * 0.08) * Math.cos(y * 0.12);
                                    if (branchStartVal > 0.84) {
                                        double branchWiggle = Math.sin(y * 0.25) * 0.9 + (y - centerGround) * 0.012;
                                        double branchAngle = boltAngle + branchWiggle;
                                        double branchAngleDiff = Math.abs(Math.atan2(Math.sin(angle2 - branchAngle), Math.cos(angle2 - branchAngle)));
                                        double branchLinearDist = branchAngleDiff * effectiveRadius;
                                        double branchThickness = 1.0 + Math.cos(y * 0.06) * 0.4;
                                        if (branchLinearDist <= branchThickness) {
                                            if (distH > effectiveRadius - 1.4) {
                                                isLightning = true;
                                            } else if (distH > effectiveRadius - 2.8) {
                                                isFroglight = true;
                                            }
                                            break;
                                        }
                                    }
                                }
                            }

                            if (isLightning) {
                                return Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState();
                            }
                            if (isFroglight) {
                                return Blocks.VERDANT_FROGLIGHT.getDefaultState();
                            }

                            // Dark prismarine spots
                            double angle2 = Math.atan2(dz2, dx2);
                            double spotFreqX = 2.0 + cr.nextDouble() * 2.0;
                            double spotFreqY = 0.04 + cr.nextDouble() * 0.04;
                            double spotVal = Math.sin(angle2 * spotFreqX + y * spotFreqY) * Math.cos(angle2 * 1.5 - y * 0.02)
                                           + Math.sin(y * 0.08) * 0.35;

                            if (spotVal > 0.32) {
                                return Blocks.DARK_PRISMARINE.getDefaultState();
                            }

                            // Warped hyphae
                            double hyphaeVal = Math.sin(angle2 * 4.0 - y * 0.07) * Math.cos(angle2 * 2.5 + y * 0.05)
                                             + Math.sin(y * 0.035) * 0.45;

                            if (hyphaeVal > -0.15 || spotVal > 0.12) {
                                return Blocks.WARPED_HYPHAE.getDefaultState();
                            }

                            // Sculk near the bottom
                            if (y <= centerGround + 12) {
                                double sculkTreeNoise = Math.sin(gx * 0.5) * Math.cos(gz * 0.5) * Math.sin(y * 0.5);
                                if (sculkTreeNoise > 0.45) {
                                    return Blocks.SCULK.getDefaultState();
                                }
                            }

                            return Blocks.MUD.getDefaultState();
                        }
                    }

                    // Branches and canopy
                    if (y >= centerGround + height - 18 && y <= centerGround + height + 100) {
                        // Canopy, one sheet of leaves over all the branches
                        double maxMaxOut = 0;
                        double maxBLength = 0;
                        for (int i=0; i<numBranches; i++) {
                            if (branchMaxOuts[i] > maxMaxOut) maxMaxOut = branchMaxOuts[i];
                            if (branchLengths[i] > maxBLength) maxBLength = branchLengths[i];
                        }

                        double canopyRadius = maxMaxOut + 18.0;
                        boolean isLeaf = false;

                        if (distH <= canopyRadius) {
                            double idealY = centerGround + height + maxBLength + 2.0;

                            // Dips a little in the middle and hangs down at the edges
                            double droop = 0;
                            if (distH < maxMaxOut) {
                                double innerProg = (maxMaxOut - distH) / maxMaxOut;
                                droop = Math.pow(innerProg, 2.0) * 4.0;
                            } else {
                                double outerProg = (distH - maxMaxOut) / 18.0;
                                droop = Math.pow(outerProg, 2.0) * 15.0;
                            }
                            idealY -= droop;

                            double angle = Math.atan2(dz2, dx2);
                            // Waves
                            double layerWave = Math.sin(distH * 0.3) * 2.0 + Math.cos(angle * numBranches * 2.0) * 1.5;
                            idealY += layerWave;

                            double dyLeaf = y - idealY;
                            double thickness = 3.5;

                            if (dyLeaf >= -thickness && dyLeaf <= 1.0) {
                                // Holes
                                double noise = Math.sin(gx * 0.4) * Math.cos(gz * 0.4) * Math.sin(y * 0.5);
                                if (noise > -0.2) {
                                    isLeaf = true;
                                }
                            }

                            // Second layer so the edges look thicker
                            double edgeProg = distH / canopyRadius;
                            if (edgeProg > 0.5) {
                                double idealY2 = idealY - 4.0 - Math.sin(distH * 0.4) * 1.5;
                                double dyLeaf2 = y - idealY2;
                                if (!isLeaf && dyLeaf2 >= -2.0 && dyLeaf2 <= 0.0) {
                                    double noise2 = Math.sin(gx * 0.5 + 10) * Math.cos(gz * 0.5 - 10) * Math.sin(y * 0.6);
                                    if (noise2 > 0.0) {
                                        isLeaf = true;
                                    }
                                }
                            }
                        }

                            // Branches
                            boolean inBranch = false;

                            for (int i = 0; i < numBranches; i++) {
                                double theta = branchThetas[i];

                                double branchStartX = centerX + Math.cos(theta) * topRadius * 0.70;
                                double branchStartZ = centerZ + Math.sin(theta) * topRadius * 0.70;
                                double branchStartY = centerGround + height - 1;

                                int bLength = branchLengths[i];
                                double maxOut = branchMaxOuts[i];

                                int s = y - (int)Math.round(branchStartY);
                                if (!inBranch && s >= -15 && s <= bLength) {
                                    double prog = s / (double) bLength;
                                    if (prog < 0.0) prog = 0.0; // go straight down into the trunk

                                    double horizontalOffset = Math.pow(prog, 1.6) * maxOut;
                                    double branchX = branchStartX + Math.cos(theta) * horizontalOffset + Math.sin(prog * 5.0) * 1.5;
                                    double branchZ = branchStartZ + Math.sin(theta) * horizontalOffset + Math.cos(prog * 5.0) * 1.5;

                                    double branchRadius = 4.5 * (1.0 - prog * 0.72);
                                    if (branchRadius < 1.2) branchRadius = 1.2;

                                    double dx3 = gx - branchX;
                                    double dz3 = gz - branchZ;
                                    if (dx3 * dx3 + dz3 * dz3 <= branchRadius * branchRadius) {
                                        inBranch = true;
                                    }
                                }
                            }

                        if (inBranch) {
                            double angle = Math.atan2(dz2, dx2);
                            double spotVal = Math.sin(angle * 3.0 + y * 0.07) * Math.cos(angle * 2.0 - y * 0.04)
                                           + Math.sin(y * 0.12) * 0.35;

                            if (spotVal > 0.32) {
                                return Blocks.DARK_PRISMARINE.getDefaultState();
                            }

                            double hyphaeVal = Math.sin(angle * 4.0 - y * 0.08) * Math.cos(angle * 2.5 + y * 0.06)
                                             + Math.sin(y * 0.04) * 0.45;
                            if (hyphaeVal > -0.15 || spotVal > 0.12) {
                                return Blocks.WARPED_HYPHAE.getDefaultState();
                            }
                            return Blocks.MUD.getDefaultState();
                        } else if (isLeaf) {
                            return Blocks.WARPED_WART_BLOCK.getDefaultState();
                        }
                    }
                }
            }
        }

        return null;
    }

    private static double unstableGen$getMountainHeight(int gx, int gz) {
        if (gz < 12_600_200) {
            return 0.0;
        }

        int cellX = Math.floorDiv(gx, 110);
        int cellZ = Math.floorDiv(gz - 12_600_200, 110);

        double maxHeight = 0.0;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = cellX + dx;
                int cz = cellZ + dz;
                if (cz < 0) continue;

                long cHash = (long) cx * 42398471L ^ (long) cz * 91873111L ^ 8888L;
                Random cr = new Random(cHash);

                if (cr.nextDouble() < 0.8) {
                    double centerX = cx * 110 + 10 + cr.nextInt(90);
                    double centerZ = 12_600_200 + cz * 110 + 10 + cr.nextInt(90);
                    double centerGround = unstableGen$getRavengerHeight((int) centerX, (int) centerZ);
                    double butteHeight = 120.0 + cr.nextDouble() * 100.0;
                    if (centerZ >= 12_600_700 && centerZ <= 12_600_900) {
                        double targetRoofY = 265.0;
                        double roofBase = targetRoofY + Math.sin(centerX * 0.06) * Math.cos(centerZ * 0.06) * 10.0 + Math.cos(centerX * 0.03) * 6.0;
                        butteHeight = roofBase - centerGround + 3.0;
                    }
                    double baseRadius = 24.0 + cr.nextDouble() * 32.0;

                    double shiftX = cr.nextDouble() * 5.0 - 2.5;
                    double shiftZ = cr.nextDouble() * 5.0 - 2.5;
                    double phase = cr.nextDouble() * Math.PI * 2.0;

                    double peakY = centerGround + butteHeight;

                    double dxDist = gx - centerX;
                    double dzDist = gz - centerZ;
                    double baseDist = Math.sqrt(dxDist * dxDist + dzDist * dzDist);
                    if (baseDist > baseRadius * 1.8 + 8.0) {
                        continue;
                    }

                    for (int y = (int) Math.round(peakY); y >= (int) Math.round(centerGround); y--) {
                        double progress = (y - centerGround) / butteHeight;

                        double curCenterX = centerX + Math.sin(progress * Math.PI + phase) * shiftX * 6.0;
                        double curCenterZ = centerZ + Math.cos(progress * Math.PI + phase) * shiftZ * 6.0;

                        double taper = 1.0 - progress;
                        double bulge = 1.0 + 0.22 * Math.sin(progress * 3.5 * Math.PI) + 0.08 * Math.sin(progress * 10.0 * Math.PI);
                        if (progress > 0.85) {
                            double peakTaper = (1.0 - progress) / 0.15;
                            taper *= Math.sqrt(peakTaper);
                        }

                        double angle = Math.atan2(gz - curCenterZ, gx - curCenterX);
                        double radiusMod = 1.0 + 0.35 * Math.sin(angle * 3.0 + phase) + 0.15 * Math.cos(angle * 7.0 - phase);
                        double radius = baseRadius * taper * bulge * radiusMod;

                        double borderNoise = Math.sin(angle * 5.0) * 1.5 + Math.cos(angle * 12.0) * 0.6;

                        double cdx = gx - curCenterX;
                        double cdz = gz - curCenterZ;
                        double dist = Math.sqrt(cdx * cdx + cdz * cdz) + borderNoise;

                        if (dist <= radius) {
                            if ((double) y > maxHeight) {
                                maxHeight = (double) y;
                            }
                            break;
                        }
                    }
                }
            }
        }

        return maxHeight;
    }

    private static BlockState unstableGen$getMountainBlock(int gx, int y, int gz) {
        double bandNoise = Math.sin(gx * 0.05) * Math.cos(gz * 0.05) * 1.5;
        int stratifiedY = (int) Math.round(y + bandNoise);

        int layer = Math.floorMod(stratifiedY, 20);

        switch (layer) {
            case 0: case 1: case 2:
                return Blocks.ORANGE_TERRACOTTA.getDefaultState();
            case 3:
                return Blocks.TERRACOTTA.getDefaultState();
            case 4: case 5:
                return Blocks.YELLOW_TERRACOTTA.getDefaultState();
            case 6:
                return Blocks.WHITE_TERRACOTTA.getDefaultState();
            case 7: case 8: case 9:
                return Blocks.RED_TERRACOTTA.getDefaultState();
            case 10:
                return Blocks.BROWN_TERRACOTTA.getDefaultState();
            case 11: case 12: case 13: case 14:
                return Blocks.RED_SANDSTONE.getDefaultState();
            case 15: case 16:
                return Blocks.ORANGE_TERRACOTTA.getDefaultState();
            default:
                return Blocks.TERRACOTTA.getDefaultState();
        }
    }
}
