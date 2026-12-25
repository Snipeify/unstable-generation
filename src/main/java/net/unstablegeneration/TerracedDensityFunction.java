package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record TerracedDensityFunction(DensityFunction input) implements DensityFunction {

    public static final MapCodec<TerracedDensityFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("input").forGetter(TerracedDensityFunction::input)
            ).apply(instance, TerracedDensityFunction::new)
    );

    public static final CodecHolder<TerracedDensityFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    @Override
    public double sample(NoisePos pos) {
        double val = input.sample(pos);

        // Slow sine mix decides which areas get terraces
        double regionNoise = Math.sin(pos.blockX() / 600.0) * Math.cos(pos.blockZ() / 600.0);

        if (regionNoise > 0.3) {
            // Step the density to get plateaus
            double stepSize = 0.08;
            double stepped = Math.floor(val / stepSize) * stepSize;

            // Fade in so the edges aren't abrupt
            double intensity = Math.min(1.0, (regionNoise - 0.3) * 2.5);
            return val * (1.0 - intensity) + stepped * intensity;
        }

        return val;
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new TerracedDensityFunction(this.input.apply(visitor)));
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
