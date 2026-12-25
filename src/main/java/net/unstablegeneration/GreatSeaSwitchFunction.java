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
        double x = pos.blockX();
        double y = pos.blockY();
        double z = pos.blockZ();
        double val = normal.sample(pos);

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
            double floorY = GreatSeaTerrain.OCEAN_FLOOR + floorNoise;
            return (floorY - y) * 0.1;
        }

        // Beach
        double targetHeight = GreatSeaTerrain.computeHeight(x, z);
        double beachDensity = (targetHeight - y) * 0.05;
        double blend = GreatSeaTerrain.inlandBlendFactor(x, z);

        return val * (1.0 - blend) + beachDensity * blend;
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
