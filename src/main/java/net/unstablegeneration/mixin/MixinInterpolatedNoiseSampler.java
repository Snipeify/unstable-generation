package net.unstablegeneration.mixin;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.minecraft.world.gen.densityfunction.DensityFunctionTypes$BlendDensity")
public class MixinInterpolatedNoiseSampler {
}
