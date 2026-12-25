package net.unstablegeneration.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.RavagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.ChunkLoadDistanceS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mixin(PlayerEntity.class)
public class MixinPlayerEntityTick {

    // Fog per player, 0 = none, 1 = full
    @Unique
    private static final Map<UUID, Float> unstableGen$mistGradient = new HashMap<>();

    // 50 ticks for a full fade
    @Unique
    private static final float FADE_STEP = 0.02f;

    @Unique
    private static final Map<UUID, Boolean> unstableGen$lastMistState = new HashMap<>();

    @Inject(method = "tick", at = @At("HEAD"))
    private void unstableGen$onPlayerTick(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;

        if (!player.getEntityWorld().isClient() && player instanceof ServerPlayerEntity serverPlayer) {
            double z = player.getZ();
            boolean inMist = (z >= -200000 && z <= -100000);
            UUID uuid = player.getUuid();

            // Resend the view distance when someone enters or leaves the mist
            boolean lastInMist = unstableGen$lastMistState.getOrDefault(uuid, false);
            if (inMist != lastInMist) {
                unstableGen$lastMistState.put(uuid, inMist);
                int targetDistance = inMist ? MistConfig.mistChunks : serverPlayer.getViewDistance();
                serverPlayer.networkHandler.sendPacket(new ChunkLoadDistanceS2CPacket(targetDistance));
            }

            float prevGradient = unstableGen$mistGradient.getOrDefault(uuid, 0.0f);
            float targetGradient = inMist ? 1.0f : 0.0f;

            float newGradient;
            if (prevGradient < targetGradient) {
                newGradient = Math.min(prevGradient + FADE_STEP, targetGradient);
            } else if (prevGradient > targetGradient) {
                newGradient = Math.max(prevGradient - FADE_STEP, targetGradient);
            } else {
                newGradient = prevGradient;
            }

            unstableGen$mistGradient.put(uuid, newGradient);

            boolean fogActive = newGradient > 0.001f;
            boolean isFading = (Math.abs(newGradient - prevGradient) > 0.0001f);

            if (fogActive) {
                // Every tick while fading, then once a second so the server doesn't reset it
                if (isFading || player.age % 20 == 0) {
                    serverPlayer.networkHandler.sendPacket(
                        new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_STARTED, 0f));
                    serverPlayer.networkHandler.sendPacket(
                        new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED, newGradient));
                }
            } else {
                // Same on the way out, so no rain is left behind
                if (isFading) {
                    if (player.getEntityWorld() instanceof ServerWorld serverWorld && !serverWorld.isRaining()) {
                        serverPlayer.networkHandler.sendPacket(
                            new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_STOPPED, 0f));
                        serverPlayer.networkHandler.sendPacket(
                            new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED, newGradient));
                    }
                    if (player.getEntityWorld() instanceof ServerWorld serverWorld && !serverWorld.isRaining()) {
                        serverPlayer.networkHandler.sendPacket(
                            new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_STOPPED, 0f));
                        serverPlayer.networkHandler.sendPacket(
                            new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED, 0f));
                    }
                }
            }

            if (player.age % 100 == 0 && player.getZ() >= 12600000 && player.getZ() < 12620000) {
                ServerWorld world = (ServerWorld) player.getEntityWorld();
                // 10% per check
                if (world.getRandom().nextFloat() < 0.10f) {
                    Box box = new Box(
                        player.getX() - 96, player.getY() - 48, player.getZ() - 96,
                        player.getX() + 96, player.getY() + 48, player.getZ() + 96
                    );
                    List<RavagerEntity> ravagers = world.getEntitiesByClass(
                        RavagerEntity.class, box, entity -> true
                    );
                    if (ravagers.size() < 3) {
                        // 32 to 72 blocks away
                        int distanceX = world.getRandom().nextBetween(32, 72);
                        int distanceZ = world.getRandom().nextBetween(32, 72);
                        if (world.getRandom().nextBoolean()) distanceX = -distanceX;
                        if (world.getRandom().nextBoolean()) distanceZ = -distanceZ;

                        int rx = (int) player.getX() + distanceX;
                        int rz = (int) player.getZ() + distanceZ;

                        double targetHeight = unstableGen$getRavengerHeight(rx, rz);
                        int ry = (int) Math.round(targetHeight);

                        BlockPos spawnPos = new BlockPos(rx, ry + 1, rz);
                        if (world.getBlockState(spawnPos).isAir() && world.getBlockState(spawnPos.up()).isAir()) {
                            RavagerEntity ravager = new RavagerEntity(EntityType.RAVAGER, world);
                            if (ravager != null) {
                                ravager.refreshPositionAndAngles(rx + 0.5, ry + 1, rz + 0.5, world.getRandom().nextFloat() * 360.0f, 0.0f);
                                ravager.initialize(world, world.getLocalDifficulty(spawnPos), SpawnReason.NATURAL, null);
                                world.spawnEntity(ravager);
                            }
                        }
                    }
                }
            }
        }
    }

    private static double unstableGen$getRavengerHeight(int gx, int gz) {
        double largeHills = Math.sin(gx * 0.01) * Math.sin(gz * 0.01) * 22.0;
        double mediumHills = Math.sin(gx * 0.03 + 1.0) * Math.cos(gz * 0.03 + 2.0) * 8.0;
        double smallHills = Math.cos(gx * 0.07) * Math.sin(gz * 0.07) * 2.0;
        return 80.0 + largeHills + mediumHills + smallHills;
    }
}
