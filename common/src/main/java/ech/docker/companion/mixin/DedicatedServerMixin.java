package ech.docker.companion.mixin;

import com.mojang.datafixers.DataFixer;
import ech.docker.companion.DockerCompanion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.DedicatedServerSettings;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sun.misc.Signal;
import sun.misc.SignalHandler;

/**
 * Handles TERM and INT signals and halts the server gracefully.
 */
@Mixin(DedicatedServer.class)
public class DedicatedServerMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void afterInit(Thread serverThread, LevelStorageSource.LevelStorageAccess storageSource, PackRepository packRepository, WorldStem worldStem, DedicatedServerSettings settings, DataFixer fixerUpper, Services services, ChunkProgressListenerFactory progressListenerFactory, CallbackInfo ci) {
        DockerCompanion.LOGGER.info("Registering TERM and INT signals for graceful shutdown");
        MinecraftServer server = (DedicatedServer) (Object) this;
        Signal.handle(new Signal("TERM"), sig -> server.execute(() -> server.halt(false)));
        Signal.handle(new Signal("INT"), SignalHandler.SIG_IGN);
    }
}
