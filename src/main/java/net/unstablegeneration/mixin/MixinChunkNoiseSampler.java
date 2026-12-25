package net.unstablegeneration.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.world.gen.chunk.AquiferSampler;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.chunk.GenerationShapeConfig;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.minecraft.world.gen.densityfunction.DensityFunctionTypes;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.unstablegeneration.CopiedFarlands;
import net.unstablegeneration.FloatingFarlands;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkNoiseSampler.class)
public class MixinChunkNoiseSampler {

    @Shadow @Mutable private int startCellX;
    @Shadow @Mutable private int startCellZ;
    @Shadow @Mutable private int startBlockX;
    @Shadow @Mutable private int startBlockZ;
    @Shadow @Mutable private int startBiomeX;

    private boolean unstablegen$isFloatingFarlands = false;
    private boolean unstablegen$isCopiedFarlands = false;

    @Shadow @Final private int horizontalCellBlockCount;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void onInit(int horizontalCellCount, NoiseConfig noiseConfig, int startBlockXArg, int startBlockZArg, GenerationShapeConfig generationShapeConfig, DensityFunctionTypes.Beardifying beardifying, ChunkGeneratorSettings chunkGeneratorSettings, AquiferSampler.FluidLevelSampler fluidLevelSampler, Blender blender, CallbackInfo ci) {
        if (FloatingFarlands.contains(startBlockXArg)) {
            this.unstablegen$isFloatingFarlands = true;

            // See FloatingFarlands
            int wrappedBlockX = FloatingFarlands.toSampleX(startBlockXArg);

            this.startCellX = Math.floorDiv(wrappedBlockX, this.horizontalCellBlockCount);

            // Biome cells need the mapped X too
            this.startBiomeX = (wrappedBlockX >> 2);
        } else if (CopiedFarlands.contains(startBlockXArg)) {
            this.unstablegen$isCopiedFarlands = true;

            int wrappedBlockX = CopiedFarlands.toSampleX(startBlockXArg);
            int wrappedBlockZ = CopiedFarlands.toSampleZ(startBlockZArg);

            this.startCellX = Math.floorDiv(wrappedBlockX, this.horizontalCellBlockCount);
            this.startCellZ = Math.floorDiv(wrappedBlockZ, this.horizontalCellBlockCount);
            this.startBiomeX = (wrappedBlockX >> 2);
        }
    }

    @Shadow @Mutable private int cellBlockX;

    @Inject(method = "interpolateX", at = @At("RETURN"))
    private void fixInterpolateX(int blockX, double deltaX, CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            this.cellBlockX = FloatingFarlands.toSampleX(blockX) - this.startBlockX;
        } else if (this.unstablegen$isCopiedFarlands) {
            this.cellBlockX = CopiedFarlands.toSampleX(blockX) - CopiedFarlands.toSampleX(this.startBlockX);
        }
    }

    @Inject(method = "sampleDensity", at = @At("HEAD"))
    private void beforeSampleDensity(boolean start, int x, CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
            FloatingFarlands.IS_ACTIVE.set(true);
        }
    }

    @Inject(method = "sampleDensity", at = @At("RETURN"))
    private void afterSampleDensity(boolean start, int x, CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
            FloatingFarlands.IS_ACTIVE.set(false);
        }
    }

    @Inject(method = "fill", at = @At("HEAD"))
    private void beforeFill(double[] buffer, DensityFunction applier, CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
            FloatingFarlands.IS_ACTIVE.set(true);
        }
    }

    @Inject(method = "fill", at = @At("RETURN"))
    private void afterFill(double[] buffer, DensityFunction applier, CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
            FloatingFarlands.IS_ACTIVE.set(false);
        }
    }

    @Inject(method = "sampleBlockState", at = @At("HEAD"))
    private void beforeSampleBlockState(CallbackInfoReturnable<BlockState> cir) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
            FloatingFarlands.IS_ACTIVE.set(true);
        }
    }

    @Inject(method = "sampleBlockState", at = @At("RETURN"))
    private void afterSampleBlockState(CallbackInfoReturnable<BlockState> cir) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
            FloatingFarlands.IS_ACTIVE.set(false);
        }
    }

    @Inject(method = "onSampledCellCorners", at = @At("HEAD"))
    private void beforeOnSampledCellCorners(int startY, int endY, CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
            FloatingFarlands.IS_ACTIVE.set(true);
        }
    }

    @Inject(method = "onSampledCellCorners", at = @At("RETURN"))
    private void afterOnSampledCellCorners(int startY, int endY, CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
            FloatingFarlands.IS_ACTIVE.set(false);
        }
    }

    @Inject(method = "sampleStartDensity", at = @At("HEAD"))
    private void beforeSampleStartDensity(CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
            FloatingFarlands.IS_ACTIVE.set(true);
        }
    }

    @Inject(method = "sampleStartDensity", at = @At("RETURN"))
    private void afterSampleStartDensity(CallbackInfo ci) {
        if (this.unstablegen$isFloatingFarlands) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
            FloatingFarlands.IS_ACTIVE.set(false);
        }
    }
}
