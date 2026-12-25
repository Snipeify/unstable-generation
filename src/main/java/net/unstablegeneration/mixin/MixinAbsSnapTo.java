package net.unstablegeneration.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Teleporting into the Farlands loads the destination chunk on the server thread, which can
 * hang for 40+ seconds because those chunks are slow to generate. Skip that load and just
 * set the position.
 */
@Mixin(Entity.class)
public abstract class MixinAbsSnapTo {

    /** Where the Farlands start. */
    private static final int FARLANDS_THRESHOLD = 12_550_000;

    @Shadow public abstract double getX();
    @Shadow public abstract double getY();
    @Shadow public abstract double getZ();
    @Shadow public abstract World getEntityWorld();

    @Inject(
        method = "updatePositionAndAngles(DDDFF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void unstableGen$skipFarlandsSyncLoad(
            double x, double y, double z, float yaw, float pitch,
            CallbackInfo ci) {
        if (Math.abs(x) < FARLANDS_THRESHOLD && Math.abs(z) < FARLANDS_THRESHOLD) {
            return;
        }

        World world = getEntityWorld();

        // Leave the client alone
        if (world.isClient()) {
            return;
        }

        // setPosition updates the bounding box without loading the chunk
        Entity self = (Entity)(Object)this;
        self.setPosition(x, y, z);
        self.setYaw(yaw);
        self.setPitch(pitch);

        ci.cancel();
    }
}
