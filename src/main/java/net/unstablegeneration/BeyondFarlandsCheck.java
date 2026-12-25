package net.unstablegeneration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record BeyondFarlandsCheck(int radius) implements DensityFunction.Base {
    public static final MapCodec<BeyondFarlandsCheck> AXIS_VALUE_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                            Codec.INT.fieldOf("radius").forGetter(BeyondFarlandsCheck::radius)
                    )
                    .apply(instance, BeyondFarlandsCheck::new)
    );
    public static final CodecHolder<BeyondFarlandsCheck> CODEC_HOLDER = CodecHolder.of(AXIS_VALUE_CODEC);

    @Override
    public double sample(DensityFunction.NoisePos pos) {
        // Void only starts on the positive axes, so Otherlands and Furtherlands are left alone
        if (pos.blockX() >= radius || pos.blockZ() >= radius) {
            return -1.0;
        }
        return 0.0;
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }

    @Override
    public double minValue() { return -1.0; }

    @Override
    public double maxValue() { return 1.0; }
}
