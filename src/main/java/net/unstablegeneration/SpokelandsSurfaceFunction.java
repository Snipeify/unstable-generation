package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record SpokelandsSurfaceFunction(DensityFunction input) implements DensityFunction {

    public static final MapCodec<SpokelandsSurfaceFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("input").forGetter(SpokelandsSurfaceFunction::input)
            ).apply(instance, SpokelandsSurfaceFunction::new)
    );

    public static final CodecHolder<SpokelandsSurfaceFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    @Override
    public double sample(NoisePos pos) {
        int x = pos.blockX();
        int y = pos.blockY();
        int z = pos.blockZ();

        if (z >= 12_552_000 && z < 12_555_000) {
            return getFlowerfieldSurface(x, z);
        } else if (z >= 12_555_000 && z < 12_556_000) {
            // Normal Farlands terrain
            return input.sample(pos);
        } else if (z >= 12_556_000 && z < 12_558_000) {
            // Wartsfield
            if (z >= 12_557_800) {
                double blend = (z - 12_557_800) / 200.0;
                double wartsHeight = getWartsfieldSurfaceHeight(x, z);
                double waveHeight = getWaveylandsEntranceHeight(x, z);
                return wartsHeight * (1.0 - blend) + waveHeight * blend;
            }
            return getWartsfieldSurfaceHeight(x, z);
        } else if (z >= 12_558_000 && z < 12_600_000) {
            // Waveylands
            if (z < 12_558_200) {
                return getWaveylandsEntranceHeight(x, z);
            } else {
                return 62.0;
            }
        }

        return input.sample(pos);
    }

    public static double getFlowerfieldBaseHeight(int x, int z) {
        double bulkyHills1 = Math.sin(x * 0.01) * Math.sin(z * 0.01) * 16.0;
        double bulkyHills2 = Math.cos(x * 0.02) * Math.cos(z * 0.02) * 8.0;
        double mediumHills = Math.sin(x * 0.035 + 1.0) * Math.cos(z * 0.035 + 2.0) * 5.0;
        double smallHills = Math.cos(x * 0.07) * Math.sin(z * 0.07) * 2.0;
        double ridges = Math.sin(x * 0.1) * Math.cos(z * 0.1) * 0.5;

        double baseHeight = 75.0 + bulkyHills1 + bulkyHills2 + mediumHills + smallHills + ridges;

        double blendZ = (z - 12_552_000) / 200.0;
        if (blendZ < 1.0) {
            blendZ = Math.max(0.0, blendZ);
            baseHeight = 65.0 * (1.0 - blendZ) + baseHeight * blendZ;
        }
        return baseHeight;
    }

    public static double getFlowerfieldSurfaceHeight(int x, int z) {
        double baseHeight = getFlowerfieldBaseHeight(x, z);

        // Mountains around |X| = 220, bell curve 110 blocks high
        double mountainHeight = 0.0;
        double absX = Math.abs(x);
        if (absX > 150.0) {
            double dist = absX - 220.0;
            double mountainNoise = Math.sin(x * 0.03) * Math.cos(z * 0.03) * 25.0
                                 + Math.cos(x * 0.07) * Math.sin(z * 0.07) * 10.0;
            double shape = Math.exp(-Math.pow(dist / 35.0, 2));
            mountainHeight = shape * 110.0 + mountainNoise * shape;
            mountainHeight = Math.max(0.0, mountainHeight);
        }

        return baseHeight + mountainHeight;
    }

    private double getFlowerfieldSurface(int x, int z) {
        return getFlowerfieldSurfaceHeight(x, z);
    }

    public static double getWartsfieldSurfaceHeight(int x, int z) {
        double largeHills = Math.sin(x * 0.01) * Math.sin(z * 0.01) * 20.0;
        double mediumHills = Math.sin(x * 0.03 + 1.0) * Math.cos(z * 0.03 + 2.0) * 10.0;
        double smallHills = Math.cos(x * 0.06) * Math.sin(z * 0.06) * 5.0;
        double ridges = Math.sin(x * 0.1) * Math.cos(z * 0.1) * 2.0;

        double targetHeight = 75.0 + largeHills + mediumHills + smallHills + ridges;

        double blend = (z - 12_556_000) / 200.0;
        if (blend < 1.0) {
            blend = Math.max(0.0, blend);
            double farlandsEdgeHeight = 100.0;
            targetHeight = farlandsEdgeHeight * (1.0 - blend) + targetHeight * blend;
        }

        return targetHeight;
    }

    public static double getWaveylandsEntranceHeight(int x, int z) {
        double largeHills = Math.sin(x * 0.015) * Math.sin(z * 0.015) * 8.0;
        double mediumHills = Math.sin(x * 0.04) * Math.cos(z * 0.04) * 4.0;
        double smallHills = Math.cos(x * 0.08) * Math.sin(z * 0.08) * 1.5;

        double progress = (z - 12_558_000) / 200.0;
        double targetHeight;
        if (progress < 1.0) {
            progress = Math.max(0.0, progress);
            double base = 65.0 * (1.0 - progress) + 62.0 * progress;
            double amp = Math.sin(progress * Math.PI);
            targetHeight = base + (largeHills + mediumHills + smallHills) * amp;
        } else {
            targetHeight = 62.0;
        }
        return targetHeight;
    }

    public static boolean isWaveylandsRibbon(int x, int y, int z) {
        if (y < 60 || y > 300) {
            return false;
        }

        // Grid A, 48x32
        double Sy = 32.0;
        double Sz = 48.0;
        double Sx = 48.0;

        double closestY_A = Math.round((double) y / Sy) * Sy;
        double closestZ_A = Math.round((double) z / Sz) * Sz;
        double closestX_A = Math.round((double) x / Sx) * Sx;

        double waveY_EW_A = closestY_A + Math.sin(x * 0.05) * 12.0;
        double waveY_NS_A = closestY_A + Math.sin(z * 0.05) * 12.0;

        boolean inEW_A = (Math.abs(z - closestZ_A) <= 7.0) && (y == Math.round(waveY_EW_A));
        boolean inNS_A = (Math.abs(x - closestX_A) <= 7.0) && (y == Math.round(waveY_NS_A));
        boolean inA = inEW_A || inNS_A;

        // Grid B, offset by 24x16
        double closestY_B = Math.round((double) (y - 16) / Sy) * Sy + 16.0;
        double closestZ_B = Math.round((double) (z - 24) / Sz) * Sz + 24.0;
        double closestX_B = Math.round((double) (x - 24) / Sx) * Sx + 24.0;

        double waveY_EW_B = closestY_B + Math.sin(x * 0.05 + Math.PI) * 12.0;
        double waveY_NS_B = closestY_B + Math.sin(z * 0.05 + Math.PI) * 12.0;

        boolean inEW_B = (Math.abs(z - closestZ_B) <= 7.0) && (y == Math.round(waveY_EW_B));
        boolean inNS_B = (Math.abs(x - closestX_B) <= 7.0) && (y == Math.round(waveY_NS_B));
        boolean inB = inEW_B || inNS_B;

        return inA || inB;
    }

    public static double getWaveylandsDensity(int x, int y, int z) {
        if (y <= 62) {
            return (62 - y) * 2.0;
        }
        if (y > 300) {
            return -2.0;
        }
        if (isWaveylandsRibbon(x, y, z)) {
            return 2.0;
        }
        return -2.0;
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new SpokelandsSurfaceFunction(this.input.apply(visitor)));
    }

    @Override
    public double minValue() {
        return -2000.0;
    }

    @Override
    public double maxValue() {
        return this.input.maxValue() + 2000.0;
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}
