package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record GreatSeaSwitchFunction(DensityFunction normal) implements DensityFunction {

    public static final MapCodec<GreatSeaSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    DensityFunction.FUNCTION_CODEC.fieldOf("normal").forGetter(GreatSeaSwitchFunction::normal)
            ).apply(instance, GreatSeaSwitchFunction::new)
    );

    public static final CodecHolder<GreatSeaSwitchFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    @Override
    public double sample(NoisePos pos) {
        GreatSeaTerrain.Column column = GreatSeaTerrain.column(pos.blockX(), pos.blockZ());
        if (column == null) {
            return normal.sample(pos);
        }

        double density = Math.max(-1.0, Math.min(1.0, (column.height - pos.blockY()) * 0.05));
        if (column.isFullyShaped()) {
            return density;
        }
        double blend = column.blend();
        return normal.sample(pos) * (1.0 - blend) + density * blend;
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new GreatSeaSwitchFunction(this.normal.apply(visitor)));
    }

    @Override
    public double minValue() { return -1.0; }
    @Override
    public double maxValue() { return 1.0; }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}
