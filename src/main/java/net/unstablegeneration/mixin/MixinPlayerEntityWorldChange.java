package net.unstablegeneration.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public class MixinPlayerEntityWorldChange {

    /** Was the player in the Underworld last tick, so the gamemode only changes once. */
    @Unique
    private boolean unstableGen$wasInUnderworld = false;

    @Inject(method = "tick", at = @At("TAIL"))
    private void unstableGen$tickUnderworldGamemode(CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;

        GameMode current = self.interactionManager.getGameMode();
        if (current == GameMode.CREATIVE || current == GameMode.SPECTATOR) {
            return;
        }

        boolean inUnderworld = ((Entity)(Object)this).getEntityWorld().getRegistryKey() == World.NETHER
                && self.getY() < -50.0;

        if (inUnderworld && !unstableGen$wasInUnderworld) {
            // Entered: adventure
            self.changeGameMode(GameMode.ADVENTURE);
            unstableGen$wasInUnderworld = true;
        } else if (!inUnderworld && (unstableGen$wasInUnderworld || current == GameMode.ADVENTURE)) {
            // Left or respawned outside: back to survival
            self.changeGameMode(GameMode.SURVIVAL);
            unstableGen$wasInUnderworld = false;
        }
    }
}
