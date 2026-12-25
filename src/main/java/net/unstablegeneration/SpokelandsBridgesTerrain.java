package net.unstablegeneration;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PointedDripstoneBlock;
import net.minecraft.block.enums.Thickness;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.processor.BlockIgnoreStructureProcessor;
import net.minecraft.structure.processor.JigsawReplacementStructureProcessor;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.chunk.Chunk;

import java.util.Optional;

public final class SpokelandsBridgesTerrain {

    private SpokelandsBridgesTerrain() {}

    private static int hash(int x, int z, long seed) {
        long h = seed;
        h ^= (long) x * 0x9E3779B97F4A7C15L;
        h ^= (long) z * 0x6C62272E07BB0142L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return (int) (h ^ (h >>> 31));
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double grad2D(int hash, double x, double z) {
        int h = hash & 7;
        double u = h < 4 ? x : z;
        double v = h < 4 ? z : x;
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    public static double noise2D(double x, double z, long seed) {
        int xi = (int) Math.floor(x);
        int zi = (int) Math.floor(z);
        double xf = x - xi;
        double zf = z - zi;
        double u = fade(xf);
        double v = fade(zf);
        double n00 = grad2D(hash(xi, zi, seed), xf, zf);
        double n10 = grad2D(hash(xi + 1, zi, seed), xf - 1, zf);
        double n01 = grad2D(hash(xi, zi + 1, seed), xf, zf - 1);
        double n11 = grad2D(hash(xi + 1, zi + 1, seed), xf - 1, zf - 1);
        double x1 = MathHelper.lerp(u, n00, n10);
        double x2 = MathHelper.lerp(u, n01, n11);
        return MathHelper.lerp(v, x1, x2);
    }

    public static void generateHouses(StructureWorldAccess world, Chunk chunk) {
        int chunkX = chunk.getPos().x;
        int chunkZ = chunk.getPos().z;

        int[][] slots = {
            { 2, 2 }, // top left
            { 9, 2 }, // top right
            { 2, 9 }, // bottom left
            { 9, 9 } // bottom right
        };

        boolean[] hasHouse = new boolean[slots.length];

        for (int i = 0; i < slots.length; i++) {
            int localX = slots[i][0];
            int localZ = slots[i][1];

            int startX = chunk.getPos().getStartX() + localX;
            int startZ = chunk.getPos().getStartZ() + localZ;

            double cellSize = 80.0;
            VoronoiResult v = getVoronoi(startX, startZ, cellSize, 999L);
            double pDx = startX - v.cx;
            double pDz = startZ - v.cz;

            // Keep away from the big pillars
            if (pDx * pDx + pDz * pDz >= 14 * 14) {
                int slotHash = hash(chunkX, chunkZ, 888L + i * 555L);

                int floorY = getFloorY(startX, startZ);
                BlockPos placementPos = new BlockPos(startX, floorY + 1, startZ);

                ServerWorld serverWorld = world.toServerWorld();
                StructureTemplateManager templateManager = serverWorld.getStructureTemplateManager();

                // Only small houses (7x7 max) so they don't overlap
                String[] templates = {
                    "village/plains/houses/plains_small_house_1",
                    "village/plains/houses/plains_small_house_3",
                    "village/plains/houses/plains_hut_1",
                    "village/plains/houses/plains_hut_2",
                    "village/plains/houses/plains_tool_smith_1",
                    "village/plains/houses/plains_fletcher_house_1"
                };

                int templateIdx = Math.abs(slotHash) % templates.length;
                String templatePath = templates[templateIdx];

                Optional<StructureTemplate> templateOpt = templateManager.getTemplate(Identifier.of("minecraft", templatePath));
                if (templateOpt.isPresent()) {
                    StructureTemplate template = templateOpt.get();
                    BlockRotation rot = BlockRotation.random(world.getRandom());

                    StructurePlacementData placementData = new StructurePlacementData()
                        .setMirror(BlockMirror.NONE)
                        .setRotation(rot)
                        .setIgnoreEntities(true)
                        .setUpdateNeighbors(true);

                    // Skip structure blocks, resolve jigsaws
                    placementData.addProcessor(BlockIgnoreStructureProcessor.IGNORE_STRUCTURE_BLOCKS);
                    placementData.addProcessor(JigsawReplacementStructureProcessor.INSTANCE);

                    template.place(world, placementPos, placementPos, placementData, world.getRandom(), 2);
                    hasHouse[i] = true;

                    // Houses and their foundations
                    Vec3i size = template.getSize();
                    int w = size.getX();
                    int hBox = size.getY();
                    int d = size.getZ();

                    BlockPos.Mutable mutablePos = new BlockPos.Mutable();
                    for (int dx = -2; dx <= w + 2; dx++) {
                        for (int dz = -2; dz <= d + 2; dz++) {
                            int targetX = startX + dx;
                            int targetZ = startZ + dz;
                            int localGroundY = getFloorY(targetX, targetZ);

                            // Cobblestone down to the ground
                            if (dx >= 0 && dx < w && dz >= 0 && dz < d) {
                                for (int yOffset = floorY; yOffset > localGroundY; yOffset--) {
                                    mutablePos.set(targetX, yOffset, targetZ);
                                    world.setBlockState(mutablePos, Blocks.COBBLESTONE.getDefaultState(), 3);
                                }
                            }

                            for (int dy = -2; dy <= hBox + 2; dy++) {
                                int targetY = floorY + 1 + dy;
                                mutablePos.set(targetX, targetY, targetZ);
                                BlockState state = world.getBlockState(mutablePos);
                                if (state.isOf(Blocks.JIGSAW) || state.isOf(Blocks.STRUCTURE_BLOCK)) {
                                    world.setBlockState(mutablePos, Blocks.AIR.getDefaultState(), 3);
                                }
                            }
                        }
                    }
                }
            }
        }

        // Stalagmites in the gaps
        BlockPos.Mutable mutablePos = new BlockPos.Mutable();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int gx = chunk.getPos().getStartX() + lx;
                int gz = chunk.getPos().getStartZ() + lz;

                boolean occupied = false;
                if (hasHouse[0] && lx >= 2 && lx <= 8 && lz >= 2 && lz <= 8) occupied = true;
                if (hasHouse[1] && lx >= 9 && lx <= 15 && lz >= 2 && lz <= 8) occupied = true;
                if (hasHouse[2] && lx >= 2 && lx <= 8 && lz >= 9 && lz <= 15) occupied = true;
                if (hasHouse[3] && lx >= 9 && lx <= 15 && lz >= 9 && lz <= 15) occupied = true;

                if (!occupied) {
                    int dripHash = hash(gx, gz, 9999L);
                    if (Math.abs(dripHash) % 100 < 15) {
                        int localGroundY = getFloorY(gx, gz);
                        int dripHeight = 1 + (Math.abs(dripHash / 100) % 7); // 1 to 7
                        BlockPos spawnPos = new BlockPos(gx, localGroundY + 1, gz);

                        boolean canPlace = true;
                        for (int dy = 0; dy < dripHeight; dy++) {
                            if (!world.getBlockState(spawnPos.up(dy)).isAir()) {
                                canPlace = false;
                                break;
                            }
                        }

                        if (canPlace) {
                            placeStalagmite(world, spawnPos, dripHeight);
                        }
                    }
                }
            }
        }
    }

