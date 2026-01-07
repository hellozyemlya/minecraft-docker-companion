package ech.docker.companion.mixin;

import com.google.common.base.Suppliers;
import ech.docker.companion.DockerCompanion;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.server.dedicated.Settings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Parses SERVER_PROPERTIES env variable and overrides server properties from that variable.
 */
@Mixin(Settings.class)
public class DedicatedServerPropertiesMixin {
    @Final
    @Shadow
    protected Properties properties;

    @Unique
    Supplier<Properties> docker_companion$envProps = Suppliers.memoize(() -> {
        Properties result = new Properties();
        try {
            String envProps = System.getenv("SERVER_PROPERTIES");
            if (envProps != null) {
                try (ByteArrayInputStream bis = new ByteArrayInputStream(envProps.getBytes(StandardCharsets.UTF_8))) {
                    result.load(bis);
                }
            }

        } catch (Exception e) {
            DockerCompanion.LOGGER.error("Failed to load environment properties", e);
        }
        return result;
    });

    @Inject(method = "getStringRaw", at = @At("HEAD"))
    private void onGetStringRaw(String key, CallbackInfoReturnable<String> cir) {
        if ((Object) this instanceof DedicatedServerProperties) {
            if (docker_companion$envProps.get().containsKey(key)) {
                DockerCompanion.LOGGER.info("Overriding property {} from environment", key);
                String value = docker_companion$envProps.get().getProperty(key);
                properties.setProperty(key, value);
            }
        }
    }
}
