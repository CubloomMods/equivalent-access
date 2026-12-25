package com.equivalentaccess.features.value.integration;

import com.equivalentaccess.features.value.domain.GameItems;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/** The item registry and tags of the running game. */
final class RegistryGameItems implements GameItems {
    private long generation;

    /** Says that the game has loaded its tags or recipes again. */
    void reloaded() {
        generation++;
    }

    @Override
    public Set<String> tagged(String tagId) {
        ResourceLocation id = ResourceLocation.tryParse(tagId);
        Set<String> found = new LinkedHashSet<>();
        if (id == null) return found;
        BuiltInRegistries.ITEM
                .getTagOrEmpty(TagKey.create(Registries.ITEM, id))
                .forEach(item ->
                        item.unwrapKey().ifPresent(key -> found.add(key.location().toString())));
        return found;
    }

    @Override
    public long generation() {
        return generation;
    }
}
