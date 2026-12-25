package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record FurtherlandsFunction() implements DensityFunction.Base {
    public static final MapCodec<FurtherlandsFunction> AXIS_VALUE_CODEC = MapCodec.unit(new FurtherlandsFunction());
    public static final CodecHolder<FurtherlandsFunction> CODEC_HOLDER = CodecHolder.of(AXIS_VALUE_CODEC);

    @Override
    public double sample(DensityFunction.NoisePos pos) {
        int x = pos.blockX();
        int y = pos.blockY();
        int z = pos.blockZ();

        // Starts at Z = -17.55M
        if (z > -17550000) {
            return 0.0;
        }

        // Big multiplier so the floor always wins over the Farlands noise
        double floorDensity = (65.0 - y) * 100000.0;

        // Small steps in the floor
        double stepHash = Math.sin(x * 0.08) + Math.cos(z * 0.08) + Math.sin((x+z) * 0.05);
        if (stepHash > 1.5) {
            floorDensity += 100000.0; // one block up
        } else if (stepHash > 0.5) {
            floorDensity += 50000.0; // half step
        }

        if (y < 60) return 100000.0;

        // Jittered voronoi grid, one spike per cell
        int cellWidth = 22;
        int cellX = Math.floorDiv(x, cellWidth);
        int cellZ = Math.floorDiv(z, cellWidth);

        double maxNoise = -10.0;

        // Warp the position so spikes aren't perfectly straight
        double globalWarp = Math.sin(x * 0.12) + Math.cos(z * 0.14) + Math.sin((x+z) * 0.05);

        // Check neighbouring cells too so spikes don't get cut off at the edges
        for (int cx = -1; cx <= 1; cx++) {
            for (int cz = -1; cz <= 1; cz++) {
                int nX = cellX + cx;
                int nZ = cellZ + cz;

                long cellSeed = (long) nX * 341873128712L ^ (long) nZ * 132897987541L;
                cellSeed = cellSeed * cellSeed * 682348342L + cellSeed * 11L;
                long terrainSeed = cellSeed ^ 512398L;

                int targetX = nX * cellWidth + Math.abs((int) (cellSeed % (cellWidth - 4))) + 2;
                int targetZ = nZ * cellWidth + Math.abs((int) ((cellSeed >> 16) % (cellWidth - 4))) + 2;

                double distance = Math.sqrt((x - targetX)*(x - targetX) + (z - targetZ)*(z - targetZ));

                // Vary each spike
                double targetHash = Math.abs((double) (terrainSeed % 10000L) / 10000.0);
                double steepness = 0.35 + (targetHash * 0.25);
                double bulk = 3.5 + (targetHash * 2.0);

                double noise = bulk - (distance * steepness) + (globalWarp * 0.7);

                if (noise > maxNoise) {
                    maxNoise = noise;
                }
            }
        }

        // Taper upwards. There's no height cap, so spikes always end in a point
        double threshold = 0.0 + ((Math.max(y, 65.0) - 65.0) / 25.0);

        if (maxNoise > threshold) {
            return 100000.0;
        }

        // Above the floor and not in a spike: force air so no Farlands noise leaks through
        if (floorDensity < 0) {
            return -100000.0;
        }

        return floorDensity;
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() { return CODEC_HOLDER; }

    @Override
    public double minValue() { return -10000.0; }

    @Override
    public double maxValue() { return 10000.0; }
}
