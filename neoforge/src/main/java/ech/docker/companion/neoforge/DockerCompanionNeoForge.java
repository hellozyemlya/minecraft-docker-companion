package ech.docker.companion.neoforge;

import net.neoforged.fml.common.Mod;

import ech.docker.companion.DockerCompanion;

@Mod(DockerCompanion.MOD_ID)
public final class DockerCompanionNeoForge {
    public DockerCompanionNeoForge() {
        // Run our common setup.
        DockerCompanion.init();
    }
}
