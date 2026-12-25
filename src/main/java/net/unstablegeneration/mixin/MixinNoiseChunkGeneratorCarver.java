package net.unstablegeneration.mixin;

import net.minecraft.world.ChunkRegion;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.NoiseChunkGenerator;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.unstablegeneration.FloatingFarlands;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoiseChunkGenerator.class)
public class MixinNoiseChunkGeneratorCarver {
    @Inject(method = "carve", at = @At("HEAD"), cancellable = true)
    private void beforeCarve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, CallbackInfo ci) {
        int startX = chunk.getPos().getStartX();
        // Caves would drain the Great Sea
        if (chunk.getBottomY() == -64 && GreatSeaTerrain.touchesChunk(startX, chunk.getPos().getStartZ())) {
            ci.cancel();
            return;
        }
        if (FloatingFarlands.contains(startX)) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(true);
        }
    }

    @Inject(method = "carve", at = @At("RETURN"))
    private void afterCarve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, CallbackInfo ci) {
        int startX = chunk.getPos().getStartX();
        if (FloatingFarlands.contains(startX)) {
            UnstableGenerationMod.DISABLE_FARLANDS.set(false);
        }
    }
}
