package net.unstablegeneration.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.unstablegeneration.FloatingFarlands;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * Block level terrain for the custom regions, including the Underworld below the Nether.
 * Amplified isn't handled here, it's done with density functions in overworld.json.
 */
@Mixin(NoiseChunkGenerator.class)
public class MixinNoiseChunkGenerator {

    @Inject(method = "getHeight", at = @At("HEAD"))
    private void unstableGen$beforeGetHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig, CallbackInfoReturnable<Integer> cir) {
        if (FloatingFarlands.contains(x)) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
        }
    }

    @Inject(method = "getHeight", at = @At("RETURN"))
    private void unstableGen$afterGetHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig, CallbackInfoReturnable<Integer> cir) {
        if (FloatingFarlands.contains(x)) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
        }
    }

    @Inject(method = "getColumnSample", at = @At("HEAD"))
    private void unstableGen$beforeGetColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig, CallbackInfoReturnable<VerticalBlockSample> cir) {
        if (FloatingFarlands.contains(x)) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
        }
    }

    @Inject(method = "getColumnSample", at = @At("RETURN"))
    private void unstableGen$afterGetColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig, CallbackInfoReturnable<VerticalBlockSample> cir) {
        if (FloatingFarlands.contains(x)) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
        }
    }

    private static long chunkHashDecay(int cx, int cz) {
        long h = (long) cx * 2654435761L ^ (long) cz * 2246822519L;
        h ^= h >>> 17; h *= 0xbf58476d1ce4e5b9L;
        h ^= h >>> 31; h *= 0x94d049bb133111ebL;
        return h ^ (h >>> 33);
    }

    /** Same as CherryFarlandsFunction.getChunkPillarTop. */
    private static double decayPillarTop(int cx, int cz) {
        long h = chunkHashDecay(cx, cz);
        double t = (double)(h & 0x7FFF_FFFFL) / (double)0x7FFF_FFFFL;
        return 200.0 + t * 30.0;
    }

    @Unique
    private static double unstableGen$grad3D(int hash, double x, double y, double z) {
        int h = hash & 15;
        double u = h < 8 ? x : y;
        double v = h < 4 ? y : h == 12 || h == 14 ? x : z;
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    @Unique
    private static double unstableGen$fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    @Unique
    private static double unstableGen$lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    @Unique
    private static int unstableGen$hashCoord3D(int x, int y, int z, long seed) {
        long h = seed;
        h ^= (long) x * 0x9E3779B97F4A7C15L;
        h ^= (long) y * 0x3F1A4E7B2C5D6E8FL;
        h ^= (long) z * 0x6C62272E07BB0142L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return (int) (h ^ (h >>> 31));
    }

    @Unique
    private static double unstableGen$noise3D(double x, double y, double z, long seed) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int zi = (int) Math.floor(z);
        double xf = x - xi;
        double yf = y - yi;
        double zf = z - zi;
        double u = unstableGen$fade(xf);
        double v = unstableGen$fade(yf);
        double w = unstableGen$fade(zf);

        double n000 = unstableGen$grad3D(unstableGen$hashCoord3D(xi,     yi,     zi,     seed), xf,     yf,     zf);
        double n100 = unstableGen$grad3D(unstableGen$hashCoord3D(xi + 1, yi,     zi,     seed), xf - 1, yf,     zf);
        double n010 = unstableGen$grad3D(unstableGen$hashCoord3D(xi,     yi + 1, zi,     seed), xf,     yf - 1, zf);
        double n110 = unstableGen$grad3D(unstableGen$hashCoord3D(xi + 1, yi + 1, zi,     seed), xf - 1, yf - 1, zf);
        double n001 = unstableGen$grad3D(unstableGen$hashCoord3D(xi,     yi,     zi + 1, seed), xf,     yf,     zf - 1);
        double n101 = unstableGen$grad3D(unstableGen$hashCoord3D(xi + 1, yi,     zi + 1, seed), xf - 1, yf,     zf - 1);
        double n011 = unstableGen$grad3D(unstableGen$hashCoord3D(xi,     yi + 1, zi + 1, seed), xf,     yf - 1, zf - 1);
        double n111 = unstableGen$grad3D(unstableGen$hashCoord3D(xi + 1, yi + 1, zi + 1, seed), xf - 1, yf - 1, zf - 1);

        double x00 = unstableGen$lerp(u, n000, n100);
        double x10 = unstableGen$lerp(u, n010, n110);
        double x01 = unstableGen$lerp(u, n001, n101);
        double x11 = unstableGen$lerp(u, n011, n111);

        double r0 = unstableGen$lerp(v, x00, x10);
        double r1 = unstableGen$lerp(v, x01, x11);

        return unstableGen$lerp(w, r0, r1);
    }

    @Unique
    private static void unstableGen$drawSpikeStep(Chunk c, int botY, int topY, int startX, int startZ,
                                                  double x, double y, double z, double coreR) {
        BlockPos.Mutable pos = new BlockPos.Mutable();

        if (coreR < 0.0) return;

        double effectiveCoreR = Math.max(0.75, coreR);
        double outerR = effectiveCoreR + 1.0;

        int minX = (int) Math.floor(x - outerR);
        int maxX = (int) Math.ceil(x + outerR);
        int minY = (int) Math.floor(y - outerR);
        int maxY = (int) Math.ceil(y + outerR);
        int minZ = (int) Math.floor(z - outerR);
        int maxZ = (int) Math.ceil(z + outerR);

        for (int by = minY; by <= maxY; by++) {
            if (by < botY || by > topY) continue;

            for (int bx = minX; bx <= maxX; bx++) {
                int localX = bx - startX;
                if (localX < 0 || localX >= 16) continue;

                for (int bz = minZ; bz <= maxZ; bz++) {
                    int localZ = bz - startZ;
                    if (localZ < 0 || localZ >= 16) continue;

                    double dx = bx - x;
                    double dy = by - y;
                    double dz = bz - z;
                    double dist = Math.abs(dx) + Math.abs(dy) + Math.abs(dz); // manhattan distance gives the octahedron shape

                    if (dist <= effectiveCoreR) {
                        pos.set(localX, by, localZ);
                        c.setBlockState(pos, Blocks.VERDANT_FROGLIGHT.getDefaultState(), 0);
                    } else if (dist <= outerR) {
                        pos.set(localX, by, localZ);
                        BlockState current = c.getBlockState(pos);
                        if (current.isAir() || current.isOf(Blocks.GREEN_STAINED_GLASS) || current.isOf(Blocks.WATER) || current.isOf(Blocks.LAVA)) {
                            c.setBlockState(pos, Blocks.GREEN_STAINED_GLASS.getDefaultState(), 0);
                        }
                    }
                }
            }
        }
    }

    @Unique
    private static void unstableGen$traceSpike(Chunk c, int botY, int topY, int startX, int startZ,
                                               double startX_g, double startY_g, double startZ_g,
                                               double startVx, double startVy, double startVz,
                                               double length, double baseRadius, double bendFactor, double theta,
                                               double[][] branchPositions, int branchCount, Random rand) {
        double x = startX_g;
        double y = startY_g;
        double z = startZ_g;

        double startVH = Math.sqrt(startVx * startVx + startVz * startVz);
        double pitch = Math.atan2(startVy, startVH);
        double yaw = theta;

        double ds = 0.25;
        int numSteps = (int) (length / ds);

        for (int step = 0; step <= numSteps; step++) {
            double s = step * ds;
            double pct = s / length;

            // Curve outwards
            pitch -= bendFactor * ds;

            double vH = Math.cos(pitch);
            double vy = Math.sin(pitch);
            double vx = Math.cos(yaw) * vH;
            double vz = Math.sin(yaw) * vH;

            x += vx * ds + (rand.nextDouble() - 0.5) * 0.15;
            y += vy * ds;
            z += vz * ds + (rand.nextDouble() - 0.5) * 0.15;

            double wobbleR = (rand.nextDouble() - 0.5) * 0.5;
            double coreR;
            if (pct < 0.8) {
                // Full thickness for the first 80%, then taper to a point
                coreR = baseRadius + wobbleR;
            } else {
                double taperPct = (pct - 0.8) / 0.2;
                coreR = baseRadius * (1.0 - taperPct) + wobbleR;
            }
            unstableGen$drawSpikeStep(c, botY, topY, startX, startZ, x, y, z, coreR);

            if (branchPositions != null && branchCount > 0) {
                for (int b = 0; b < branchCount; b++) {
                    double targetPct = 0.15 + b * 0.15;
                    int targetStep = (int) (targetPct * length / ds);
                    if (step == targetStep) {
                        branchPositions[b][0] = x;
                        branchPositions[b][1] = y;
                        branchPositions[b][2] = z;
                    }
                }
            }
        }
    }

    @Inject(method = "populateNoise", at = @At("RETURN"), cancellable = true)
    private void unstableGen$populateNoise(Blender blender, NoiseConfig noiseConfig,
            StructureAccessor structureAccessor, Chunk chunk,
            CallbackInfoReturnable<CompletableFuture<Chunk>> cir) {
        int bottomY = chunk.getBottomY();

        cir.setReturnValue(cir.getReturnValue().thenApply(c -> {
            int botY = c.getBottomY();
            int topY = botY + c.getHeight() - 1;

            // Underworld
            if (botY <= -100) {
                BlockPos.Mutable pos = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = c.getPos().getStartX() + x;
                        int gz = c.getPos().getStartZ() + z;

                        double noise = GreatSeaTerrain.noise2D(gx / 120.0, gz / 120.0, 1111L) * 15.0
                                     + GreatSeaTerrain.noise2D(gx / 60.0, gz / 60.0, 2222L) * 5.0
                                     + GreatSeaTerrain.noise2D(gx / 20.0, gz / 20.0, 3333L) * 2.0;
                        int surfY = -150 + (int) noise;

                        // Clear the gap between the Nether bedrock and the Underworld
                        int s1 = Math.max(botY, -512);
                        int e1 = Math.min(topY, -1);
                        for (int y = s1; y <= e1; y++) {
                            pos.set(x, y, z);
                            if (!c.getBlockState(pos).isAir())
                                c.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                        }

                        // Large soul sand areas, rare
                        double hugeSoulNoise = GreatSeaTerrain.noise2D(gx / 800.0, gz / 800.0, 5555L);
                        boolean isHugeSoulLand = hugeSoulNoise > 0.65;

                        // Smaller soul sand patches
                        double patchNoise1 = GreatSeaTerrain.noise2D(gx / 60.0, gz / 60.0, 4444L);
                        double patchNoise2 = GreatSeaTerrain.noise2D(gx / 15.0, gz / 15.0, 4445L);
                        double combinedPatchNoise = (patchNoise1 * 0.7) + (patchNoise2 * 0.3);
                        boolean isLocalPatch = combinedPatchNoise > 0.35;

                        // Mycelium patches
                        double mycNoise = GreatSeaTerrain.noise2D(gx / 40.0, gz / 40.0, 9999L);
                        boolean isMycelium = mycNoise > 0.75;

                        boolean soul = isHugeSoulLand || isLocalPatch;
                        BlockState base;
                        if (isMycelium) {
                            base = Blocks.MYCELIUM.getDefaultState();
                        } else if (soul) {
                            base = Blocks.SOUL_SAND.getDefaultState();
                        } else {
                            base = Blocks.MUD.getDefaultState();
                        }

                        int s2 = Math.max(botY, -512);
                        int e2 = Math.min(topY, surfY);
                        for (int y = s2; y <= e2; y++) {
                            pos.set(x, y, z);

                            // Bedrock floor
                            if (y <= -508) {
                                c.setBlockState(pos, Blocks.BEDROCK.getDefaultState(), 0);
                                continue;
                            }

                            boolean isCave = false;
                            if (y > -480) {
                                boolean isSpaghetti = false;
                                boolean isCheese = false;

                                // Caves don't open to the surface
                                if (y < surfY - 8) {
                                    // Spaghetti caves
                                    double t1 = unstableGen$noise3D(gx / 30.0, y / 25.0, gz / 30.0, 7777L);
                                    double t2 = unstableGen$noise3D(gx / 30.0, y / 25.0, gz / 30.0, 8888L);
                                    isSpaghetti = Math.abs(t1) + Math.abs(t2) < 0.12;

                                    // Cheese caves
                                    double cheese = unstableGen$noise3D(gx / 60.0, y / 40.0, gz / 60.0, 9999L);
                                    isCheese = cheese > 0.65;
                                }

                                // Ravines
                                double ravineNoise = GreatSeaTerrain.noise2D(gx / 120.0, gz / 120.0, 1234L);
                                double ravineMask = Math.abs(ravineNoise);

                                double rCenterY = -280 + GreatSeaTerrain.noise2D(gx / 150.0, gz / 150.0, 2345L) * 120;
                                double rHeight = 50 + GreatSeaTerrain.noise2D(gx / 80.0, gz / 80.0, 3456L) * 30;

                                double yDist = Math.abs(y - rCenterY) / rHeight;
                                boolean isRavine = false;
                                if (yDist < 1.0) {
                                    // Narrower at the top and bottom
                                    double rWidth = 0.04 * (1.0 - yDist * yDist);
                                    // Rough walls
                                    double rWiggle = unstableGen$noise3D(gx / 20.0, y / 20.0, gz / 20.0, 4567L) * 0.015;
                                    if (ravineMask + rWiggle < rWidth) {
                                        isRavine = true;
                                    }
                                }

                                isCave = isSpaghetti || isCheese || isRavine;
                            }

                            if (isCave) {
                                c.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                            } else {
                                c.setBlockState(pos, base, 0);
                            }
                        }

                        // Flowers on mycelium
                        if (isMycelium && surfY >= botY && surfY < topY) {
                            pos.set(x, surfY, z);
                            if (c.getBlockState(pos).isOf(Blocks.MYCELIUM)) {
                                pos.set(x, surfY + 1, z);
                                if (c.getBlockState(pos).isAir()) {
                                    long flowerHash = (long) gx * 567891L ^ (long) gz * 987654L;
                                    Random fRand = new Random(flowerHash);
                                    if (fRand.nextDouble() < 0.15) {
                                        BlockState flower = fRand.nextBoolean()
                                                ? Blocks.DANDELION.getDefaultState()
                                                : Blocks.POPPY.getDefaultState();
                                        c.setBlockState(pos, flower, 0);
                                    }
                                }
                            }
                        }

                        // Leafless oaks in the Underworld Oak biome
                        double oakNoise = GreatSeaTerrain.noise2D(gx / 300.0, gz / 300.0, 9999L);
                        boolean isUnderworldOak = oakNoise > 0.65;
                        if (isUnderworldOak && surfY >= botY && surfY < topY) {
                            long treeHash = (long) gx * 0x123456789ABCDEFL ^ (long) gz * 0xFEDCBA987654321L;
                            treeHash ^= treeHash >>> 15;
                            if ((Math.abs(treeHash) % 100) < 12) {
                                int trunkHeight = 4 + (int)(Math.abs(treeHash >> 3) % 4); // 4 to 7
                                for (int ty = 1; ty <= trunkHeight; ty++) {
                                    int treeY = surfY + ty;
                                    if (treeY <= topY) {
                                        pos.set(x, treeY, z);
                                        c.setBlockState(pos, Blocks.OAK_LOG.getDefaultState(), 0);
                                    }
                                }
                            }
                        }
                    }
                }

                // Green crystals
                int startX = c.getPos().getStartX();
                int startZ = c.getPos().getStartZ();
                long worldSeed = UnstableGenerationMod.CACHED_SERVER != null ? UnstableGenerationMod.CACHED_SERVER.getOverworld().getSeed() : 0L;
                int cx = Math.floorDiv(startX, 16);
                int cz = Math.floorDiv(startZ, 16);

                for (int dcx = -4; dcx <= 4; dcx++) {
                    for (int dcz = -4; dcz <= 4; dcz++) {
                        int ncx = cx + dcx;
                        int ncz = cz + dcz;

                        long chunkSeed = worldSeed ^ ((long) ncx * 31298711L) ^ ((long) ncz * 116129781L) ^ 8888L;
                        Random rand = new Random(chunkSeed);

                        if (rand.nextDouble() < 0.005) { // 0.5% of chunks
                            int tcX = ncx * 16 + 2 + rand.nextInt(12);
                            int tcZ = ncz * 16 + 2 + rand.nextInt(12);

                            double noiseVal = GreatSeaTerrain.noise2D(tcX / 120.0, tcZ / 120.0, 1111L) * 15.0
                                            + GreatSeaTerrain.noise2D(tcX / 60.0, tcZ / 60.0, 2222L) * 5.0
                                            + GreatSeaTerrain.noise2D(tcX / 20.0, tcZ / 20.0, 3333L) * 2.0;
                            int tcY = -150 + (int) noiseVal;

                            // Main spine
                            double mainL = 36.0 + rand.nextDouble() * 24.0; // 36 to 60
                            double mainRadius = 3.5 + rand.nextDouble() * 2.0;
                            double mainBend = 0.01 + rand.nextDouble() * 0.01;
                            double mainTheta = rand.nextDouble() * 2.0 * Math.PI;

                            // Mostly vertical, leaning out a bit
                            double startVx = Math.cos(mainTheta) * (0.1 + rand.nextDouble() * 0.1);
                            double startVy = 0.9 + rand.nextDouble() * 0.1;
                            double startVz = Math.sin(mainTheta) * (0.1 + rand.nextDouble() * 0.1);
                            double vLen = Math.sqrt(startVx * startVx + startVy * startVy + startVz * startVz);
                            startVx /= vLen; startVy /= vLen; startVz /= vLen;

                            unstableGen$traceSpike(c, botY, topY, startX, startZ, tcX, tcY - 3, tcZ, startVx, startVy, startVz, mainL, mainRadius, mainBend, mainTheta, null, 0, rand);

                            // Smaller crystals around the base
                            int branchCount = 3 + rand.nextInt(4); // 3 to 6
                            for (int b = 0; b < branchCount; b++) {
                                double bX = tcX + (rand.nextDouble() - 0.5) * 8.0;
                                double bY = tcY - 4 + (rand.nextDouble() - 0.5) * 3.0;
                                double bZ = tcZ + (rand.nextDouble() - 0.5) * 8.0;

                                double bL = mainL * (0.3 + rand.nextDouble() * 0.3);
                                double bR = mainRadius * (0.4 + rand.nextDouble() * 0.3);
                                double bBend = 0.01 + rand.nextDouble() * 0.02;
                                double bTheta = rand.nextDouble() * 2.0 * Math.PI;

                                // These lean outwards more
                                double bVx = Math.cos(bTheta) * (0.5 + rand.nextDouble() * 0.4);
                                double bVy = 0.4 + rand.nextDouble() * 0.3;
                                double bVz = Math.sin(bTheta) * (0.5 + rand.nextDouble() * 0.4);
                                double bLenSq = Math.sqrt(bVx * bVx + bVy * bVy + bVz * bVz);
                                bVx /= bLenSq; bVy /= bLenSq; bVz /= bLenSq;

                                unstableGen$traceSpike(c, botY, topY, startX, startZ, bX, bY, bZ, bVx, bVy, bVz, bL, bR, bBend, bTheta, null, 0, rand);
                            }
                        }
                    }
                }
            }

            // Clearing pass past 12.55M
            int sX = c.getPos().getStartX();
            int sZ = c.getPos().getStartZ();
            if (Math.max(Math.abs(sX), Math.abs(sZ)) >= 12550000) {
                BlockPos.Mutable clrPos = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = sX + x;
                        int gz = sZ + z;

                        if (Math.max(Math.abs(gx), Math.abs(gz)) < 12550821) continue;

                        // Great Sea
                        if (gx >= 12801940 && gx < 12802100) continue;

                        // Floating Void Islands
                        if (gx >= 12900000 && gx <= 12950000) continue;

                        // Floating Farlands keeps its water and lava
                        if (FloatingFarlands.contains(gx)) continue;

                        for (int y = botY; y <= topY; y++) {
                            clrPos.set(x, y, z);
                            BlockState bs = c.getBlockState(clrPos);
                            if (bs.isOf(Blocks.WATER) || bs.isOf(Blocks.LAVA)) {
                                c.setBlockState(clrPos, Blocks.AIR.getDefaultState(), 0);
                            }
                        }
                    }
                }
            }

            // Copied zone
            {
                int uwStartX = c.getPos().getStartX();
                int uwStartZ = c.getPos().getStartZ();
                if (botY == -64 && topY >= 319 && uwStartZ + 15 <= -50_000) {
                    BlockPos.Mutable uwPos = new BlockPos.Mutable();
                    boolean inPartingZone = uwStartZ < -55_000;

                    for (int x = 0; x < 16; x++) {
                        int gx = uwStartX + x;
                        for (int z = 0; z < 16; z++) {
                            int gz = uwStartZ + z;

                            // Parting zone, islands with void between them
                            boolean solid = true;
                            if (inPartingZone) {
                                double depth = Math.max(0.0, -(gz + 55_000));
                                double gapScale = 80.0 + Math.sqrt(depth) * 0.40;
                                double inx = (double)gx / gapScale;
                                double inz = (double)gz / gapScale;
                                double combined = (GreatSeaTerrain.noise2D(inx, inz, 0x1234L)
                                                + GreatSeaTerrain.noise2D(inx * 2.1, inz * 2.1, 0x5678L) * 0.5
                                                + GreatSeaTerrain.noise2D(inx * 4.3, inz * 4.3, 0x9ABCL) * 0.25) / 1.75;
                                solid = combined > (0.42 + Math.min(0.26, depth * 0.0000025));
                            }

                            for (int y = botY; y <= topY; y++) {
                                uwPos.set(x, y, z);
                                if (!c.getBlockState(uwPos).isAir()) {
                                    c.setBlockState(uwPos, Blocks.AIR.getDefaultState(), 0);
                                }
                            }
                            if (!solid) continue; // void

                            // Around Y 62 to 78
                            double sn1 = GreatSeaTerrain.noise2D((double)gx / 110.0, (double)gz / 110.0, 0x2468L);
                            double sn2 = GreatSeaTerrain.noise2D((double)gx / 32.0,  (double)gz / 32.0,  0xACE1L) * 0.3;
                            int uwSurfY = (int)(62.0 + (sn1 + sn2) * 12.0);

                            for (int y = botY; y <= uwSurfY; y++) {
                                uwPos.set(x, y, z);
                                long uh = ((long)gx * 31 + y) * 0x9E3779B97F4A7C15L ^ (long)gz * 0x6C62272E07BB0142L;
                                uh = (uh ^ (uh >>> 30)) * 0xBF58476D1CE4E5B9L;
                                int uv = (int)((uh >>> 20) & 0xFL);
                                BlockState fillBlock;
                                if      (uv == 0) fillBlock = Blocks.CRACKED_DEEPSLATE_BRICKS.getDefaultState();
                                else if (uv == 1) fillBlock = Blocks.CHISELED_DEEPSLATE.getDefaultState();
                                else if (uv == 2) fillBlock = Blocks.DEEPSLATE_TILES.getDefaultState();
                                else if (uv == 3) fillBlock = Blocks.COBBLED_DEEPSLATE.getDefaultState();
                                else              fillBlock = Blocks.DEEPSLATE_BRICKS.getDefaultState();
                                c.setBlockState(uwPos, fillBlock, 0);
                            }

                            // About 12% grey wool
                            long surfHash = (long)gx * 0x9E3779B97F4A7C15L ^ (long)gz * 0x6C62272E07BB0142L;
                            surfHash = (surfHash ^ (surfHash >>> 30)) * 0xBF58476D1CE4E5B9L;
                            uwPos.set(x, uwSurfY, z);
                            c.setBlockState(uwPos, ((surfHash & 0xFFF) < 491)
                                ? Blocks.GRAY_WOOL.getDefaultState()
                                : Blocks.DEEPSLATE_BRICKS.getDefaultState(), 0);

                            // One crack origin per 3x3
                            long crackH = ((long)(gx / 3) * 0x9E3779B97F4A7C15L ^ (long)(gz / 3) * 0x6C62272E07BB0142L) * 0x517CC1B727220A95L;
                            double crackR = ((crackH >>> 4) & 0xFFFFL) / 65535.0;
                            if (crackR < (inPartingZone ? 0.968 : 0.880)) continue;

                            // 1 = verdant froglight and light blue glass, 2 = purple glass
                            int cType = (((crackH >>> 20) & 0xFFFFL) / 65535.0 < 0.80) ? 1 : 2;

                            // 2 or 3 blocks deep
                            int crackDepth = 2 + (int)(((long)gx * 7 ^ (long)gz * 13) & 1L);
                            for (int d = 0; d < crackDepth; d++) {
                                uwPos.set(x, uwSurfY - d, z);
                                if (d < crackDepth - 1) {
                                    c.setBlockState(uwPos, Blocks.AIR.getDefaultState(), 0);
                                } else {
                                    if (cType == 1) {
                                        c.setBlockState(uwPos, Blocks.VERDANT_FROGLIGHT.getDefaultState(), 0);
                                        if (uwSurfY - d + 1 <= uwSurfY) {
                                            uwPos.set(x, uwSurfY - d + 1, z);
                                            c.setBlockState(uwPos, Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState(), 0);
                                        }
                                    } else {
                                        c.setBlockState(uwPos, Blocks.PURPLE_STAINED_GLASS.getDefaultState(), 0);
                                    }
                                }
                            }

                            // Extend diagonally 2 to 5 blocks
                            int crackLen = 2 + (int)(((long)gx * 3 ^ (long)gz * 5) & 3L);
                            int uwDx = (((long)gx ^ (long)(gz + 1)) & 1L) == 0 ? 1 : -1;
                            int uwDz2 = (((long)(gx + 1) ^ (long)gz) & 1L) == 0 ? 1 : -1;
                            for (int l = 1; l <= crackLen; l++) {
                                int nx2 = x + uwDx * l;
                                int nz2 = z + uwDz2 * l;
                                if (nx2 < 0 || nx2 >= 16 || nz2 < 0 || nz2 >= 16) break;
                                int ngx = gx + uwDx * l;
                                int ngz = gz + uwDz2 * l;
                                double nsn1 = GreatSeaTerrain.noise2D((double)ngx / 110.0, (double)ngz / 110.0, 0x2468L);
                                double nsn2 = GreatSeaTerrain.noise2D((double)ngx / 32.0,  (double)ngz / 32.0,  0xACE1L) * 0.3;
                                int nSurf = (int)(62.0 + (nsn1 + nsn2) * 12.0);
                                uwPos.set(nx2, nSurf, nz2);
                                if (!c.getBlockState(uwPos).isAir()) {
                                    c.setBlockState(uwPos, Blocks.AIR.getDefaultState(), 0);
                                }
                                if (l == 1) {
                                    uwPos.set(nx2, nSurf - 1, nz2);
                                    c.setBlockState(uwPos, cType == 1
                                        ? Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState()
                                        : Blocks.PURPLE_STAINED_GLASS.getDefaultState(), 0);
                                }
                            }
                        }
                    }
                }
            }

            // Beyond Farlands and Furtherlands
            int startX = c.getPos().getStartX();
            int startZ = c.getPos().getStartZ();
            int endX = c.getPos().getEndX();
            int endZ = c.getPos().getEndZ();

            if (startX >= 12802100 || startZ >= 17550821 || endX >= 12802100 || endZ >= 17550821) {
                BlockPos.Mutable pos = new BlockPos.Mutable();

                int modStartX = ((startX % 512) + 512) % 512;
                int modStartZ = ((startZ % 512) + 512) % 512;

                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = startX + x;
                        int gz = startZ + z;

                        // Not in the Floating Void Islands
                        if (gx >= 12900000 && gx <= 12950000) continue;

                        if (gx >= 13302100 || gz >= 22550821) {
                            // Furtherlands clusters
                            int cx = ((gx % 512) + 512) % 512;
                            int cz = ((gz % 512) + 512) % 512;

                            if (cx < 128 && cz < 128) {
                                // 6 apart, same as Beyond Farlands
                                int mx = ((gx % 6) + 6) % 6;
                                int mz = ((gz % 6) + 6) % 6;
                                for (int y = botY; y <= topY; y++) {
                                    pos.set(x, y, z);
                                    if (y <= 252) {
                                        int my = ((y % 6) + 6) % 6;
                                        if (mx == 0 && my == 0 && mz == 0) {
                                            c.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                        } else {
                                            if (!c.getBlockState(pos).isAir()) c.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                        }
                                    } else {
                                        if (!c.getBlockState(pos).isAir()) c.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                    }
                                }
                            } else {
                                for (int y = botY; y <= topY; y++) {
                                    pos.set(x, y, z);
                                    if (!c.getBlockState(pos).isAir()) c.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                }
                            }
                        } else if (gx >= 12802100 || gz >= 17550821) {
                            // Beyond Farlands grid
                            int dx = gx - 12802100;
                            int dz = gz - 17550821;
                            int maxDist = Math.max(Math.max(0, dx), Math.max(0, dz));
                            int zoneIndex = maxDist / 250;
                            double cellSizeD = 6.0 * Math.pow(1.5, zoneIndex);
                            int spacing = (int) Math.min(cellSizeD, 1_000_000.0);

                            // X spacing is always 6
                            int mx = ((dx % 6) + 6) % 6;
                            int mz = ((dz % spacing) + spacing) % spacing;
                            for (int y = botY; y <= topY; y++) {
                                pos.set(x, y, z);
                                int my = (((y - 102) % spacing) + spacing) % spacing;
                                if (mx == 0 && my == 0 && mz == 0) {
                                    c.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                } else {
                                    if (!c.getBlockState(pos).isAir()) {
                                        c.setBlockState(pos, Blocks.AIR.getDefaultState(), 0);
                                    }
                                }
                            }
                        }
                    }
                }

                // Furtherlands desert pyramids
                if (Math.max(Math.abs(startX), Math.abs(startZ)) >= 22550821) {
                    if (modStartX == 64 && modStartZ == 64) {
                        long clusterX = startX >= 0 ? startX / 512 : (startX - 511) / 512;
                        long clusterZ = startZ >= 0 ? startZ / 512 : (startZ - 511) / 512;
                        Random rnd = new Random(clusterX * 31298711L ^ clusterZ * 116129781L);

                        if (rnd.nextFloat() < 0.05f) {
                            int px = startX + 8;
                            int pz = startZ + 8;
                            UnstableGenerationMod.SERVER_TASKS.offer(() -> {
                                MinecraftServer server = UnstableGenerationMod.CACHED_SERVER;
                                if (server != null) {
                                    ServerWorld w = server.getWorld(World.OVERWORLD);
                                    if (w != null) {
                                        String cmd = String.format("place structure minecraft:desert_pyramid %d 253 %d", px, pz);
                                        try {
                                            server.getCommandManager().getDispatcher().execute(cmd, server.getCommandSource().withWorld(w).withSilent());
                                        } catch (Exception e) {
                                            UnstableGenerationMod.LOGGER.error("Failed to place pyramid", e);
                                        }
                                    }
                                }
                            });
                        }
                    }
                }
            }

            // Grasshills, 12,630,000 to 12,640,000
            if (startX >= 12630000 && startX < 12640000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = startX + x;
                        int gz = startZ + z;

                        for (int y = topY; y >= botY; y--) {
                            pos2.set(x, y, z);
                            BlockState bs = c.getBlockState(pos2);

                            if (!bs.isAir() && !bs.isOf(Blocks.WATER) && !bs.isOf(Blocks.LAVA)) {
                                pos2.set(x, y + 1, z);
                                BlockState above = (y == topY) ? Blocks.AIR.getDefaultState() : c.getBlockState(pos2);
                                boolean isExposed = above.isAir();
                                pos2.set(x, y, z);

                                if (isExposed && bs.isOf(Blocks.STONE)) {
                                    c.setBlockState(pos2, Blocks.GRASS_BLOCK.getDefaultState(), 0);

                                    long h = (long) gx * 73856093L ^ (long) y * 19349663L ^ (long) gz * 83492791L;
                                    double rand = (double) (h & 0x7FFF_FFFFL) / (double) 0x7FFF_FFFFL;

                                    if (rand < 0.02) { // flowers
                                        pos2.set(x, y + 1, z);
                                        c.setBlockState(pos2, (rand < 0.01) ? Blocks.DANDELION.getDefaultState() : Blocks.POPPY.getDefaultState(), 0);
                                    }

                                    for (int dy = 1; dy <= 3; dy++) {
                                        if (y - dy >= botY) {
                                            pos2.set(x, y - dy, z);
                                            if (c.getBlockState(pos2).isOf(Blocks.STONE)) {
                                                c.setBlockState(pos2, Blocks.DIRT.getDefaultState(), 0);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sandhills, 12,640,000 to 12,642,000
            if (startX >= 12640000 && startX < 12642000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = startX + x;
                        int gz = startZ + z;

                        // Thin dunes
                        double n1 = GreatSeaTerrain.noise2D(gx / 70.0, gz / 70.0, 1234L);
                        double n2 = GreatSeaTerrain.noise2D(gx / 35.0, gz / 35.0, 5678L);
                        double n3 = GreatSeaTerrain.noise2D(gx / 15.0, gz / 15.0, 9012L);

                        // Ridged noise for sharp crests
                        double ridge1 = 1.0 - Math.abs(n1);
                        double ridge2 = 1.0 - Math.abs(n2);
                        double ridge3 = 1.0 - Math.abs(n3);

                        // The power makes the ridges thinner
                        double ridgeCombined = Math.pow(ridge1, 1.5) * 65.0 + Math.pow(ridge2, 1.5) * 20.0 + ridge3 * 8.0;
                        int surfY = 64 + (int) ridgeCombined;

                        for (int y = topY; y >= botY; y--) {
                            pos2.set(x, y, z);
                            if (y <= surfY) {
                                if (y == surfY) {
                                    c.setBlockState(pos2, Blocks.SAND.getDefaultState(), 0);
                                } else if (y >= surfY - 4) {
                                    c.setBlockState(pos2, Blocks.SANDSTONE.getDefaultState(), 0);
                                } else {
                                    c.setBlockState(pos2, Blocks.STONE.getDefaultState(), 0);
                                }
                            } else {
                                if (!c.getBlockState(pos2).isAir() && !c.getBlockState(pos2).isOf(Blocks.WATER)) {
                                    c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                                }
                            }
                        }
                    }
                }
            }

            // Sand Farlands, 12,642,000 to 12,645,000
            if (startX >= 12642000 && startX < 12645000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        for (int y = topY; y >= botY; y--) {
                            pos2.set(x, y, z);
                            BlockState bs = c.getBlockState(pos2);

                            if (bs.isOf(Blocks.STONE)) {
                                pos2.set(x, y + 1, z);
                                BlockState above = (y == topY) ? Blocks.AIR.getDefaultState() : c.getBlockState(pos2);
                                pos2.set(x, y, z);

                                if (above.isAir()) {
                                    c.setBlockState(pos2, Blocks.SAND.getDefaultState(), 0);
                                } else {
                                    c.setBlockState(pos2, Blocks.SANDSTONE.getDefaultState(), 0);
                                }
                            } else if (bs.isOf(Blocks.GRASS_BLOCK) || bs.isOf(Blocks.DIRT)) {
                                // Replace vanilla dirt and grass with sand
                                pos2.set(x, y + 1, z);
                                BlockState above = (y == topY) ? Blocks.AIR.getDefaultState() : c.getBlockState(pos2);
                                pos2.set(x, y, z);

                                if (above.isAir()) {
                                    c.setBlockState(pos2, Blocks.SAND.getDefaultState(), 0);
                                } else {
                                    c.setBlockState(pos2, Blocks.SANDSTONE.getDefaultState(), 0);
                                }
                            }
                        }
                    }
                }
            }

            // Chunklands: fix aquifers and paint the surface
            if (startX >= 12650000 && startX < 12800500) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = startX + x;
                        int gz = startZ + z;

                        int cx = Math.floorDiv(gx, 16);
                        int cz = Math.floorDiv(gz, 16);

                        long h = (long) cx * 2654435761L ^ (long) cz * 2246822519L;
                        h ^= h >>> 17; h *= 0xbf58476d1ce4e5b9L;
                        h ^= h >>> 31; h *= 0x94d049bb133111ebL;
                        h ^= h >>> 33;

                        int biomeIdx = (int) (Math.abs(h) % 20);

                        BlockState topBlock   = Blocks.GRASS_BLOCK.getDefaultState();
                        BlockState underBlock = Blocks.DIRT.getDefaultState();

                        if (biomeIdx == 8)                { topBlock = Blocks.SAND.getDefaultState();     underBlock = Blocks.SANDSTONE.getDefaultState(); } else if (biomeIdx == 9 || biomeIdx == 19) { topBlock = Blocks.RED_SAND.getDefaultState(); underBlock = Blocks.TERRACOTTA.getDefaultState(); } else if (biomeIdx == 5 || biomeIdx == 6)  { topBlock = Blocks.SNOW_BLOCK.getDefaultState(); underBlock = Blocks.DIRT.getDefaultState(); } else if (biomeIdx == 17)          { topBlock = Blocks.MYCELIUM.getDefaultState(); underBlock = Blocks.DIRT.getDefaultState(); }

                        for (int y = topY; y >= botY; y--) {
                            pos2.set(x, y, z);
                            BlockState bs = c.getBlockState(pos2);

                            if (!bs.isAir() && !bs.isOf(Blocks.WATER)) {
                                pos2.set(x, y + 1, z);
                                BlockState above = (y == topY)
                                        ? Blocks.AIR.getDefaultState() : c.getBlockState(pos2);
                                boolean isExposed = above.isAir() || above.isOf(Blocks.WATER);
                                pos2.set(x, y, z);

                                if (isExposed && bs.isOf(Blocks.STONE)) {
                                    c.setBlockState(pos2, topBlock, 0);
                                    for (int dy = 1; dy <= 2; dy++) {
                                        if (y - dy >= botY) {
                                            pos2.set(x, y - dy, z);
                                            if (c.getBlockState(pos2).isOf(Blocks.STONE))
                                                c.setBlockState(pos2, underBlock, 0);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Decay: blocks fade out and spread apart from 12,800,000 to 12,802,000
            if (startX >= 12800000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();

                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = startX + x;
                        int gz = startZ + z;

                        // Ocean, up to where Beyond Farlands starts
                        if (gx >= 12_801_940 && gx < 12_802_100) {
                            for (int y = topY; y >= botY; y--) {
                                pos2.set(x, y, z);
                                if (y >= 60 && y <= 62) {
                                    c.setBlockState(pos2, Blocks.WATER.getDefaultState(), 0);
                                } else {
                                    BlockState bs = c.getBlockState(pos2);
                                    if (!bs.isAir())
                                        c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                                }
                            }
                            continue;
                        }
                        // Already done by the grid pass
                        if (gx >= 12_802_100) continue;

                        // 0 at 12,800,800, 1 at 12,802,000
                        double fadeAlpha = (gx - 12_800_800.0) / (12_802_000.0 - 12_800_800.0);
                        fadeAlpha = Math.max(0.0, Math.min(1.0, fadeAlpha));

                        // Cells grow from 1 to 32 so the remaining blocks end up further apart
                        double cellSizeD = Math.pow(32.0, fadeAlpha);
                        int cellSize = Math.max(1, (int) cellSizeD);

                        // Surface blocks of the source chunk (cx=799999)
                        int cxDecay = 799_999;
                        int czDecay = Math.floorDiv(gz, 16);
                        long hd = (long) cxDecay * 2654435761L ^ (long) czDecay * 2246822519L;
                        hd ^= hd >>> 17; hd *= 0xbf58476d1ce4e5b9L;
                        hd ^= hd >>> 31; hd *= 0x94d049bb133111ebL;
                        hd ^= hd >>> 33;
                        int biomeIdx = (int) (Math.abs(hd) % 20);
                        BlockState topBlock  = Blocks.GRASS_BLOCK.getDefaultState();
                        BlockState fillBlock = Blocks.STONE.getDefaultState();
                        if (biomeIdx == 8)                         { topBlock = Blocks.SAND.getDefaultState();      fillBlock = Blocks.SANDSTONE.getDefaultState(); } else if (biomeIdx == 9 || biomeIdx == 19)  { topBlock = Blocks.RED_SAND.getDefaultState(); fillBlock = Blocks.TERRACOTTA.getDefaultState(); } else if (biomeIdx == 5 || biomeIdx == 6)   { topBlock = Blocks.SNOW_BLOCK.getDefaultState(); } else if (biomeIdx == 17)                   { topBlock = Blocks.MYCELIUM.getDefaultState(); }

                        // Rebuild the source chunk's terrain
                        int repeatedX = 12_799_984 + (gx & 15);

                        double tH = (double)(hd & 0x7FFF_FFFFL) / (double)0x7FFF_FFFFL;
                        double pillarTop = 200.0 + tH * 30.0;

                        // Same values as getChunklandsDensity
                        double rand1 = (double)((hd       & 0xFFFFL)) / 65535.0;
                        double rand2 = (double)(((hd>>16) & 0xFFFFL)) / 65535.0;
                        double rand3 = (double)(((hd>>32) & 0xFFFFL)) / 65535.0;
                        double rand4 = (double)(((hd>>48) & 0xFFFFL)) / 65535.0;

                        double f1 = 0.04 + rand1 * 0.06,  a1 = 4.0  + rand2 * 15.0;
                        double f2 = 0.15 + rand3 * 0.1,   a2 = 1.0  + rand4 * 5.0;
                        double px1 = rand2*100.0, pz1 = rand3*100.0;
                        double px2 = rand4*100.0, pz2 = rand1*100.0;

                        double tNoise = a1 * Math.sin((repeatedX+px1)*f1) * Math.cos((gz+pz1)*f1)
                                      + a2 * Math.sin((repeatedX+px2)*f2) * Math.cos((gz+pz2)*f2);

                        int archetype = (int)(rand1 * 5.0);
                        if      (archetype == 0) { tNoise *= 0.3; } else if (archetype == 1) { tNoise = tNoise * 2.5 + 5.0; } else if (archetype == 2) { tNoise = -Math.abs(tNoise) * 2.0; } else if (archetype == 3) { tNoise *= 1.2; } else {
                            double f3 = 0.4 + rand1*0.2, a3 = 3.0 + rand2*3.0;
                            tNoise += a3 * Math.sin((repeatedX+px1)*f3) * Math.cos((gz+pz1)*f3);
                        }

                        double terrainHeight = pillarTop + tNoise;

                        // Every 3rd chunk on Z slopes down
                        int localZ   = gz - czDecay * 16;
                        int patternZ = Math.floorMod(czDecay, 3);
                        if (patternZ == 2) {
                            terrainHeight -= (15 - localZ) * 2.5;
                        }

                        // Trees are skipped in MixinChunkGenerator

                        // Second pass: fade and surface
                        double steepness = fadeAlpha * fadeAlpha * 2.5;

                        boolean prevWasTop = false;
                        for (int y = topY; y >= botY; y--) {
                            pos2.set(x, y, z);
                            BlockState bs = c.getBlockState(pos2);

                            // No lava here
                            if (bs.isOf(Blocks.LAVA)) {
                                c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                                prevWasTop = false;
                                continue;
                            }

                            boolean inTerrain = (y <= (int) terrainHeight);
                            if (!inTerrain) {
                                if (!bs.isAir()) c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                                prevWasTop = false;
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

                            // Chance to survive is 1 at a node and drops with distance. Steepness grows slowly so
                            // there's no hard cut
                            double survivalProb = Math.max(0.0, 1.0 - chebDist * steepness);

                            // Per-block hash so it doesn't look striped
                            long bh = (long) gx * 73856093L ^ (long) y * 19349663L ^ (long) gz * 83492791L;
                            bh ^= bh >>> 16; bh *= 0x85ebca6bL;
                            bh ^= bh >>> 13; bh *= 0xc2b2ae35L;
                            bh ^= bh >>> 16;
                            double rand = (double)(bh & 0x7FFF_FFFFL) / (double)0x7FFF_FFFFL;

                            if (rand >= survivalProb) {
                                c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                                prevWasTop = false;
                            } else {
                                if (!prevWasTop) {
                                    c.setBlockState(pos2, topBlock, 0);
                                    prevWasTop = true;
                                } else {
                                    c.setBlockState(pos2, fillBlock, 0);
                                }
                            }
                        }
                    }
                }
            }

            // Furtherlands: vanilla surface rules leave grass on spike tips and floating snow, fix both
            int flStartZ = c.getPos().getStartZ();
            int flEndZ   = c.getPos().getEndZ();
            if (flEndZ <= -17550000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        // Highest solid block
                        int topSolid = Integer.MIN_VALUE;
                        for (int y = topY; y >= botY; y--) {
                            pos2.set(x, y, z);
                            BlockState bs = c.getBlockState(pos2);
                            if (!bs.isAir() && !bs.isOf(Blocks.WATER) && !bs.isOf(Blocks.LAVA)) {
                                topSolid = y;
                                break;
                            }
                        }
                        if (topSolid == Integer.MIN_VALUE) continue; // empty column

                        pos2.set(x, topSolid, z);
                        c.setBlockState(pos2, Blocks.SNOW_BLOCK.getDefaultState(), 0);

                        // Clear whatever is left floating above it
                        for (int y = topSolid + 1; y <= topY; y++) {
                            pos2.set(x, y, z);
                            BlockState bs = c.getBlockState(pos2);
                            if (bs.isOf(Blocks.SNOW)
                             || bs.isOf(Blocks.SNOW_BLOCK)
                             || bs.isOf(Blocks.ICE)
                             || bs.isOf(Blocks.PACKED_ICE)
                             || bs.isOf(Blocks.BLUE_ICE)
                             || !bs.isAir()) {
                                c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                            }
                        }
                    }
                }
            }

            // Spokelands
            if (startZ >= 12552000 && startZ < 12600000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = c.getPos().getStartX() + x;
                        int gz = startZ + z;

                        // Flowerfield
                        if (gz >= 12552000 && gz < 12555000) {
                            for (int y = topY; y >= botY; y--) {
                                pos2.set(x, y, z);
                                BlockState bs = c.getBlockState(pos2);

                                if (bs.isOf(Blocks.WATER)) {
                                    c.setBlockState(pos2, Blocks.STONE.getDefaultState(), 0);
                                    bs = Blocks.STONE.getDefaultState();
                                }

                                if (!bs.isAir()) {
                                    pos2.set(x, y + 1, z);
                                    BlockState above = (y == topY) ? Blocks.AIR.getDefaultState() : c.getBlockState(pos2);
                                    boolean isExposed = above.isAir();
                                    pos2.set(x, y, z);

                                    if (isExposed && bs.isOf(Blocks.STONE)) {
                                        c.setBlockState(pos2, Blocks.MOSS_BLOCK.getDefaultState(), 0);

                                        if (c.getBlockState(pos2).isOf(Blocks.MOSS_BLOCK)) {
                                            long fh = (long) gx * 31298711L ^ (long) gz * 116129781L;
                                            double frand = (double) (Math.abs(fh) % 100) / 100.0;
                                            if (frand < 0.60) {
                                                pos2.set(x, y + 1, z);
                                                BlockState flower;
                                                if (frand < 0.20) flower = Blocks.OXEYE_DAISY.getDefaultState();
                                                else if (frand < 0.40) flower = Blocks.ALLIUM.getDefaultState();
                                                else flower = Blocks.DANDELION.getDefaultState();
                                                c.setBlockState(pos2, flower, 0);
                                            }
                                        }

                                        for (int dy = 1; dy <= 3; dy++) {
                                            if (y - dy >= botY) {
                                                pos2.set(x, y - dy, z);
                                                if (c.getBlockState(pos2).isOf(Blocks.STONE)) {
                                                    c.setBlockState(pos2, Blocks.DIRT.getDefaultState(), 0);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        // Wartsfield
                        if (gz >= 12556000 && gz < 12558000) {
                            for (int y = topY; y >= botY; y--) {
                                pos2.set(x, y, z);
                                BlockState bs = c.getBlockState(pos2);

                                if (bs.isOf(Blocks.WATER)) {
                                    c.setBlockState(pos2, Blocks.STONE.getDefaultState(), 0);
                                    bs = Blocks.STONE.getDefaultState();
                                }

                                if (!bs.isAir()) {
                                    pos2.set(x, y + 1, z);
                                    BlockState above = (y == topY) ? Blocks.AIR.getDefaultState() : c.getBlockState(pos2);
                                    boolean isExposed = above.isAir();
                                    pos2.set(x, y, z);

                                    if (isExposed && bs.isOf(Blocks.STONE)) {
                                        double netherrackNoise = Math.sin(gx * 0.1) * Math.sin(gz * 0.1);
                                        if (netherrackNoise > 0.4) {
                                            c.setBlockState(pos2, Blocks.NETHERRACK.getDefaultState(), 0);
                                        } else {
                                            c.setBlockState(pos2, Blocks.CRIMSON_NYLIUM.getDefaultState(), 0);
                                            pos2.set(x, y + 1, z);
                                            long rh = (long) gx * 31298711L ^ (long) gz * 116129781L;
                                            double rrand = (double) (Math.abs(rh) % 100) / 100.0;
                                            if (rrand < 0.60) {
                                                c.setBlockState(pos2, Blocks.CRIMSON_ROOTS.getDefaultState(), 0);
                                            }
                                            pos2.set(x, y, z);
                                        }

                                        for (int dy = 1; dy <= 3; dy++) {
                                            if (y - dy >= botY) {
                                                pos2.set(x, y - dy, z);
                                                if (c.getBlockState(pos2).isOf(Blocks.STONE)) {
                                                    c.setBlockState(pos2, Blocks.NETHERRACK.getDefaultState(), 0);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Copied Farlands
            if (startX >= 12_550_000 && startX < 12_570_000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();

                // 4 chunks per section
                int section = Math.floorMod(Math.floorDiv(startZ, 64), 4); // 0 dark oak, 1 birch, 2 plains, 3 spruce

                // Remove water and lava
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        for (int y = botY; y <= topY; y++) {
                            pos2.set(x, y, z);
                            BlockState bs = c.getBlockState(pos2);
                            if (bs.isOf(Blocks.WATER) || bs.isOf(Blocks.LAVA)) {
                                c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                            }
                        }
                    }
                }

                // Highest solid block per column
                int[][] topYMap = new int[16][16];
                int chunkMaxY = botY;
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        topYMap[x][z] = botY - 1;
                        for (int y = topY; y >= botY; y--) {
                            if (!c.getBlockState(pos2.set(x, y, z)).isAir()) {
                                topYMap[x][z] = y;
                                if (y > chunkMaxY) chunkMaxY = y;
                                break;
                            }
                        }
                    }
                }

                // Every 10 blocks on Z, cut 5 deep notches into the ridge. Thick ridges keep their center, thin
                // ones get cut all the way through
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gz = startZ + z;
                        if (Math.floorMod(gz, 10) < 5) {
                            int y0 = topYMap[x][z];
                            if (y0 < botY + 15) continue;

                            // Distance to the west and east edge
                            int distWest = 0;
                            for (int dx = 1; dx <= 4; dx++) {
                                int nx = Math.floorMod(x - dx, 16);
                                if (topYMap[nx][z] >= y0 - 3) {
                                    distWest++;
                                } else {
                                    break;
                                }
                            }

                            int distEast = 0;
                            for (int dx = 1; dx <= 4; dx++) {
                                int nx = Math.floorMod(x + dx, 16);
                                if (topYMap[nx][z] >= y0 - 3) {
                                    distEast++;
                                } else {
                                    break;
                                }
                            }

                            int edgeDist = Math.min(distWest, distEast);
                            if (edgeDist < 3) {
                                for (int dy = 0; dy < 5; dy++) {
                                    c.setBlockState(pos2.set(x, y0 - dy, z), Blocks.AIR.getDefaultState(), 0);
                                }
                                // Grass floor
                                int floorY = y0 - 5;
                                pos2.set(x, floorY, z);
                                if (!c.getBlockState(pos2).isAir()) {
                                    c.setBlockState(pos2, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                    for (int dy = 1; dy <= 3; dy++) {
                                        pos2.set(x, floorY - dy, z);
                                        if (!c.getBlockState(pos2).isAir()) {
                                            c.setBlockState(pos2, Blocks.DIRT.getDefaultState(), 0);
                                        }
                                    }
                                }

                                // Dirt on the walls next to the notch
                                for (int dy = 0; dy < 5; dy++) {
                                    int cy = y0 - dy;
                                    for (int[] dir : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                                        int nx = x + dir[0];
                                        int nz = z + dir[1];
                                        if (nx >= 0 && nx < 16 && nz >= 0 && nz < 16) {
                                            pos2.set(nx, cy, nz);
                                            BlockState adj = c.getBlockState(pos2);
                                            if (!adj.isAir() && !adj.isOf(Blocks.GRASS_BLOCK)) {
                                                c.setBlockState(pos2, Blocks.DIRT.getDefaultState(), 0);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Trees on the lower shelf, every 8 blocks on Z
                int[] treeZPositions = {3, 11};
                for (int tz : treeZPositions) {
                    int bestTx = -1;
                    int bestTreeSurfY = -1;
                    int bestAirGap = 0;
                    int bestStability = -1;

                    for (int tx = 1; tx <= 14; tx++) {
                        for (int y = chunkMaxY - 4; y >= botY + 15; y--) {
                            pos2.set(tx, y, tz);
                            if (!c.getBlockState(pos2).isAir() && c.getBlockState(pos2.set(tx, y + 1, tz)).isAir()) {
                                int floorY = y;
                                int airGap = 0;
                                for (int ay = floorY + 1; ay <= Math.min(topY, floorY + 14); ay++) {
                                    if (c.getBlockState(pos2.set(tx, ay, tz)).isAir()) {
                                        airGap++;
                                    } else {
                                        break;
                                    }
                                }

                                if (airGap >= 5) {
                                    int stability = 0;
                                    for (int dx = -1; dx <= 1; dx++) {
                                        int nx = tx + dx;
                                        if (nx >= 0 && nx < 16) {
                                            if (!c.getBlockState(pos2.set(nx, floorY, tz)).isAir() ||
                                                !c.getBlockState(pos2.set(nx, floorY - 1, tz)).isAir()) {
                                                stability++;
                                            }
                                        }
                                    }

                                    if (stability >= 2) {
                                        if (stability > bestStability || (stability == bestStability && airGap > bestAirGap)) {
                                            bestStability = stability;
                                            bestAirGap = airGap;
                                            bestTx = tx;
                                            bestTreeSurfY = floorY;
                                        }
                                    }
                                }
                                break;
                            }
                        }
                    }

                    if (bestTx != -1) {
                        int tx = bestTx;
                        int treeSurfY = bestTreeSurfY;

                        // Grass around the trunk
                        for (int dx = -1; dx <= 2; dx++) {
                            for (int dz = -1; dz <= 2; dz++) {
                                int bx = tx + dx;
                                int bz = tz + dz;
                                if (bx >= 0 && bx < 16 && bz >= 0 && bz < 16) {
                                    pos2.set(bx, treeSurfY, bz);
                                    if (!c.getBlockState(pos2).isAir()) {
                                        c.setBlockState(pos2, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                                        pos2.set(bx, treeSurfY - 1, bz);
                                        if (!c.getBlockState(pos2).isAir()) {
                                            c.setBlockState(pos2, Blocks.DIRT.getDefaultState(), 0);
                                        }
                                    }
                                }
                            }
                        }

                        if (section == 0) {
                            // Dark oak
                            int trunkHeight = Math.min(5, Math.max(4, bestAirGap - 2));
                            BlockState log = Blocks.DARK_OAK_LOG.getDefaultState();
                            BlockState leaves = Blocks.DARK_OAK_LEAVES.getDefaultState();

                            // 2x2 trunk
                            for (int ty = 1; ty <= trunkHeight; ty++) {
                                int y = treeSurfY + ty;
                                if (y > topY) break;
                                c.setBlockState(pos2.set(tx, y, tz), log, 0);
                                c.setBlockState(pos2.set(tx + 1, y, tz), log, 0);
                                c.setBlockState(pos2.set(tx, y, tz + 1), log, 0);
                                c.setBlockState(pos2.set(tx + 1, y, tz + 1), log, 0);
                            }

                            // Canopy, only placed into air
                            int topTrunk = treeSurfY + trunkHeight;
                            for (int lx = -2; lx <= 3; lx++) {
                                for (int lz = -2; lz <= 3; lz++) {
                                    for (int ly = -1; ly <= 1; ly++) {
                                        int bx = tx + lx;
                                        int bz = tz + lz;
                                        int by = topTrunk + ly;
                                        if (bx < 0 || bx >= 16 || bz < 0 || bz >= 16 || by > topY || by < botY) continue;
                                        if (ly == 1 && (lx == -2 || lx == 3 || lz == -2 || lz == 3)) continue;
                                        if (ly == -1 && (lx == -2 || lx == 3) && (lz == -2 || lz == 3)) continue;
                                        if (c.getBlockState(pos2.set(bx, by, bz)).isAir()) {
                                            c.setBlockState(pos2, leaves, 0);
                                        }
                                    }
                                }
                            }
                        } else if (section == 1) {
                            // Birch
                            int trunkHeight = Math.min(6, Math.max(5, bestAirGap - 2));
                            BlockState log = Blocks.BIRCH_LOG.getDefaultState();
                            BlockState leaves = Blocks.BIRCH_LEAVES.getDefaultState();

                            for (int ty = 1; ty <= trunkHeight; ty++) {
                                int y = treeSurfY + ty;
                                if (y > topY) break;
                                c.setBlockState(pos2.set(tx, y, tz), log, 0);
                            }

                            int topTrunk = treeSurfY + trunkHeight;
                            for (int lx = -2; lx <= 2; lx++) {
                                for (int lz = -2; lz <= 2; lz++) {
                                    for (int ly = -2; ly <= 1; ly++) {
                                        int bx = tx + lx;
                                        int bz = tz + lz;
                                        int by = topTrunk + ly;
                                        if (bx < 0 || bx >= 16 || bz < 0 || bz >= 16 || by > topY || by < botY) continue;
                                        if (lx == 0 && lz == 0 && ly <= 0) continue;
                                        if (Math.abs(lx) == 2 && Math.abs(lz) == 2 && (ly == 1 || ly == -2)) continue;
                                        if (c.getBlockState(pos2.set(bx, by, bz)).isAir()) {
                                            c.setBlockState(pos2, leaves, 0);
                                        }
                                    }
                                }
                            }
                        } else if (section == 2) {
                            // Oak
                            int trunkHeight = Math.min(5, Math.max(4, bestAirGap - 2));
                            BlockState log = Blocks.OAK_LOG.getDefaultState();
                            BlockState leaves = Blocks.OAK_LEAVES.getDefaultState();

                            for (int ty = 1; ty <= trunkHeight; ty++) {
                                int y = treeSurfY + ty;
                                if (y > topY) break;
                                c.setBlockState(pos2.set(tx, y, tz), log, 0);
                            }

                            int topTrunk = treeSurfY + trunkHeight;
                            for (int lx = -2; lx <= 2; lx++) {
                                for (int lz = -2; lz <= 2; lz++) {
                                    for (int ly = -1; ly <= 1; ly++) {
                                        int bx = tx + lx;
                                        int bz = tz + lz;
                                        int by = topTrunk + ly;
                                        if (bx < 0 || bx >= 16 || bz < 0 || bz >= 16 || by > topY || by < botY) continue;
                                        if (lx == 0 && lz == 0 && ly <= 0) continue;
                                        if (Math.abs(lx) == 2 && Math.abs(lz) == 2 && ly == 1) continue;
                                        if (c.getBlockState(pos2.set(bx, by, bz)).isAir()) {
                                            c.setBlockState(pos2, leaves, 0);
                                        }
                                    }
                                }
                            }
                        } else {
                            // Spruce
                            int trunkHeight = Math.min(7, Math.max(5, bestAirGap - 2));
                            BlockState log = Blocks.SPRUCE_LOG.getDefaultState();
                            BlockState leaves = Blocks.SPRUCE_LEAVES.getDefaultState();

                            for (int ty = 1; ty <= trunkHeight; ty++) {
                                int y = treeSurfY + ty;
                                if (y > topY) break;
                                c.setBlockState(pos2.set(tx, y, tz), log, 0);
                            }

                            int topTrunk = treeSurfY + trunkHeight;
                            for (int ly = -3; ly <= 1; ly++) {
                                int rad = (ly == 1) ? 0 : ((ly == 0 || ly == -2) ? 1 : 2);
                                for (int lx = -rad; lx <= rad; lx++) {
                                    for (int lz = -rad; lz <= rad; lz++) {
                                        int bx = tx + lx;
                                        int bz = tz + lz;
                                        int by = topTrunk + ly;
                                        if (bx < 0 || bx >= 16 || bz < 0 || bz >= 16 || by > topY || by < botY) continue;
                                        if (lx == 0 && lz == 0 && ly <= 0) continue;
                                        if (c.getBlockState(pos2.set(bx, by, bz)).isAir()) {
                                            c.setBlockState(pos2, leaves, 0);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Repeating Farlands, 12,580,000 to 12,600,000
            if (startX >= 12_580_000 && startX < 12_600_000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();

                // Biome depends on the chunk
                int cz = Math.floorDiv(startZ, 16);
                long hz = (long) cz * 2654435761L;
                hz ^= hz >>> 17; hz *= 0xbf58476d1ce4e5b9L;
                hz ^= hz >>> 31; hz *= 0x94d049bb133111ebL;
                hz ^= hz >>> 33;
                int biomeSlot = (int)(Math.abs(hz) % 5); // 0 birch, 1 cherry, 2 dark oak, 3 plains, 4 snow

                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gz = startZ + z;

                        // The valley in the middle sits 10 blocks lower
                        boolean inValley = Math.abs(gz) < 64;
                        int surfY = inValley ? 246 : 256;

                        for (int y = botY; y <= topY; y++) {
                            pos2.set(x, y, z);
                            if (!c.getBlockState(pos2).isAir())
                                c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                        }

                        // One layer every 20 blocks
                        for (int y = botY; y <= surfY; y++) {
                            pos2.set(x, y, z);
                            int depth = surfY - y;
                            int cycle = depth % 20;

                            if (cycle == 0) {
                                c.setBlockState(pos2, Blocks.GRASS_BLOCK.getDefaultState(), 0);
                            } else if (cycle == 1 || cycle == 2) {
                                c.setBlockState(pos2, Blocks.DIRT.getDefaultState(), 0);
                            } else if (cycle == 3 || cycle == 4) {
                                c.setBlockState(pos2, Blocks.STONE.getDefaultState(), 0);
                            }
                        }

                        // Snow on the top layer
                        if (!inValley && biomeSlot == 4) {
                            pos2.set(x, surfY + 1, z);
                            c.setBlockState(pos2, Blocks.SNOW.getDefaultState(), 0);
                        }
                    }
                }

                // One tree in the middle of each side chunk, on every layer
                boolean chunkInValley = Math.abs(startZ + 8) < 64;
                if (!chunkInValley) {
                    int treeX = 8;
                    int treeZ = 8;
                    int baseSurfY = 256;

                    for (int layerSurfY = baseSurfY; layerSurfY >= botY + 20; layerSurfY -= 20) {
                        int treeSurfY = layerSurfY + 1;

                        int trunkHeight;
                        BlockState logBlock;
                        BlockState leafBlock;

                        // Only the top layer uses the chunk's biome, the rest are oak
                        if (layerSurfY == baseSurfY) {
                            switch (biomeSlot) {
                                case 0: // Birch
                                    trunkHeight = 6;
                                    logBlock  = Blocks.BIRCH_LOG.getDefaultState();
                                    leafBlock = Blocks.BIRCH_LEAVES.getDefaultState();
                                    break;
                                case 1: // Cherry
                                    trunkHeight = 5;
                                    logBlock  = Blocks.CHERRY_LOG.getDefaultState();
                                    leafBlock = Blocks.CHERRY_LEAVES.getDefaultState();
                                    break;
                                case 2: // Dark oak
                                    trunkHeight = 5;
                                    logBlock  = Blocks.DARK_OAK_LOG.getDefaultState();
                                    leafBlock = Blocks.DARK_OAK_LEAVES.getDefaultState();
                                    break;
                                case 3: // Oak
                                    trunkHeight = 5;
                                    logBlock  = Blocks.OAK_LOG.getDefaultState();
                                    leafBlock = Blocks.OAK_LEAVES.getDefaultState();
                                    break;
                                default: // Spruce
                                    trunkHeight = 7;
                                    logBlock  = Blocks.SPRUCE_LOG.getDefaultState();
                                    leafBlock = Blocks.SPRUCE_LEAVES.getDefaultState();
                                    break;
                            }
                        } else {
                            trunkHeight = 5;
                            logBlock  = Blocks.OAK_LOG.getDefaultState();
                            leafBlock = Blocks.OAK_LEAVES.getDefaultState();
                        }

                        for (int ty = 0; ty < trunkHeight; ty++) {
                            if (treeSurfY + ty > topY) continue;
                            pos2.set(treeX, treeSurfY + ty, treeZ);
                            c.setBlockState(pos2, logBlock, 0);
                        }

                        // Canopy
                        int topTrunk = treeSurfY + trunkHeight;
                        for (int lx = -2; lx <= 2; lx++) {
                            for (int lz = -2; lz <= 2; lz++) {
                                for (int ly = -2; ly <= 1; ly++) {
                                    int bx = treeX + lx;
                                    int bz = treeZ + lz;
                                    int by = topTrunk + ly;
                                    if (bx < 0 || bx >= 16 || bz < 0 || bz >= 16) continue;
                                    if (by > topY || by < botY) continue;
                                    if (lx == 0 && lz == 0 && ly < 0) continue; // trunk
                                    int dist = Math.abs(lx) + Math.abs(ly) + Math.abs(lz);
                                    if (dist <= 4) {
                                        pos2.set(bx, by, bz);
                                        if (c.getBlockState(pos2).isAir())
                                            c.setBlockState(pos2, leafBlock, 0);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating Void Islands, 12,900,000 to 12,950,000
            if (startX >= 12_900_000 && startX <= 12_950_000) {
                BlockPos.Mutable pos2 = new BlockPos.Mutable();
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int gx = startX + x;
                        if (gx >= 12_900_000 && gx <= 12_950_000) {
                            for (int y = botY; y < -50; y++) {
                                pos2.set(x, y, z);
                                if (!c.getBlockState(pos2).isAir()) {
                                    c.setBlockState(pos2, Blocks.AIR.getDefaultState(), 0);
                                }
                            }
                        }
                    }
                }
            }

            return c;
        }));

        // Everything else is left to vanilla and overworld.json
    }
}
