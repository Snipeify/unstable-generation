package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record CherryFarlandsFunction(DensityFunction input) implements DensityFunction {

    public static final MapCodec<CherryFarlandsFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("input").forGetter(CherryFarlandsFunction::input)
            ).apply(instance, CherryFarlandsFunction::new)
    );

    public static final CodecHolder<CherryFarlandsFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    @Override
    public double sample(NoisePos pos) {
        int x = pos.blockX();
        int y = pos.blockY();
        int z = pos.blockZ();

        // Floating Farlands is plain vanilla terrain
        if (x >= 12_570_000 && x < 12_573_000) {
            boolean prev = UnstableGenerationMod.DISABLE_FARLANDS.get();
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
            double result = input.sample(pos);
            UnstableGenerationMod.DISABLE_FARLANDS.set(prev);
            return result;
        }

        if (x >= 12_575_000 && x < 12_580_000) {
            return getSpikesDensity(x, y, z);
        } else if (x >= 12_600_000 && x < 12_630_000) {
            double height = getCherryHeight(x, z);
            return (height - y) * 2.0;
        } else if (x >= 12_630_000 && x < 12_640_000) {
            return getGrasshillsDensity(x, y, z);
        } else if (x >= 12_640_000 && x < 12_642_000) {
            return getSandhillsDensity(x, y, z);
        } else if (x >= 12_642_000 && x < 12_645_000) {
            return input.sample(pos);
        } else if (x >= 12_645_000 && x < 12_650_000) {
            return getGrasschunksDensity(pos, x, y, z);
        } else if (x >= 12_650_000 && x < 12_800_000) {
            // Chunklands: one tall pillar per chunk, each with its own biome
            return getChunklandsDensity(x, y, z);
        } else if (x >= 12_800_000 && x < 12_802_100) {
            return getDecayFarlandsDensity(x, y, z);
        } else if (x >= 12_802_100) {
            return -2000.0;
        }

        // Flat plains (also the Flowerfield base)
        if (x >= 2_000_000 && x < 12_550_000) {
            double height = getFlatPlainsHeight(x, z);
            double flatDensity = (height - y) * 2.0;
            if (x < 2_000_200) {
                double t = Math.max(0.0, (x - 2_000_000.0) / 200.0);
                return (1.0 - t) * input.sample(pos) + t * flatDensity;
            }
            return flatDensity;
        }

        return input.sample(pos);
    }

    public static double getFlatPlainsHeight(int x, int z) {
        double bulkyHills1 = Math.sin(x * 0.01) * Math.sin(z * 0.01) * 16.0;
        double bulkyHills2 = Math.cos(x * 0.02) * Math.cos(z * 0.02) * 8.0;
        double mediumHills = Math.sin(x * 0.035 + 1.0) * Math.cos(z * 0.035 + 2.0) * 5.0;
        double smallHills = Math.cos(x * 0.07) * Math.sin(z * 0.07) * 2.0;
        double ridges = Math.sin(x * 0.1) * Math.cos(z * 0.1) * 0.5;

        double baseHeight = 75.0 + bulkyHills1 + bulkyHills2 + mediumHills + smallHills + ridges;

        double blendX = (x - 2_000_000.0) / 200.0;
        if (blendX < 1.0) {
            blendX = Math.max(0.0, blendX);
            baseHeight = 65.0 * (1.0 - blendX) + baseHeight * blendX;
        }
        return baseHeight;
    }

    // Chunklands

    /** Hash for a chunk position. */
    private static long chunkHash(int cx, int cz) {
        long h = (long) cx * 2654435761L ^ (long) cz * 2246822519L;
        h ^= h >>> 17;
        h *= 0xbf58476d1ce4e5b9L;
        h ^= h >>> 31;
        h *= 0x94d049bb133111ebL;
        return h ^ (h >>> 33);
    }

    /** Top of the chunk's pillar, 200 to 230. */
    private static double getChunkPillarTop(int cx, int cz) {
        long h = chunkHash(cx, cz);
        double t = (double) (h & 0x7FFF_FFFFL) / (double) 0x7FFF_FFFFL;
        return 200.0 + t * 30.0;
    }

    private double getChunklandsDensity(int x, int y, int z) {
        int cx = Math.floorDiv(x, 16);
        int cz = Math.floorDiv(z, 16);

        double pillarTop = getChunkPillarTop(cx, cz);

        long h = chunkHash(cx, cz);

        double rand1 = ((h & 0xFFFF) / 65535.0);
        double rand2 = (((h >> 16) & 0xFFFF) / 65535.0);
        double rand3 = (((h >> 32) & 0xFFFF) / 65535.0);
        double rand4 = (((h >> 48) & 0xFFFF) / 65535.0);

        double f1 = 0.04 + rand1 * 0.06;
        double a1 = 4.0 + rand2 * 15.0;

        double f2 = 0.15 + rand3 * 0.1;
        double a2 = 1.0 + rand4 * 5.0;

        double px1 = rand2 * 100.0;
        double pz1 = rand3 * 100.0;
        double px2 = rand4 * 100.0;
        double pz2 = rand1 * 100.0;

        double noise = a1 * Math.sin((x + px1) * f1) * Math.cos((z + pz1) * f1)
                     + a2 * Math.sin((x + px2) * f2) * Math.cos((z + pz2) * f2);

        // Each chunk gets one of five terrain types
        int archetype = (int)(rand1 * 5.0);
        switch (archetype) {
            case 0:
                // plains
                noise *= 0.3;
                break;
            case 1:
                // mountains
                noise *= 2.5;
                noise += 5.0;
                break;
            case 2:
                // valleys / canyons
                noise = -Math.abs(noise) * 2.0;
                break;
            case 3:
                // rolling hills
                noise *= 1.2;
                break;
            case 4:
                // spiky
                double f3 = 0.4 + rand1 * 0.2;
                double a3 = 3.0 + rand2 * 3.0;
                noise += a3 * Math.sin((x + px1) * f3) * Math.cos((z + pz1) * f3);
                break;
        }

        return ((pillarTop + noise) - y) * 2.0;
    }

    private double getCherryHeight(int x, int z) {
        // Warp the coordinates twice so the grid corners don't look square
        double warp1X = Math.sin(z * 0.07) * 9.0 + Math.cos(z * 0.031) * 5.0;
        double warp1Z = Math.cos(x * 0.07) * 9.0 + Math.sin(x * 0.031) * 5.0;
        double warp2X = Math.sin((z + warp1Z) * 0.19) * 4.5;
        double warp2Z = Math.cos((x + warp1X) * 0.19) * 4.5;

        double dx = x + warp1X + warp2X;
        double dz = z + warp1Z + warp2Z;

        // 5 block grid of small platforms
        double platformSize = 5.0;
        double cellX = Math.floor(dx / platformSize) * platformSize;
        double cellZ = Math.floor(dz / platformSize) * platformSize;

        // Sample at the cell center so each platform is one height
        double nx = cellX * 0.018;
        double nz = cellZ * 0.018;

        double e = 1.00 * Math.sin(nx * 1.00) * Math.cos(nz * 1.00)
                 + 0.60 * Math.sin(nx * 2.30 + 1.7) * Math.cos(nz * 2.30 + 1.7)
                 + 0.35 * Math.sin(nx * 5.10 + 0.9) * Math.cos(nz * 5.10 + 0.9)
                 + 0.20 * Math.sin(nx * 9.70 + 2.3) * Math.cos(nz * 9.70 + 2.3);
        // roughly -1 to 1
        e = e / 2.15;

        // Base height 82, +/- 45
        double height = 82 + (e * 45);

        // Rises up to 130 blocks between 12.6M and 12.7M
        double progress = Math.max(0, Math.min(1.0, (x - 12_600_000) / 100_000.0));
        height += progress * 130.0;

        // 6 block steps
        int stepSize = 6;
        height = Math.floor(height / stepSize) * stepSize;

        return height;
    }

    private double getGrasshillsDensity(int x, int y, int z) {
        double hills = Math.abs(Math.sin(x * 0.08) * Math.cos(z * 0.08)) * 80.0
                     + Math.abs(Math.sin(x * 0.15 + 2.0) * Math.cos(z * 0.15 + 1.0)) * 40.0;
        double height = 65.0 + hills;
        return (height - y) * 2.0;
    }

    private double getSandhillsDensity(int x, int y, int z) {
        double hills = Math.abs(Math.sin(x * 0.06) * Math.cos(z * 0.06)) * 70.0
                     + Math.abs(Math.sin(x * 0.12 + 1.5) * Math.cos(z * 0.12 + 0.5)) * 30.0;
        double height = 65.0 + hills;
        return (height - y) * 2.0;
    }

    private double getGrasschunksDensity(NoisePos pos, int x, int y, int z) {
        double density = input.sample(pos);

        int cx = Math.floorDiv(x, 16);
        int cz = Math.floorDiv(z, 16);
        int lx = x - cx * 16;
        int lz = z - cz * 16;

        long h = chunkHash(cx, cz);
        double r1 = (h & 0xFFFF) / 65535.0;
        double r2 = ((h >> 16) & 0xFFFF) / 65535.0;

        int gapX = 4 + (int)(r1 * 3.0); // 4 to 6
        int gapZ = 4 + (int)(r2 * 3.0);

        // gap on the +X side half the time
        if (r1 > 0.5 && lx >= (16 - gapX)) {
            return -2000.0;
        }
        // same for +Z
        if (r2 > 0.5 && lz >= (16 - gapZ)) {
            return -2000.0;
        }

        return density;
    }

    private double getSpikesDensity(int x, int y, int z) {
        // Bumpy floor at Y=64
        double floorNoise = Math.sin(x * 0.05) * Math.cos(z * 0.05) * 2.0;
        double floorHeight = 64.0 + floorNoise;

        double spikeNoiseX = Math.sin(x * 0.20);
        double spikeNoiseZ = Math.cos(z * 0.20);

        double spikeIntensity = Math.pow((spikeNoiseX * spikeNoiseZ + 1.0) / 2.0, 15.0);

        // up to 250 blocks tall
        double spikeHeight = floorHeight + (spikeIntensity * 250.0);

        return (spikeHeight - y) * 2.0;
    }

    private double getDecayFarlandsDensity(int x, int y, int z) {
        int chunkX = 799_999; // last chunk before 12.8M
        int chunkZ = Math.floorDiv(z, 16);

        int localZ = z - chunkZ * 16;

        int patternZ = Math.floorMod(chunkZ, 3);

        int repeatedX = 12_799_984 + (x & 15);

        double terrainNoise = 8.0 * Math.sin(repeatedX * 0.1) * Math.cos(z * 0.1)
                            + 4.0 * Math.sin(repeatedX * 0.3) * Math.cos(z * 0.3);

        double baseHeight = getChunkPillarTop(chunkX, chunkZ);
        if (patternZ == 0) {
            // middle
            baseHeight += terrainNoise;
        } else if (patternZ == 1) {
            // right
            baseHeight += terrainNoise;
        } else if (patternZ == 2) {
            // left, slopes down along Z
            double slopeDrop = (15 - localZ) * 2.5;
            baseHeight = baseHeight - slopeDrop + terrainNoise;
        }

        double density = (baseHeight - y) * 2.0;

        // Void past 12.8M, the post pass handles the per-block fade
        if (x >= 12_800_000) {
            density -= 2000.0;
        }

        return density;
    }

    private static double blockHash(int x, int y, int z) {
        long h = (long) x * 73856093L ^ (long) y * 19349663L ^ (long) z * 83492791L;
        h ^= h >>> 16;
        h *= 0x85ebca6bL;
        h ^= h >>> 13;
        h *= 0xc2b2ae35L;
        h ^= h >>> 16;
        return (double) (h & 0x7FFF_FFFFL) / (double) 0x7FFF_FFFFL;
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new CherryFarlandsFunction(this.input.apply(visitor)));
    }

    @Override
    public double minValue() {
        return this.input.minValue();
    }

    @Override
    public double maxValue() {
        return this.input.maxValue() + 1.5;
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}
