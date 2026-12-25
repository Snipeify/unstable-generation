package net.unstablegeneration.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.unstablegeneration.CopiedFarlands;
import net.unstablegeneration.FloatingFarlands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(DensityFunction.UnblendedNoisePos.class)
public abstract class MixinUnblendedNoisePos {

    @ModifyVariable(method = "<init>", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private static int wrapBlockX(int blockX) {
        if (FloatingFarlands.contains(blockX)) {
            return FloatingFarlands.toSampleX(blockX);
        }
        if (CopiedFarlands.contains(blockX)) {
            return CopiedFarlands.toSampleX(blockX);
        }
        return blockX;
    }

    @ModifyVariable(method = "<init>", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private static int wrapBlockZ(int blockZ, @Local(argsOnly = true, ordinal = 0) int blockX) {
        if (CopiedFarlands.contains(blockX)) {
            return CopiedFarlands.toSampleZ(blockZ);
        }
        return blockZ;
    }
}
