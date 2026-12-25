package net.unstablegeneration.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.ClientConnection;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.unstablegeneration.UnstableConfig;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerManager.class)
public class MixinPlayerManager {
    @Inject(method = "onPlayerConnect", at = @At("RETURN"))
    private void unstableGen$welcomeMessage(ClientConnection connection, ServerPlayerEntity player, ConnectedClientData clientData, CallbackInfo ci) {
        String uuid = player.getUuid().toString();
        UnstableConfig config = UnstableConfig.getInstance();

        if (!config.seenPlayers.contains(uuid)) {
            String version = FabricLoader.getInstance().getModContainer(UnstableGenerationMod.MOD_ID)
                    .orElseThrow().getMetadata().getVersion().getFriendlyString();
            player.sendMessage(Text.literal(""), false);
            player.sendMessage(Text.literal("  §d✦ §d§lUNSTABLE GENERATION §r§7(v" + version + ") §8| §7by §dTsunddere"), false);
            player.sendMessage(Text.literal("  §7  Exploring §f• §dGreat Sea, Farlands, Underworld, Spokelands, The Mist"), false);
            player.sendMessage(Text.literal("  §7  Support §f• §d§nyoutube.com/@tsunddere"), false);
            player.sendMessage(Text.literal(""), false);

            config.seenPlayers.add(uuid);
            UnstableConfig.save();
        }
    }
}
