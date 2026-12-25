package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record SpokelandsFunction(DensityFunction input) implements DensityFunction {

    public static final MapCodec<SpokelandsFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("input").forGetter(SpokelandsFunction::input)
            ).apply(instance, SpokelandsFunction::new)
    );

    public static final CodecHolder<SpokelandsFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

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

        if (z >= 12_552_000 && z < 12_555_000) {
            return getFlowerfieldDensity(x, y, z);
        } else if (z >= 12_555_000 && z < 12_556_000) {
            // Normal Farlands terrain
            return input.sample(pos);
        } else if (z >= 12_556_000 && z < 12_558_000) {
            // Wartsfield
            return getWartsfieldDensity(x, y, z);
        } else if (z >= 12_558_000 && z < 12_600_000) {
            // Waveylands
            if (z < 12_559_000) {
                if (z < 12_558_200) {
                    double targetHeight = SpokelandsSurfaceFunction.getWaveylandsEntranceHeight(x, z);
                    return (targetHeight - y) * 2.0;
                } else {
                    return SpokelandsSurfaceFunction.getWaveylandsDensity(x, y, z);
                }
            } else {
                // Dark forest, no ribbons
                double largeHills = Math.sin(x * 0.015) * Math.sin(z * 0.015) * 8.0;
                double mediumHills = Math.sin(x * 0.04) * Math.cos(z * 0.04) * 4.0;
                double smallHills = Math.cos(x * 0.08) * Math.sin(z * 0.08) * 1.5;
                double targetHeight = 62.0 + largeHills + mediumHills + smallHills;
                return (targetHeight - y) * 2.0;
            }
        }

        return input.sample(pos);
    }

    private double getFlowerfieldDensity(int x, int y, int z) {
        double targetHeight = SpokelandsSurfaceFunction.getFlowerfieldSurfaceHeight(x, z);
        return (targetHeight - y) * 2.0;
    }

    private double getWartsfieldDensity(int x, int y, int z) {
        double targetHeight = SpokelandsSurfaceFunction.getWartsfieldSurfaceHeight(x, z);
        if (z >= 12_557_800) {
            double blend = (z - 12_557_800) / 200.0;
            double waveHeight = SpokelandsSurfaceFunction.getWaveylandsEntranceHeight(x, z);
            targetHeight = targetHeight * (1.0 - blend) + waveHeight * blend;
        }
        return (targetHeight - y) * 2.0;
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new SpokelandsFunction(this.input.apply(visitor)));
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
