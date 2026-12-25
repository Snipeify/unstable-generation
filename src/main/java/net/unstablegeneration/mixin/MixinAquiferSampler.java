package net.unstablegeneration.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.AquiferSampler;
import net.unstablegeneration.FloatingFarlands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AquiferSampler.class)
public interface MixinAquiferSampler {

    @ModifyVariable(method = "aquifer", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private static ChunkPos wrapAquiferChunkPos(ChunkPos original) {
        int startBlockX = original.getStartX();
        if (FloatingFarlands.contains(startBlockX)) {
            int wrappedX = FloatingFarlands.toSampleX(startBlockX);
            return new ChunkPos(wrappedX >> 4, original.getStartZ() >> 4);
        }
        return original;
    }

    @ModifyVariable(method = "aquifer", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private static AquiferSampler.FluidLevelSampler wrapFluidLevelSampler(AquiferSampler.FluidLevelSampler original) {
        return (x, y, z) -> {
            AquiferSampler.FluidLevel level = original.getFluidLevel(x, y, z);
            if (y < -50 && level.state().isOf(Blocks.LAVA)) {
                if (FloatingFarlands.IS_ACTIVE.get()) {
                    return new AquiferSampler.FluidLevel(-64, Blocks.AIR.getDefaultState());
                }
            }
            return level;
        };
    }
}