    private static void placeStalagmite(StructureWorldAccess world, BlockPos pos, int height) {
        for (int i = 0; i < height; i++) {
            BlockPos currentPos = pos.up(i);
            BlockState state = Blocks.POINTED_DRIPSTONE.getDefaultState()
                .with(PointedDripstoneBlock.VERTICAL_DIRECTION, Direction.UP);

            Thickness thickness;
            if (i == height - 1) {
                thickness = Thickness.TIP;
            } else if (i == height - 2) {
                thickness = Thickness.FRUSTUM;
            } else if (i == 0) {
                thickness = Thickness.BASE;
            } else {
                thickness = Thickness.MIDDLE;
            }

            state = state.with(PointedDripstoneBlock.THICKNESS, thickness);
            world.setBlockState(currentPos, state, 3);
        }
    }

    public static int getFloorY(int gx, int gz) {
        double smoothBulge = noise2D(gx * 0.025, gz * 0.025, 11111L) * 5.0;
        double stepNoise = noise2D(gx * 0.05, gz * 0.05, 22222L);
        int step = (int) Math.floor(stepNoise * 2.5) * 3; // 3 block steps
        return -50 + (int) Math.round(smoothBulge) + step;
    }

    public static class VoronoiResult {
        public double d1;
        public int closestHash;
        public double cx;
        public double cz;
    }

