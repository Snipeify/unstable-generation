package net.unstablegeneration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public class XRangeSwitchDensityFunction implements DensityFunction {
    private final int minX;
    private final int maxX;
    private final DensityFunction whenInRange;
    private final DensityFunction whenOutOfRange;

    public static final MapCodec<XRangeSwitchDensityFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("min_x").forGetter(XRangeSwitchDensityFunction::getMinX),
            Codec.INT.fieldOf("max_x").forGetter(XRangeSwitchDensityFunction::getMaxX),
            DensityFunction.FUNCTION_CODEC.fieldOf("when_in_range").forGetter(XRangeSwitchDensityFunction::getWhenInRange),
            DensityFunction.FUNCTION_CODEC.fieldOf("when_out_of_range").forGetter(XRangeSwitchDensityFunction::getWhenOutOfRange)
    ).apply(instance, XRangeSwitchDensityFunction::new));

    public static final CodecHolder<XRangeSwitchDensityFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    public XRangeSwitchDensityFunction(int minX, int maxX, DensityFunction whenInRange, DensityFunction whenOutOfRange) {
        this.minX = minX;
        this.maxX = maxX;
        this.whenInRange = whenInRange;
        this.whenOutOfRange = whenOutOfRange;
    }

    public int getMinX() { return minX; }
    public int getMaxX() { return maxX; }
    public DensityFunction getWhenInRange() { return whenInRange; }
    public DensityFunction getWhenOutOfRange() { return whenOutOfRange; }

    @Override
    public double sample(NoisePos pos) {
        int x = pos.blockX();
        boolean isFloatingFarlands = (minX == FloatingFarlands.MIN_X)
                                     && FloatingFarlands.IS_ACTIVE.get();
        if ((x >= minX && x < maxX) || isFloatingFarlands) {
            boolean prev = UnstableGenerationMod.DISABLE_FARLANDS.get();
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
            double res = whenInRange.sample(pos);
            UnstableGenerationMod.DISABLE_FARLANDS.set(prev);
            return res;
        }
        return whenOutOfRange.sample(pos);
    }

    @Override
    public void fill(double[] densities, EachApplier applier) {
        applier.fill(densities, this);
    }

    @Override
    public DensityFunction apply(DensityFunctionVisitor visitor) {
        return visitor.apply(new XRangeSwitchDensityFunction(
                minX, maxX,
                whenInRange.apply(visitor),
                whenOutOfRange.apply(visitor)
        ));
    }

    @Override
    public double minValue() {
        return Math.min(whenInRange.minValue(), whenOutOfRange.minValue());
    }

    @Override
    public double maxValue() {
        return Math.max(whenInRange.maxValue(), whenOutOfRange.maxValue());
    }

    @Override
    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}
