package com.enterprise.samples.support;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Conditions for optional integration tests that require external infrastructure.
 */
public final class DockerConditions {

    private DockerConditions() {
    }

    /**
     * Returns {@code true} when a Docker socket or host is available.
     *
     * @return whether Docker-backed tests can run
     */
    public static boolean isAvailable() {
        if (System.getenv("DOCKER_HOST") != null) {
            return true;
        }
        return Files.exists(Path.of("/var/run/docker.sock"));
    }
}