    public static VoronoiResult getVoronoi(double x, double z, double cellSize, long seed) {
        double cellX = x / cellSize;
        double cellZ = z / cellSize;
        int xi = (int) Math.floor(cellX);
        int zi = (int) Math.floor(cellZ);

        double d1 = Double.MAX_VALUE;
        int hash1 = 0;
        double cxBest = 0;
        double czBest = 0;

        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int zOffset = -1; zOffset <= 1; zOffset++) {
                int cx = xi + xOffset;
                int cz = zi + zOffset;
                int h = hash(cx, cz, seed);

                double rx = (double)(Math.abs(h) % 1000) / 1000.0;
                double rz = (double)(Math.abs(hash(cx, cz, seed ^ 0x12345L)) % 1000) / 1000.0;

                double centerRealX = (cx + rx) * cellSize;
                double centerRealZ = (cz + rz) * cellSize;

                double dx = centerRealX - x;
                double dz = centerRealZ - z;

                double dist = Math.sqrt(dx * dx + dz * dz);

                if (dist < d1) {
                    d1 = dist;
                    hash1 = h;
                    cxBest = centerRealX;
                    czBest = centerRealZ;
                }
            }
        }

        VoronoiResult result = new VoronoiResult();
        result.d1 = d1;
        result.closestHash = hash1;
        result.cx = cxBest;
        result.cz = czBest;
        return result;
    }

    public static class BridgeResult {
        public boolean onBridge;
        public int bridgeYTop;
        public double distToEdge;
    }

    public static class PillarCheck {
        public boolean inPillar;
        public double topHeight;
    }

    private static boolean isInsideRoundedRect(double gx, double gz, double cx, double cz, double width, double depth, double cornerRadius) {
        double blockCenterX = Math.floor(gx) + 0.5;
        double blockCenterZ = Math.floor(gz) + 0.5;

        double dx = Math.abs(blockCenterX - cx);
        double dz = Math.abs(blockCenterZ - cz);

        if (dx >= width || dz >= depth) return false;

        double innerW = Math.max(0.0, width - cornerRadius);
        double innerD = Math.max(0.0, depth - cornerRadius);

        if (dx > innerW && dz > innerD) {
            double cdx = dx - innerW;
            double cdz = dz - innerD;
            return (cdx * cdx + cdz * cdz) <= (cornerRadius * cornerRadius);
        }

        return true;
    }

    private static double getPillarHeight(int seedHash) {
        if (Math.abs(seedHash) % 100 < 35) { // 35% are tall
            return 120.0;
        } else { // small
            return 80.0 + (Math.abs(seedHash / 10) % 25); // 80 to 104
        }
    }

    private static PillarCheck checkPillar(double gx, double y, double gz, VoronoiResult v, int floorY) {
        PillarCheck result = new PillarCheck();
        result.inPillar = false;
        result.topHeight = -9999;

        int seedHash = v.closestHash;
        double cx = Math.floor(v.cx) + 0.5;
        double cz = Math.floor(v.cz) + 0.5;

        double mainHeight = getPillarHeight(seedHash);

        // Rounded rectangle core
        double coreWidth = 5.0 + (Math.abs(hash(seedHash, 1, 111L)) % 3);
        double coreDepth = 5.0 + (Math.abs(hash(seedHash, 2, 222L)) % 3);
        double coreCorner = Math.min(coreWidth, coreDepth) * 0.6;

        // Flares out at the top
        if (y > mainHeight - 15) {
            double bulgeProgress = (y - (mainHeight - 15)) / 15.0;
            coreWidth += bulgeProgress * 3.5;
            coreDepth += bulgeProgress * 3.5;
            coreCorner = Math.min(coreWidth, coreDepth);
        }

        if (isInsideRoundedRect(gx, gz, cx, cz, coreWidth, coreDepth, coreCorner)) {
            if (y >= floorY && y <= mainHeight) {
                result.inPillar = true;
                result.topHeight = Math.max(result.topHeight, mainHeight);
            }
        }

        // Ledges
        int numBundles = 50 + (Math.abs(seedHash) % 30); // 50 to 79

        for (int b = 0; b < numBundles; b++) {
            int bHash = hash(seedHash, b, 333L);

            double angle = ((Math.abs(bHash) % 360) / 360.0) * Math.PI * 2;

            double dist = Math.max(coreWidth, coreDepth) * 0.5 + (Math.abs(hash(bHash, 1, 444L)) % 3);

            double bCX = Math.floor(cx + Math.cos(angle) * dist) + 0.5;
            double bCZ = Math.floor(cz + Math.sin(angle) * dist) + 0.5;

            // Thin ledges are wider
            double bWidth = 2.5 + (Math.abs(hash(bHash, 2, 555L)) % 4);
            double bDepth = 2.5 + (Math.abs(hash(bHash, 3, 666L)) % 4);

            double bCorner = Math.min(bWidth, bDepth) * 0.5;

            double bBot = floorY;
            if (Math.abs(hash(bHash, 4, 777L)) % 100 < 80) { // 80% float
                bBot = floorY + 10 + (Math.abs(hash(bHash, 5, 888L)) % 150);
            }

            double bTop = bBot + 5.0 + (Math.abs(hash(bHash, 6, 999L)) % 30);
            if (bTop > mainHeight - 2) bTop = mainHeight - 2;

            if (y >= bBot && y <= bTop) {
                // Taper under floating ledges
                double currentW = bWidth;
                double currentD = bDepth;
                double drop = y - bBot;

                if (drop < 5.0) {
                    double shrink = (5.0 - drop) * 0.7;
                    currentW = Math.max(0.5, currentW - shrink);
                    currentD = Math.max(0.5, currentD - shrink);
                    bCorner = Math.min(currentW, currentD) * 0.5;
                }

                if (isInsideRoundedRect(gx, gz, bCX, bCZ, currentW, currentD, bCorner)) {
                    result.inPillar = true;
                    result.topHeight = Math.max(result.topHeight, bTop);
                }
            }
        }

        return result;
    }

    private static BridgeResult getBridge(double gx, double gz, double cellSize, long seed) {
        BridgeResult result = new BridgeResult();
        result.onBridge = false;
        result.distToEdge = Double.MAX_VALUE;

        double cellX = gx / cellSize;
        double cellZ = gz / cellSize;
        int xi = (int) Math.floor(cellX);
        int zi = (int) Math.floor(cellZ);

        double[] cx = new double[9];
        double[] cz = new double[9];
        int[] ch = new int[9];
        int[] cXi = new int[9];
        int[] cZi = new int[9];
        int count = 0;

        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int zOffset = -1; zOffset <= 1; zOffset++) {
                int cxInt = xi + xOffset;
                int czInt = zi + zOffset;
                int h = hash(cxInt, czInt, seed);
                double rx = (double)(Math.abs(h) % 1000) / 1000.0;
                double rz = (double)(Math.abs(hash(cxInt, czInt, seed ^ 0x12345L)) % 1000) / 1000.0;
                cx[count] = (cxInt + rx) * cellSize;
                cz[count] = (czInt + rz) * cellSize;
                ch[count] = h;
                cXi[count] = cxInt;
                cZi[count] = czInt;
                count++;
            }
        }

        double bridgeWidth = 4.0;

        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                int dxGrid = Math.abs(cXi[i] - cXi[j]);
                int dzGrid = Math.abs(cZi[i] - cZi[j]);
                if (dxGrid + dzGrid != 1) continue;

                // Every pillar gets a bridge

                double dx = cx[j] - cx[i];
                double dz = cz[j] - cz[i];
                double lengthSq = dx * dx + dz * dz;
                double length = Math.sqrt(lengthSq);

                double h1 = getPillarHeight(ch[i]);
                double h2 = getPillarHeight(ch[j]);
                double R = 8.0; // rough pillar radius
                double effectiveLength = length - 2 * R;

                if (effectiveLength <= 4.0) continue; // touching

                double dh = Math.abs(h1 - h2);

                // Smoothstep's steepest point is 1.5 * (dh / L). Keep it under 0.8 so stairs never go up 2 blocks
                if (1.5 * dh > effectiveLength * 0.8) {
                    continue; // too steep
                }

                double perpX = -dz / length;
                double perpZ = dx / length;

                double t = ((gx - cx[i]) * dx + (gz - cz[i]) * dz) / lengthSq;
                t = Math.max(0.0, Math.min(1.0, t));

                // Slight sideways bend
                double bendAmt = Math.sin(t * Math.PI) * 4.0;

                double projX = cx[i] + t * dx - perpX * bendAmt;
                double projZ = cz[i] + t * dz - perpZ * bendAmt;

                double distToLine = Math.sqrt((gx - projX) * (gx - projX) + (gz - projZ) * (gz - projZ));

                if (distToLine < bridgeWidth) {
                    result.onBridge = true;
                    if (distToLine < result.distToEdge) {
                        result.distToEdge = distToLine;

                        double distFromStart = t * length;

                        double effT = 0.0;
                        if (distFromStart > R) {
                            effT = (distFromStart - R) / effectiveLength;
                            effT = Math.max(0.0, Math.min(1.0, effT));
                        }

                        double smoothT = effT * effT * (3 - 2 * effT);

                        // Flat bridges sag 10 blocks, steep ones less so the total slope stays below 1
                        double maxSafeSag = (effectiveLength - 1.5 * dh) / 3.15;
                        double actualSag = Math.min(10.0, Math.max(0.0, maxSafeSag));

                        double sag = Math.sin(effT * Math.PI) * actualSag;

                        double interpHeight = h1 + smoothT * (h2 - h1) - sag;

                        result.bridgeYTop = (int) Math.round(interpHeight);
                    }
                }
            }
        }
        return result;
    }

    public static void generateBlock(Chunk chunk, BlockPos.Mutable pos, int gx, int y, int gz, int botY, int topY) {
        int floorY = getFloorY(gx, gz);

        if (y < floorY) {
            chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
            return;
        } else if (y == floorY) {
            chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
            return;
        }

        // 45 gives enough small pillars to fill the gaps
        double cellSize = 45.0;
        VoronoiResult v = getVoronoi(gx, gz, cellSize, 999L);

        PillarCheck current = checkPillar(gx, y, gz, v, floorY);

        if (current.inPillar) {
            PillarCheck above = checkPillar(gx, y + 1, gz, v, floorY);

            if (!above.inPillar) {
                // Moss on top
                chunk.setBlockState(pos, Blocks.MOSS_BLOCK.getDefaultState(), 0);
            } else {
                int mossDrip = 1;
                if ((Math.abs(hash((int)gx, (int)gz, 111L)) % 100) < 60) {
                    mossDrip += (Math.abs(hash((int)gx, (int)gz, 222L)) % 4);
                }

                int strippedDrip = mossDrip;
                if ((Math.abs(hash((int)gx, (int)gz, 333L)) % 100) < 70) {
                    strippedDrip += (Math.abs(hash((int)gx, (int)gz, 444L)) % 6);
                }

                double distFromTop = current.topHeight - y;

                if (distFromTop < mossDrip) {
                    chunk.setBlockState(pos, Blocks.MOSS_BLOCK.getDefaultState(), 0);
                } else if (distFromTop < strippedDrip) {
                    chunk.setBlockState(pos, Blocks.STRIPPED_JUNGLE_WOOD.getDefaultState(), 0);
                } else {
                    // Stripped wood streaks
                    if ((Math.abs(hash((int)gx, (int)gz, 555L + (long)(y / 4.0))) % 100) < 15) {
                        chunk.setBlockState(pos, Blocks.STRIPPED_JUNGLE_WOOD.getDefaultState(), 0);
                    } else {
                        chunk.setBlockState(pos, Blocks.JUNGLE_PLANKS.getDefaultState(), 0);
                    }
                }
            }
            return;
        }

        BridgeResult bridge = getBridge(gx, gz, cellSize, 999L);
        if (bridge.onBridge && y >= bridge.bridgeYTop - 1 && y <= bridge.bridgeYTop) {
            if (y == bridge.bridgeYTop) {
                chunk.setBlockState(pos, Blocks.SPRUCE_PLANKS.getDefaultState(), 0);
            } else if (y == bridge.bridgeYTop - 1) {
                if (bridge.distToEdge <= 2.5) {
                    chunk.setBlockState(pos, Blocks.SPRUCE_PLANKS.getDefaultState(), 0);
                }
            }
            return;
        }

        chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
    }
}
