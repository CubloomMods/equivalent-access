package com.equivalentaccess.shared.config.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.config.states.LowerLayersState;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Reads {@code data/<namespace>/equivalent_access/} of the datapacks each time they load. */
public final class DatapackReloadHandler {
    /** Where what is read goes. */
    private final LowerLayersState state;

    /** A handler that fills {@code state}. */
    public DatapackReloadHandler(LowerLayersState state) {
        this.state = state;
    }

    /** Listens for datapack loads and forgets them as the server stops. */
    public void register() {
        NeoForge.EVENT_BUS.addListener(
                AddReloadListenerEvent.class,
                e -> e.addListener((ResourceManagerReloadListener) this::load));
        NeoForge.EVENT_BUS.addListener(
                ServerStoppedEvent.class, e -> state.replace(Map.of(), List.of()));
    }

    /** Reads every file; namespaces come in name order, and packs from the lowest up. */
    private void load(ResourceManager manager) {
        Map<ResourceLocation, List<Resource>> found =
                new TreeMap<>(
                        manager.listResourceStacks(
                                Constants.Mod.MOD_ID, id -> id.getPath().endsWith(".json")));
        Map<String, List<JsonObject>> files = new LinkedHashMap<>();
        List<String> failed = new ArrayList<>();
        found.forEach((id, stack) -> {
            String path = id.getPath().substring(Constants.Mod.MOD_ID.length() + 1);
            for (Resource resource : stack) {
                try (Reader reader = resource.openAsReader()) {
                    files.computeIfAbsent(path, p -> new ArrayList<>())
                            .add(JsonParser.parseReader(reader).getAsJsonObject());
                } catch (IOException | RuntimeException ex) {
                    Constants.Mod.LOG.error(
                            "Could not read {} of {}", id, resource.sourcePackId(), ex);
                    failed.add(id + " of " + resource.sourcePackId() + ": not valid JSON");
                }
            }
        });
        state.replace(files, failed);
    }
}
