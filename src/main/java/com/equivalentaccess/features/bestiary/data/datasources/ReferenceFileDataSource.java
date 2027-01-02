package com.equivalentaccess.features.bestiary.data.datasources;

import com.equivalentaccess.features.bestiary.domain.entities.CreatureSettingsEntity;
import com.equivalentaccess.features.bestiary.domain.entities.MilestoneEntity;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * {@code reference.json}: every creature's current settings, written for pack makers to copy from
 * and never read back.
 */
public final class ReferenceFileDataSource {
    /** Writes the file indented, for people to read. */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Holds functions only: never made. */
    private ReferenceFileDataSource() {}

    /**
     * Writes the settings by creature id.
     *
     * @throws IOException when the file cannot be written
     */
    public static void write(
            Path file, Map<String, CreatureSettingsEntity> creatures, Map<String, Long> prices)
            throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty(
                "_note",
                "Written by the mod; editing it does nothing. Copy what you want to change into"
                        + " bestiary/creatures/<mod>/<creature>.json.");
        new TreeMap<>(creatures)
                .forEach((id, settings) -> {
                    JsonObject entry = toJson(settings);
                    Long price = prices.get(id);
                    // A note, not a setting: copying the entry must not fix the price.
                    if (price != null && price > 0) entry.addProperty("_priceNow", price);
                    root.add(id, entry);
                });
        Path parent = file.getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
    }

    /** Milestones in the words a config file uses, without what each leaves out. */
    static JsonArray toJson(List<MilestoneEntity> milestones) {
        JsonArray list = new JsonArray();
        for (MilestoneEntity each : milestones) {
            JsonObject json = new JsonObject();
            json.addProperty("kills", each.kills());
            json.addProperty("name", each.name());
            json.addProperty("discount", each.discount());
            if (each.coins() > 0) json.addProperty("coins", each.coins());
            if (!each.commands().isEmpty()) json.add("commands", GSON.toJsonTree(each.commands()));
            each.sound().ifPresent(sound -> json.addProperty("sound", sound));
            list.add(json);
        }
        return list;
    }

    /** The settings in the words a creature file uses. */
    static JsonObject toJson(CreatureSettingsEntity settings) {
        JsonObject json = new JsonObject();
        json.addProperty("shown", settings.shown());
        json.addProperty("sigil", settings.sigil());
        settings.price().ifPresent(price -> json.addProperty("price", price));
        json.addProperty("kills", settings.kills());
        json.addProperty("boss", settings.boss());
        json.addProperty("loot", settings.loot().name().toLowerCase(Locale.ROOT));
        json.addProperty("pricePercent", settings.pricePercent());
        json.addProperty("profitPercent", settings.profitPercent());
        json.addProperty("countedChance", settings.countedChance());
        JsonObject keep = new JsonObject();
        new TreeMap<>(settings.keep()).forEach(keep::addProperty);
        json.add("keep", keep);
        json.add("codeDrops", GSON.toJsonTree(settings.codeDrops()));
        json.addProperty("trophy", settings.trophy().orElse("none"));
        settings.portraitScale().ifPresent(scale -> json.addProperty("portraitScale", scale));
        json.add("milestones", toJson(settings.milestones()));
        return json;
    }
}
