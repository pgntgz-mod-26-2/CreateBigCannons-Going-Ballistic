package org.hectoris919.CBCGoingBallistic.data;

import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ProjectileMassRegistry {
	private static volatile Map<Identifier, ProjectileMassProperties> projectileMasses = Map.of();

	private ProjectileMassRegistry() { }

	static void replaceAll(Map<Identifier, ProjectileMassProperties> newMasses) {
		projectileMasses = Collections.unmodifiableMap(new LinkedHashMap<>(newMasses));
	}

	public static Optional<ProjectileMassProperties> getProperties(Identifier projectileId) {
		return Optional.ofNullable(projectileMasses.get(projectileId));
	}
}
