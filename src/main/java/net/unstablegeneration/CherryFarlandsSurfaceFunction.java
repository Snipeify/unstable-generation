package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record CherryFarlandsSurfaceFunction(DensityFunction input) implements DensityFunction {

    public static final MapCodec<CherryFarlandsSurfaceFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("input").forGetter(CherryFarlandsSurfaceFunction::input)
            ).apply(instance, CherryFarlandsSurfaceFunction::new)
    );

    public static final CodecHolder<CherryFarlandsSurfaceFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    @Override
    public double sample(NoisePos pos) {
        int x = pos.blockX();
        int z = pos.blockZ();

        if (x >= 12_575_000 && x < 12_580_000) {
            return getSpikesHeight(x, z);
        } else if (x >= 12_600_000 && x < 12_630_000) {
            return getCherryHeight(x, z);
        } else if (x >= 12_630_000 && x < 12_640_000) {
            return getGrasshillsHeight(x, z);
        } else if (x >= 12_640_000 && x < 12_642_000) {
            return getSandhillsHeight(x, z);
        } else if (x >= 12_642_000 && x < 12_650_000) {
            // Sand and Grasschunks use the normal Farlands shape
            return input.sample(pos);
        } else if (x >= 12_650_000 && x < 12_800_000) {
            return getChunklandsHeight(x, z);
        } else if (x >= 12_800_000 && x < 12_802_100) {
            return getDecayFarlandsBaseHeight(x, z);
        } else if (x >= 12_802_100) {
            return -64.0;
        }

        // Flat plains
        if (x >= 2_000_000 && x < 12_550_000) {
            double flatHeight = CherryFarlandsFunction.getFlatPlainsHeight(x, z);
            if (x < 2_000_200) {
                double t = Math.max(0.0, (x - 2_000_000.0) / 200.0);
                return (1.0 - t) * input.sample(pos) + t * flatHeight;
            }
            return flatHeight;
        }

        return input.sample(pos);
    }

    private static long chunkHash(int cx, int cz) {
        long h = (long) cx * 2654435761L ^ (long) cz * 2246822519L;
        h ^= h >>> 17;
        h *= 0xbf58476d1ce4e5b9L;
        h ^= h >>> 31;
        h *= 0x94d049bb133111ebL;
        return h ^ (h >>> 33);
    }

    private static double getChunkPillarTop(int cx, int cz) {
        long h = chunkHash(cx, cz);
        double t = (double) (h & 0x7FFF_FFFFL) / (double) 0x7FFF_FFFFL;
        return 200.0 + t * 30.0;
    }

    private double getChunklandsHeight(int x, int z) {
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

        int archetype = (int)(rand1 * 5.0);
        switch (archetype) {
            case 0:
                noise *= 0.3;
                break;
            case 1:
                noise *= 2.5;
                noise += 5.0;
                break;
            case 2:
                noise = -Math.abs(noise) * 2.0;
                break;
            case 3:
                noise *= 1.2;
                break;
            case 4:
                double f3 = 0.4 + rand1 * 0.2;
                double a3 = 3.0 + rand2 * 3.0;
                noise += a3 * Math.sin((x + px1) * f3) * Math.cos((z + pz1) * f3);
                break;
        }

        return pillarTop + noise;
    }

    private double getCherryHeight(int x, int z) {
        double warp1X = Math.sin(z * 0.07) * 9.0 + Math.cos(z * 0.031) * 5.0;
        double warp1Z = Math.cos(x * 0.07) * 9.0 + Math.sin(x * 0.031) * 5.0;
        double warp2X = Math.sin((z + warp1Z) * 0.19) * 4.5;
        double warp2Z = Math.cos((x + warp1X) * 0.19) * 4.5;

        double dx = x + warp1X + warp2X;
        double dz = z + warp1Z + warp2Z;

        double platformSize = 5.0;
        double cellX = Math.floor(dx / platformSize) * platformSize;
        double cellZ = Math.floor(dz / platformSize) * platformSize;

        double nx = cellX * 0.018;
        double nz = cellZ * 0.018;

        double e = 1.00 * Math.sin(nx * 1.00) * Math.cos(nz * 1.00)
                 + 0.60 * Math.sin(nx * 2.30 + 1.7) * Math.cos(nz * 2.30 + 1.7)
                 + 0.35 * Math.sin(nx * 5.10 + 0.9) * Math.cos(nz * 5.10 + 0.9)
                 + 0.20 * Math.sin(nx * 9.70 + 2.3) * Math.cos(nz * 9.70 + 2.3);
        e = e / 2.15;

        double height = 82 + (e * 45);

        double progress = Math.max(0, Math.min(1.0, (x - 12_600_000) / 100_000.0));
        height += progress * 130.0;

        int stepSize = 6;
        height = Math.floor(height / stepSize) * stepSize;

        return height;
    }

    private double getGrasshillsHeight(int x, int z) {
        double hills = Math.abs(Math.sin(x * 0.08) * Math.cos(z * 0.08)) * 80.0
                     + Math.abs(Math.sin(x * 0.15 + 2.0) * Math.cos(z * 0.15 + 1.0)) * 40.0;
        return 65.0 + hills;
    }

    private double getSandhillsHeight(int x, int z) {
        double hills = Math.abs(Math.sin(x * 0.06) * Math.cos(z * 0.06)) * 70.0
                     + Math.abs(Math.sin(x * 0.12 + 1.5) * Math.cos(z * 0.12 + 0.5)) * 30.0;
        return 65.0 + hills;
    }

    private double getSpikesHeight(int x, int z) {
        double floorNoise = Math.sin(x * 0.05) * Math.cos(z * 0.05) * 2.0;
        double floorHeight = 64.0 + floorNoise;

        double spikeNoiseX = Math.sin(x * 0.20);
        double spikeNoiseZ = Math.cos(z * 0.20);
        double spikeIntensity = Math.pow((spikeNoiseX * spikeNoiseZ + 1.0) / 2.0, 15.0);

        return floorHeight + (spikeIntensity * 250.0);
    }

    private double getDecayFarlandsBaseHeight(int x, int z) {
        int chunkX = 799_999;
        int chunkZ = Math.floorDiv(z, 16);

        int localZ = z - chunkZ * 16;
        int patternZ = Math.floorMod(chunkZ, 3);

        int repeatedX = 12_799_984 + (x & 15);

        double terrainNoise = 8.0 * Math.sin(repeatedX * 0.1) * Math.cos(z * 0.1)
                            + 4.0 * Math.sin(repeatedX * 0.3) * Math.cos(z * 0.3);

        double baseHeight = getChunkPillarTop(chunkX, chunkZ);
        if (patternZ == 0) {
            baseHeight += terrainNoise;
        } else if (patternZ == 1) {
            baseHeight += terrainNoise;
        } else if (patternZ == 2) {
            double slopeDrop = (15 - localZ) * 2.5;
            baseHeight = baseHeight - slopeDrop + terrainNoise;
        }
        return baseHeight;
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new CherryFarlandsSurfaceFunction(this.input.apply(visitor)));
    }

    @Override
    public double minValue() {
        return this.input.minValue();
    }

    @Override
    public double maxValue() {
        return this.input.maxValue();
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}
