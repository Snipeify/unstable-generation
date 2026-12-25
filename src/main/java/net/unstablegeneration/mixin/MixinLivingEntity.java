package net.unstablegeneration.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.UUID;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {

    @Inject(method = "tryUseDeathProtector", at = @At("RETURN"))
    private void unstableGen$onTryUseTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            LivingEntity entity = (LivingEntity)(Object)this;
            if (entity instanceof ServerPlayerEntity player) {
                UUID uuid = player.getUuid();
                if (UnstableGenerationMod.TOTEM_STASIS_MAP.containsKey(uuid)) {
                    UnstableGenerationMod.StasisLocation loc =
                        UnstableGenerationMod.TOTEM_STASIS_MAP.remove(uuid);

                    MinecraftServer server = UnstableGenerationMod.CACHED_SERVER;
                    ServerWorld originWorld = (ServerWorld) player.getEntityWorld();
                    ServerWorld targetWorld = server != null ? server.getWorld(loc.worldKey) : null;

                    if (targetWorld != null) {
                        double ox = player.getX();
                        double oy = player.getY();
                        double oz = player.getZ();
                        originWorld.playSound(null, ox, oy, oz, SoundEvents.ENTITY_PLAYER_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
                        originWorld.spawnParticles(ParticleTypes.PORTAL, ox, oy + player.getRandom().nextDouble() * 2.0D, oz, 32, 0.5D, 0.5D, 0.5D, 0.05D);

                        player.teleport(targetWorld, loc.x, loc.y, loc.z, Collections.emptySet(), loc.yaw, loc.pitch, false);

                        targetWorld.playSound(null, loc.x, loc.y, loc.z, SoundEvents.ENTITY_PLAYER_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
                        targetWorld.spawnParticles(ParticleTypes.PORTAL, loc.x, loc.y + player.getRandom().nextDouble() * 2.0D, loc.z, 32, 0.5D, 0.5D, 0.5D, 0.05D);
                    }
                }
            }
        }
    }
}
