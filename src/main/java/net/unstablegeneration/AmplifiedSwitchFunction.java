package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record AmplifiedSwitchFunction(DensityFunction normal, DensityFunction amplified) implements DensityFunction {

    public static final MapCodec<AmplifiedSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("normal").forGetter(AmplifiedSwitchFunction::normal),
                    DensityFunction.FUNCTION_CODEC.fieldOf("amplified").forGetter(AmplifiedSwitchFunction::amplified)
            ).apply(instance, AmplifiedSwitchFunction::new)
    );

    public static final CodecHolder<AmplifiedSwitchFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    @Override
    public double sample(NoisePos pos) {
        double x = pos.blockX();
        if (x >= 62000 && x <= 1000000 && !(x >= 700000 && x <= 720000)) {
            return amplified.sample(pos);
        }
        return normal.sample(pos);
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new AmplifiedSwitchFunction(this.normal.apply(visitor), this.amplified.apply(visitor)));
    }

    @Override
    public double minValue() {
        return Math.min(this.normal.minValue(), this.amplified.minValue());
    }

    @Override
    public double maxValue() {
        return Math.max(this.normal.maxValue(), this.amplified.maxValue());
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}
