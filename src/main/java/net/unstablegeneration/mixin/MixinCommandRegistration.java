package net.unstablegeneration.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.item.Items;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.MistConfig;
import net.unstablegeneration.UnstableConfig;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;

@Mixin(CommandManager.class)
public class MixinCommandRegistration {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void unstableGen$registerCommands(CommandManager.RegistrationEnvironment environment,
            CommandRegistryAccess commandRegistryAccess, CallbackInfo ci) {
        CommandDispatcher<ServerCommandSource> dispatcher = ((CommandManager) (Object) this)
                .getDispatcher();

        dispatcher.register(CommandManager.literal("flatplains").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK)).executes(context -> {
            ServerPlayerEntity player = context.getSource().getPlayer();
            if (player != null) {
                ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                BlockPos targetPos = new BlockPos(2000500, 100, 0);
                player.teleport(targetWorld, targetPos.getX(), targetPos.getY(), targetPos.getZ(),
                        Collections.emptySet(), player.getYaw(), player.getPitch(), false);
                context.getSource().sendFeedback(() -> Text.literal("Teleported to the Flat Plains!"), false);
            }
            return 1;
        }));

        dispatcher.register(CommandManager.literal("plainsflats").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK)).executes(context -> {
            ServerPlayerEntity player = context.getSource().getPlayer();
            if (player != null) {
                ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                BlockPos targetPos = new BlockPos(2000500, 100, 0);
                player.teleport(targetWorld, targetPos.getX(), targetPos.getY(), targetPos.getZ(),
                        Collections.emptySet(), player.getYaw(), player.getPitch(), false);
                context.getSource().sendFeedback(() -> Text.literal("Teleported to the Flat Plains!"), false);
            }
            return 1;
        }));

        // Amplified is part of the overworld, starting at X=62,000
        dispatcher.register(CommandManager.literal("amplified").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK)).executes(context -> {
            ServerPlayerEntity player = context.getSource().getPlayer();
            if (player != null) {
                ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                BlockPos targetPos = new BlockPos(62000, 100, 0);
                player.teleport(targetWorld, targetPos.getX(), targetPos.getY(), targetPos.getZ(),
                        Collections.emptySet(), player.getYaw(), player.getPitch(), false);
                context.getSource().sendFeedback(() -> Text.literal("Teleported to The Amplified region!"), false);
            }
            return 1;
        }));

        dispatcher.register(CommandManager.literal("greatsea").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK)).executes(context -> {
            ServerPlayerEntity player = context.getSource().getPlayer();
            if (player != null) {
                ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                BlockPos targetPos = new BlockPos(GreatSeaTerrain.crestX(false, 0), GreatSeaTerrain.landingY(GreatSeaTerrain.crestX(false, 0), 0), 0);
                player.teleport(targetWorld, targetPos.getX(), targetPos.getY(), targetPos.getZ(),
                        Collections.emptySet(), player.getYaw(), player.getPitch(), false);
                context.getSource().sendFeedback(() -> Text.literal("Teleported to The Great Sea!"), false);
            }
            return 1;
        }));

        dispatcher.register(CommandManager.literal("underworld").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK)).executes(context -> {
            ServerPlayerEntity player = context.getSource().getPlayer();
            if (player != null) {
                ServerWorld targetWorld = context.getSource().getServer().getWorld(World.NETHER);
                if (targetWorld != null) {
                    BlockPos targetPos = new BlockPos(0, -40, 0);
                    player.teleport(targetWorld, targetPos.getX(), targetPos.getY(), targetPos.getZ(),
                            Collections.emptySet(), player.getYaw(), player.getPitch(), false);
                    context.getSource().sendFeedback(() -> Text.literal("Teleported to The Underworld!"), false);
                }
            }
            return 1;
        }));

        dispatcher.register(CommandManager.literal("farlands").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.literal("normal").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12550821, player.getY(), 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Farlands!"), false);
                    }
                    return 1;
                }))

                .then(CommandManager.literal("copied").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12550000, 150, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Copied Farlands!"), false);
                    }
                    return 1;
                }))
