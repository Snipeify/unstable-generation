package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record GreatSeaSurfaceFunction(DensityFunction normalLevel) implements DensityFunction {

    public static final MapCodec<GreatSeaSurfaceFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("normal").forGetter(GreatSeaSurfaceFunction::normalLevel)
            ).apply(instance, GreatSeaSurfaceFunction::new)
    );

    public static final CodecHolder<GreatSeaSurfaceFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    @Override
    public double sample(NoisePos pos) {
        GreatSeaTerrain.Column column = GreatSeaTerrain.column(pos.blockX(), pos.blockZ());
        if (column == null) {
            return normalLevel.sample(pos);
        }
        if (column.isFullyShaped()) {
            return column.height;
        }
        double blend = column.blend();
        return normalLevel.sample(pos) * (1.0 - blend) + column.height * blend;
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new GreatSeaSurfaceFunction(this.normalLevel.apply(visitor)));
    }

    @Override
    public double minValue() { return -64.0; }
    @Override
    public double maxValue() { return 320.0; }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}
