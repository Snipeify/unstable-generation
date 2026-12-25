package net.unstablegeneration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record OffsetDensityFunction(DensityFunction input, double offsetX, double offsetY, double offsetZ) implements DensityFunction {
    public static final MapCodec<OffsetDensityFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("input").forGetter(OffsetDensityFunction::input),
                    Codec.DOUBLE.optionalFieldOf("offset_x", 0.0).forGetter(OffsetDensityFunction::offsetX),
                    Codec.DOUBLE.optionalFieldOf("offset_y", 0.0).forGetter(OffsetDensityFunction::offsetY),
                    Codec.DOUBLE.optionalFieldOf("offset_z", 0.0).forGetter(OffsetDensityFunction::offsetZ)
            ).apply(instance, OffsetDensityFunction::new)
    );
    public static final CodecHolder<OffsetDensityFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    @Override
    public double sample(DensityFunction.NoisePos pos) {
        return this.input.sample(new DensityFunction.UnblendedNoisePos(
                pos.blockX() - (int)offsetX,
                pos.blockY() - (int)offsetY,
                pos.blockZ() - (int)offsetZ
        ));
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        this.input.fill(densities, new EachApplier() {
            @Override
            public NoisePos at(int index) {
                NoisePos original = applier.at(index);
                return new DensityFunction.UnblendedNoisePos(
                        original.blockX() - (int)offsetX,
                        original.blockY() - (int)offsetY,
                        original.blockZ() - (int)offsetZ
                );
            }

            @Override
            public void fill(double[] densities, DensityFunction densityFunction) {
                applier.fill(densities, densityFunction);
            }
        });
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new OffsetDensityFunction(this.input.apply(visitor), this.offsetX, this.offsetY, this.offsetZ));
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
