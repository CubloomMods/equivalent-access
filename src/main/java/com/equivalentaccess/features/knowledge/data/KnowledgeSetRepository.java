package com.equivalentaccess.features.knowledge.data;

import com.equivalentaccess.EquivalentAccess;
import com.equivalentaccess.shared.config.ConfigFile;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Knowledge sets from config/equivalent_access/knowledge_sets.json: {"starter":
 * ["minecraft:cobblestone", "#minecraft:logs"]} (a leading # means an item tag). The file is
 * re-read automatically when it changes. A sample file is written if none exists.
 */
public final class KnowledgeSetRepository {
    private static final String SAMPLE =
            """
            {
              "starter": [
                "minecraft:cobblestone", "minecraft:dirt", "minecraft:sand", "minecraft:gravel",
                "#minecraft:logs", "#minecraft:planks", "minecraft:stick", "minecraft:torch",
                "minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:coal", "minecraft:redstone"
              ]
            }
            """;

    private final ConfigFile<Map<String, List<String>>> file =
            new ConfigFile<>(
                    "knowledge_sets.json",
                    SAMPLE,
                    root -> {
                        Map<String, List<String>> out = new LinkedHashMap<>();
                        for (Map.Entry<String, JsonElement> e : root.entrySet()) {
                            List<String> list = new ArrayList<>();
                            e.getValue().getAsJsonArray().forEach(x -> list.add(x.getAsString()));
                            out.put(e.getKey(), list);
                        }
                        return out;
                    });

    public Optional<List<String>> entries(String setId) {
        return Optional.ofNullable(file.get().get(setId));
    }

    public Set<String> ids() {
        return file.get().keySet();
    }

    /**
     * Expands tags and returns the distinct items of a set (unknown ids are skipped with a
     * warning).
     */
    public Optional<List<Item>> resolve(String setId) {
        return entries(setId)
                .map(list -> {
                    Set<Item> out = new LinkedHashSet<>();
                    for (String raw : list) {
                        if (raw.startsWith("#")) {
                            ResourceLocation tagId = ResourceLocation.tryParse(raw.substring(1));
                            if (tagId == null) continue;
                            BuiltInRegistries.ITEM
                                    .getTag(
                                            TagKey.create(
                                                    net.minecraft.core.registries.Registries.ITEM,
                                                    tagId))
                                    .ifPresent(tag ->
                                            tag.forEach((Holder<Item> h) -> out.add(h.value())));
                        } else {
                            ResourceLocation id = ResourceLocation.tryParse(raw);
                            Optional<Item> item =
                                    id == null
                                            ? Optional.empty()
                                            : BuiltInRegistries.ITEM.getOptional(id);
                            if (item.isPresent()) out.add(item.get());
                            else
                                EquivalentAccess.LOG.warn(
                                        "Knowledge set '{}': unknown item '{}'", setId, raw);
                        }
                    }
                    return new ArrayList<>(out);
                });
    }
}
