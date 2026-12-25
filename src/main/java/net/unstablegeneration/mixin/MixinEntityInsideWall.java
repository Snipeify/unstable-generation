package net.unstablegeneration.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MixinEntityInsideWall {

    @Shadow public abstract World getEntityWorld();
    @Shadow public abstract int getBlockX();
    @Shadow public abstract int getBlockZ();

    @Inject(method = "isInsideWall()Z", at = @At("HEAD"), cancellable = true)
    private void unstableGen$preventSyncLoadInWall(CallbackInfoReturnable<Boolean> cir) {
        World world = getEntityWorld();
        if (world != null && !world.isClient()) {
            // This would load chunks on the server thread during a teleport
            int chunkX = getBlockX() >> 4;
            int chunkZ = getBlockZ() >> 4;
            if (!world.isChunkLoaded(chunkX, chunkZ)) {
                cir.setReturnValue(false);
            }
        }
    }
}
