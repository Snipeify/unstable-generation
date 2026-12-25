package net.unstablegeneration.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(OctavePerlinNoiseSampler.class)
public class MixinOctavePerlinNoiseSampler {

    @ModifyReturnValue(
            method = "maintainPrecision",
            at = @At("RETURN")
    )
    private static double revertPrecisionFix(double original, @Local(argsOnly = true) double value) {
        if (UnstableGenerationMod.DISABLE_FARLANDS.get()) {
            return original;
        }
        if (value < -2147483647.0) {
            return -value;
        }
        return value;
    }
}
