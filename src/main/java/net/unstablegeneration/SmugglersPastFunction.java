package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record SmugglersPastFunction() implements DensityFunction.Base {
    public static final MapCodec<SmugglersPastFunction> AXIS_VALUE_CODEC = MapCodec.unit(new SmugglersPastFunction());
    public static final CodecHolder<SmugglersPastFunction> CODEC_HOLDER = CodecHolder.of(AXIS_VALUE_CODEC);

    @Override
    public double sample(DensityFunction.NoisePos pos) {
        int x = pos.blockX();
        int y = pos.blockY();
        int z = pos.blockZ();

        // Disabled, this area is vanilla again
        return 0.0;
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }

    @Override
    public double minValue() {
        return 0.0;
    }

    @Override
    public double maxValue() {
        return 1000.0;
    }
}
