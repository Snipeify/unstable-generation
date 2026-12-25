package net.unstablegeneration;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;

import java.util.Random;

/** Palm trees, dead bushes, stone patches and cleanup for the Great Sea, runs after the normal features. */
public final class GreatSeaDecorator {

    private static final int PALM_SPACING = 150;

    private GreatSeaDecorator() {
    }

    public static void decorate(Chunk chunk) {
        int startX = chunk.getPos().getStartX();
        int startZ = chunk.getPos().getStartZ();
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                GreatSeaTerrain.Column column = GreatSeaTerrain.column(startX + x, startZ + z);
                if (column != null && column.isFullyShaped()) {
                    cleanColumn(chunk, pos, column, startX + x, startZ + z);
                }
            }
        }

        int minCellX = Math.floorDiv(startX - PalmTree.REACH, PALM_SPACING);
        int maxCellX = Math.floorDiv(startX + 15 + PalmTree.REACH, PALM_SPACING);
        int minCellZ = Math.floorDiv(startZ - PalmTree.REACH, PALM_SPACING);
        int maxCellZ = Math.floorDiv(startZ + 15 + PalmTree.REACH, PALM_SPACING);
        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                placePalm(chunk, cellX, cellZ);
            }
        }
    }

    private static void cleanColumn(Chunk chunk, BlockPos.Mutable pos, GreatSeaTerrain.Column column, int x, int z) {
        int surfaceY = column.surfaceY();
        int localX = x & 15;
        int localZ = z & 15;

        // The slopes are bare sand, coral and seagrass only grow on the sea floor
        if (column.isFlooded() && column.shore > -GreatSeaTerrain.SLOPE_WIDTH) {
            for (int y = surfaceY; y <= GreatSeaTerrain.WATER_Y + 1; y++) {
                if (isSeaPlant(chunk.getBlockState(pos.set(localX, y, localZ)))) {
                    chunk.setBlockState(pos, y > GreatSeaTerrain.WATER_Y ? Blocks.AIR.getDefaultState()
                            : y > surfaceY ? Blocks.WATER.getDefaultState()
                            : Blocks.SAND.getDefaultState(), 0);
                }
            }
        }

        BlockState top = chunk.getBlockState(pos.set(localX, surfaceY, localZ));
        if (top.isOf(Blocks.GRAVEL) || top.isOf(Blocks.CLAY) || top.isOf(Blocks.DIRT) || top.isOf(Blocks.GRASS_BLOCK)) {
            chunk.setBlockState(pos, Blocks.SAND.getDefaultState(), 0);
        }

        if (isStonePatch(x, z, column.shore)) {
            for (int y = surfaceY; y > surfaceY - 8; y--) {
                BlockState state = chunk.getBlockState(pos.set(localX, y, localZ));
                if (state.isOf(Blocks.SAND) || state.isOf(Blocks.SANDSTONE)) {
                    chunk.setBlockState(pos, Blocks.STONE.getDefaultState(), 0);
                }
            }
        } else if (column.shore > GreatSeaTerrain.CREST && hash(x, z) % 260 == 0
                && chunk.getBlockState(pos.set(localX, surfaceY, localZ)).isOf(Blocks.SAND)
                && chunk.getBlockState(pos.set(localX, surfaceY + 1, localZ)).isAir()) {
            chunk.setBlockState(pos, Blocks.DEAD_BUSH.getDefaultState(), 0);
        }
    }

    /** Steep spots where the sand slid off. Not close to the crest. */
    private static boolean isStonePatch(int x, int z, double shore) {
        return Math.abs(shore - GreatSeaTerrain.CREST) > 90.0
                && GreatSeaTerrain.noise2D(x / 130.0, z / 130.0, 8080L) > 0.18
                && GreatSeaTerrain.steepness(x, z) > 1.0 + GreatSeaTerrain.noise2D(x / 9.0, z / 9.0, 8081L) * 0.15;
    }

    private static int hash(int x, int z) {
        return (x * 73856093 ^ z * 19349663) >>> 1;
    }

    private static boolean isSeaPlant(BlockState state) {
        return state.isOf(Blocks.SEAGRASS) || state.isOf(Blocks.TALL_SEAGRASS)
                || state.isOf(Blocks.KELP) || state.isOf(Blocks.KELP_PLANT)
                || state.isOf(Blocks.SEA_PICKLE)
                || state.isIn(BlockTags.CORALS) || state.isIn(BlockTags.WALL_CORALS)
                || state.isIn(BlockTags.CORAL_BLOCKS);
    }

    private static void placePalm(Chunk chunk, int cellX, int cellZ) {
        Random random = new Random(cellX * 341873128712L + cellZ * 132897987541L);
        random.nextLong();
        if (random.nextDouble() > 0.9) return;

        int baseX = cellX * PALM_SPACING + random.nextInt(PALM_SPACING);
        int baseZ = cellZ * PALM_SPACING + random.nextInt(PALM_SPACING);
        if (Math.abs(baseX - chunk.getPos().getCenterX()) > 8 + PalmTree.REACH
                || Math.abs(baseZ - chunk.getPos().getCenterZ()) > 8 + PalmTree.REACH) return;

        GreatSeaTerrain.Column column = GreatSeaTerrain.column(baseX, baseZ);
        if (column == null || !column.isFullyShaped() || column.shore < GreatSeaTerrain.CREST - 6.0) return;

        // Every chunk the palm touches places its own part
        int baseY = column.surfaceY() + 1;
        BlockState log = Blocks.JUNGLE_LOG.getDefaultState();
        BlockState leaves = Blocks.JUNGLE_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true);
        new PalmTree(random).forEach((x, y, z, isLog) ->
                place(chunk, baseX + x, baseY + y, baseZ + z, isLog ? log : leaves));
    }

    private static void place(Chunk chunk, int x, int y, int z, BlockState state) {
        if (x >> 4 != chunk.getPos().x || z >> 4 != chunk.getPos().z) return;

        BlockPos pos = new BlockPos(x, y, z);
        BlockState current = chunk.getBlockState(pos);
        if (current.isAir() || current.isReplaceable() || current.isOf(Blocks.DEAD_BUSH)
                || state.isOf(Blocks.JUNGLE_LOG) && current.isOf(Blocks.SAND)) {
            chunk.setBlockState(pos, state, 0);
        }
    }
}
