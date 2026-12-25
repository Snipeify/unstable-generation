package net.unstablegeneration.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.RavagerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class MixinMobEntity {

    @Inject(method = "tick", at = @At("HEAD"))
    private void unstableGen$cancelFarlandsSpawns(CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        if (!entity.getEntityWorld().isClient() && !UnstableConfig.getInstance().mobsSpawnFarlands) {
            if (entity instanceof MobEntity mob) {
                if (Math.abs(mob.getX()) >= 12550000 || Math.abs(mob.getZ()) >= 12550000) {
                    // Keep pets, named and leashed mobs
                    boolean isTamed = (mob instanceof TameableEntity) && ((TameableEntity) mob).isTamed();
                    if (!mob.hasCustomName() && !isTamed && !mob.isLeashed()) {
                        if (mob instanceof RavagerEntity && Math.abs(mob.getZ()) >= 12600000) {
                            // Ravagers live in the Ravenger badlands
                        } else {
                            mob.discard();
                        }
                    }
                }
            }
        }
    }
}
