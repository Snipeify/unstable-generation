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
        double x = pos.blockX();
        double z = pos.blockZ();
        double val = normalLevel.sample(pos);

        // Outside the Great Sea, keep vanilla
        if (!GreatSeaTerrain.inGreatSeaZone(x, z)) {
            return val;
        }

        // Ocean
        boolean inOcean = x < GreatSeaTerrain.OCEAN_X_MAX
                       && x > GreatSeaTerrain.OCEAN_X_MIN
                       && z > GreatSeaTerrain.OCEAN_Z_MIN
                       && z < GreatSeaTerrain.OCEAN_Z_MAX;

        if (inOcean) {
            double floorNoise = GreatSeaTerrain.noise2D(x / 200.0, z / 150.0, 9001L) * 4.0
                              + GreatSeaTerrain.noise2D(x / 80.0,  z / 60.0,  9002L) * 2.0;
            return GreatSeaTerrain.OCEAN_FLOOR + floorNoise;
        }

        // Beach
        double targetHeight = GreatSeaTerrain.computeHeight(x, z);

        // Blend from vanilla at the inland edge
        double blend = GreatSeaTerrain.inlandBlendFactor(x, z);

        return val * (1.0 - blend) + targetHeight * blend;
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