.then(CommandManager.literal("negative").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, -12550821, player.getY(), 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Negative Farlands!"),
                                false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("grids").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12802100, player.getY(), 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Beyond Farlands Grids!"),
                                false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("grasshills").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12630000, 250, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Grasshills!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("sandhills").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12640000, 250, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Sandhills!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("sand").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12642000, 250, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Sand Farlands!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("grasschunks").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12645000, 250, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Grasschunks!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("spikes").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12575000, player.getY(), 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spikes Farlands!"),
                                false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("repeating").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12580000, 150, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Repeating Farlands!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("floating").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12570000, 150, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Floating Farlands!"), false);
                    }
                    return 1;
                }))

                .then(CommandManager.literal("cherry").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12600000, 100, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Cherry Farlands!"),
                                false);
                    }
                    return 1;
                }))

                .then(CommandManager.literal("chunks").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12650000, 200, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Chunklands!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("decay").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 12800000, 150, 0, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Farlands Decay!"),
                                false);
                    }
                    return 1;
                })));

        dispatcher.register(CommandManager.literal("greatsea").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.literal("start").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, GreatSeaTerrain.crestX(false, 0), GreatSeaTerrain.landingY(GreatSeaTerrain.crestX(false, 0), 0), 0, Collections.emptySet(), player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Great Sea Start!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("end").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, GreatSeaTerrain.crestX(true, 0), GreatSeaTerrain.landingY(GreatSeaTerrain.crestX(true, 0), 0), 0, Collections.emptySet(), player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Great Sea End!"), false);
                    }
                    return 1;
                })));

        dispatcher.register(CommandManager.literal("mist").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK)).executes(context -> {
            ServerPlayerEntity player = context.getSource().getPlayer();
            if (player != null) {
                ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                player.teleport(targetWorld, 0, 100, -100000, Collections.emptySet(), player.getYaw(),
                        player.getPitch(), false);
                context.getSource().sendFeedback(() -> Text.literal("Teleported to The Mist!"), false);
            }
            return 1;
        }));

        dispatcher.register(CommandManager.literal("mistconfig").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.argument("chunks", IntegerArgumentType.integer(1, 32))
                        .executes(context -> {
                            int chunks = IntegerArgumentType.getInteger(context, "chunks");
                            MistConfig.mistChunks = chunks;
                            context.getSource().sendFeedback(() -> Text.literal(
                                    "§d§lMist view distance set to §f" + chunks + " chunk" + (chunks == 1 ? "" : "s")
                                            + "§d."),
                                    false);
                            return 1;
                        })));

        dispatcher.register(CommandManager.literal("smuggler").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK)).executes(context -> {
            ServerPlayerEntity player = context.getSource().getPlayer();
            if (player != null) {
                ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                player.teleport(targetWorld, -600000, GreatSeaTerrain.landingY(-600000, 0), 0, Collections.emptySet(), player.getYaw(),
                        player.getPitch(), false);
                context.getSource().sendFeedback(() -> Text.literal("Teleported to Smuggler's Past!"), false);
            }
            return 1;
        }));

        dispatcher.register(CommandManager.literal("spokelands").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 100, 12550825, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands!"), false);
                    }
                    return 1;
                })
                .then(CommandManager.literal("normal").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 100, 12550825, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the South Farlands!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("flowerfield").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 100, 12552000, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Flowerfield!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("wartsfield").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 100, 12556000, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Wartsfield!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("waveylands").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 100, 12558000, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Waveylands!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("darkforest").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 100, 12559000, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Darkforest!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("fibers").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 1.465, -62, 12559502, Collections.emptySet(),
                                0.0f, player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Fibers!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("bridges").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 150, 12580000, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Bridges!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("rainbow").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 110, 12590000, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Rainbow!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("ravenger").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 110, 12600000, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Ravenger!"), false);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("warpforest").executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        ServerWorld targetWorld = context.getSource().getServer().getWorld(World.OVERWORLD);
                        player.teleport(targetWorld, 0, 110, 12620000, Collections.emptySet(),
                                player.getYaw(), player.getPitch(), false);
                        context.getSource().sendFeedback(() -> Text.literal("Teleported to the Spokelands Warpforest!"), false);
                    }
                    return 1;
                })));
        dispatcher.register(CommandManager.literal("unstable").requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.literal("utility")
                        .then(CommandManager.literal("enderchest_wipe")
                                .then(CommandManager.argument("value", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean val = BoolArgumentType.getBool(context, "value");
                                            UnstableConfig.getInstance().enderchestWipe = val;
                                            UnstableConfig.save();
                                            context.getSource().sendFeedback(
                                                    () -> Text.literal("Enderchest Wipe set to " + val), false);
                                            return 1;
                                        })))
                        .then(CommandManager.literal("remove_villages")
                                .then(CommandManager.argument("value", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean val = BoolArgumentType.getBool(context, "value");
                                            UnstableConfig.getInstance().removeVillages = val;
                                            UnstableConfig.save();
                                            context.getSource().sendFeedback(
                                                    () -> Text.literal("Remove Villages set to " + val), false);
                                            return 1;
                                        })))
                        .then(CommandManager.literal("remove_ominousvaults")
                                .then(CommandManager.argument("value", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean val = BoolArgumentType.getBool(context, "value");
                                            UnstableConfig.getInstance().removeOminousVaults = val;
                                            UnstableConfig.save();
                                            context.getSource().sendFeedback(
                                                    () -> Text.literal("Remove Ominous Vaults set to " + val), false);
                                            return 1;
                                        })))
                        .then(CommandManager.literal("mobs_spawn_farlands")
                                .then(CommandManager.argument("value", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean val = BoolArgumentType.getBool(context, "value");
                                            UnstableConfig.getInstance().mobsSpawnFarlands = val;
                                            UnstableConfig.save();
                                            context.getSource().sendFeedback(
                                                    () -> Text.literal("Mobs Spawn in Farlands set to " + val), false);
                                            return 1;
                                        })))
                        .then(CommandManager.literal("ancient_debris")
                                .then(CommandManager.argument("value", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean val = BoolArgumentType.getBool(context, "value");
                                            UnstableConfig.getInstance().ancientDebris = val;
                                            UnstableConfig.save();
                                            context.getSource().sendFeedback(
                                                    () -> Text.literal("Ancient Debris Spawn set to " + val), false);
                                            return 1;
                                        })))
                        .then(CommandManager.literal("firework_farlands")
                                .then(CommandManager.argument("value", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean val = BoolArgumentType.getBool(context, "value");
                                            UnstableConfig.getInstance().fireworkFarlands = val;
                                            UnstableConfig.save();
                                            context.getSource().sendFeedback(
                                                    () -> Text.literal("Fireworks in Farlands set to " + val), false);
                                            return 1;
                                        })))
                        .then(CommandManager.literal("netherportal_farlands")
                                .then(CommandManager.argument("value", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean val = BoolArgumentType.getBool(context, "value");
                                            UnstableConfig.getInstance().netherportalFarlands = val;
                                            UnstableConfig.save();
                                            context.getSource().sendFeedback(
                                                    () -> Text.literal("Netherportals in Chunklands set to " + val),
                                                    false);
                                            return 1;
                                        })))
                )
                .then(CommandManager.literal("fun")
                        .then(CommandManager.literal("totem_stasis")
                                .executes(context -> {
                                    ServerPlayerEntity player = context.getSource().getPlayer();
                                    if (player != null) {
                                        boolean holdingTotem = player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)
                                                || player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);

                                        if (!holdingTotem) {
                                            context.getSource().sendError(Text.literal("§cNo totem found"));
                                            return 0;
                                        }

                                        UnstableGenerationMod.StasisLocation loc =
                                            new UnstableGenerationMod.StasisLocation(
                                                player.getEntityWorld().getRegistryKey(),
                                                player.getX(),
                                                player.getY(),
                                                player.getZ(),
                                                player.getYaw(),
                                                player.getPitch()
                                            );

                                        UnstableGenerationMod.TOTEM_STASIS_MAP.put(player.getUuid(), loc);
                                    }
                                    return 1;
                                }))));
    }
}
