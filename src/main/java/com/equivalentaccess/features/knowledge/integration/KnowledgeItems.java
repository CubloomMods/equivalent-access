package com.equivalentaccess.features.knowledge.integration;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.knowledge.domain.KnowledgeSetRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Turns a knowledge set into the game's items. */
final class KnowledgeItems {
    private final KnowledgeSetRepository sets;

    KnowledgeItems(KnowledgeSetRepository sets) {
        this.sets = sets;
    }

    /** The distinct items of a set, tags expanded; unknown ids are logged and skipped. */
    Optional<List<Item>> resolve(String setId) {
        return sets.entries(setId)
                .map(entries -> {
                    Set<Item> out = new LinkedHashSet<>();
                    for (String entry : entries) add(out, setId, entry);
                    return new ArrayList<>(out);
                });
    }

    private static void add(Set<Item> out, String setId, String entry) {
        if (entry.startsWith("#")) {
            ResourceLocation tag = ResourceLocation.tryParse(entry.substring(1));
            if (tag == null) return;
            BuiltInRegistries.ITEM
                    .getTag(TagKey.create(Registries.ITEM, tag))
                    .ifPresent(holders -> holders.forEach(h -> out.add(h.value())));
            return;
        }
        ResourceLocation id = ResourceLocation.tryParse(entry);
        Optional<Item> item =
                id == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(id);
        item.ifPresentOrElse(
                out::add,
                () -> ModConstants.LOG.warn("Knowledge set '{}': unknown item '{}'", setId, entry));
    }
}
