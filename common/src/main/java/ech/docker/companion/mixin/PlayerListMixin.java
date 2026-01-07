package ech.docker.companion.mixin;

import com.google.common.base.Suppliers;
import com.google.common.collect.Sets;
import ech.docker.companion.DockerCompanion;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.function.Supplier;

/**
 * Ops player from a given list directly after connection.
 */
@Mixin(PlayerList.class)
public class PlayerListMixin {
    @Unique
    private static final Supplier<HashSet<String>> docker_companion$predefinedOperators = Suppliers.memoize(() -> {
        String envValue = System.getenv("SERVER_OPERATORS");
        if (envValue == null) {
            return Sets.newHashSet();
        } else {
            return Sets.newHashSet(envValue.split("\\r?\\n"));
        }
    });

    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void onPlaceNewPlayer(Connection connection, ServerPlayer serverPlayer, CommonListenerCookie commonListenerCookie, CallbackInfo ci) {
        if (docker_companion$predefinedOperators.get().contains(serverPlayer.getStringUUID())) {
            MinecraftServer server = serverPlayer.getServer();
            if (server == null) return;

            PlayerList playerList = server.getPlayerList();

            if (playerList.isOp(serverPlayer.getGameProfile())) {
                return;
            }
            playerList.op(serverPlayer.getGameProfile());
            DockerCompanion.LOGGER.info("Giving {} OP", serverPlayer.getGameProfile().getName());
        }
    }
}
