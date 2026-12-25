package net.unstablegeneration.mixin;

import net.minecraft.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.HeightContext;
import net.minecraft.world.gen.chunk.ChunkNoiseSampler;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.surfacebuilder.MaterialRules;
import net.minecraft.world.gen.surfacebuilder.SurfaceBuilder;
import net.unstablegeneration.FloatingFarlands;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SurfaceBuilder.class)
public class MixinSurfaceBuilder {
    @Inject(method = "buildSurface", at = @At("HEAD"))
    private void beforeBuildSurface(NoiseConfig noiseConfig, BiomeAccess biomeAccess, Registry<Biome> biomeRegistry, boolean useLegacyRandom, HeightContext heightContext, Chunk chunk, ChunkNoiseSampler chunkNoiseSampler, MaterialRules.MaterialRule materialRule, CallbackInfo ci) {
        int startX = chunk.getPos().getStartX();
        if (FloatingFarlands.contains(startX)) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
        }
    }

    @Inject(method = "buildSurface", at = @At("RETURN"))
    private void afterBuildSurface(NoiseConfig noiseConfig, BiomeAccess biomeAccess, Registry<Biome> biomeRegistry, boolean useLegacyRandom, HeightContext heightContext, Chunk chunk, ChunkNoiseSampler chunkNoiseSampler, MaterialRules.MaterialRule materialRule, CallbackInfo ci) {
        int startX = chunk.getPos().getStartX();
        if (FloatingFarlands.contains(startX)) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
        }
    }
}
