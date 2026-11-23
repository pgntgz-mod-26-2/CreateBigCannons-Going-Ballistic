package org.hectoris919.CBCGoingBallistic.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import org.hectoris919.CBCGoingBallistic.GoingBallistic;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

public class CannonComponentReloadListener extends SimpleJsonResourceReloadListener<JsonElement> {
	private static final String DIRECTORY = GoingBallistic.MODID + "/cannon_components";

	public CannonComponentReloadListener() { super(ExtraCodecs.JSON, FileToIdConverter.json(DIRECTORY)); }
	public static void onAddReloadListeners(AddServerReloadListenersEvent event) { event.addListener(Identifier.fromNamespaceAndPath(GoingBallistic.MODID, "cannon_components"), new CannonComponentReloadListener()); }

	@Override
	protected void apply(Map<Identifier, JsonElement> files, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
		Map<Identifier, CannonComponentProperties> loaded = new LinkedHashMap<>();
		int rejected = 0;
		for (Map.Entry<Identifier, JsonElement> file : files.entrySet()) {
			try {
				JsonObject root = GsonHelper.convertToJsonObject(file.getValue(), file.getKey().toString());
				JsonObject values = GsonHelper.isObjectNode(root, "values")
						? GsonHelper.getAsJsonObject(root, "values")
						: root;
				for (Map.Entry<String, JsonElement> entry : values.entrySet()) {
					try {
						Identifier blockId = parseId(file.getKey(), entry.getKey());
						JsonObject object = GsonHelper.convertToJsonObject(entry.getValue(), entry.getKey());
						double length = GsonHelper.getAsDouble(object, "length_m", 1.0D);
						double velocityMultiplier = GsonHelper.getAsDouble(object, "velocity_multiplier", 1.0D);
						try {
							if (BuiltInRegistries.BLOCK.getOptional(blockId).isEmpty()) GoingBallistic.LOGGER.warn("Cannon component entry {} in {} does not match a registered block. Loading it anyway for optional addon compatibility.", blockId, file.getKey());
						} catch (RuntimeException ignored) { }
						loaded.put(blockId, new CannonComponentProperties(length, velocityMultiplier));
					} catch (IllegalArgumentException | JsonParseException ex) {
						++rejected;
						GoingBallistic.LOGGER.error("Could not parse cannon component entry {} in {}", entry.getKey(), file.getKey(), ex);
					}
				}
			} catch (IllegalArgumentException | JsonParseException ex) {
				++rejected;
				GoingBallistic.LOGGER.error("Could not parse cannon component file {}", file.getKey(), ex);
			}
		}
		CannonComponentRegistry.replaceAll(loaded);
		GoingBallistic.LOGGER.info("Loaded {} Going Ballistic cannon component entries{}", loaded.size(), rejected > 0 ? "; rejected " + rejected : "");
	}

	private static Identifier parseId(Identifier fileId, String rawId) {
		try {
			return Identifier.parse(rawId);
		} catch (IllegalArgumentException ex) {
			throw new JsonParseException("Invalid block id '" + rawId + "' in " + fileId, ex);
		}
	}
}
