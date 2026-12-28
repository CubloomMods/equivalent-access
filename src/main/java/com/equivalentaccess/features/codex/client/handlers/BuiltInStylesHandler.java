package com.equivalentaccess.features.codex.client.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/** Offers the mod's other looks as resource packs a player can switch on. */
public final class BuiltInStylesHandler {
    /** Holds functions only: never made. */
    private BuiltInStylesHandler() {}

    /** Adds each style to the client's resource packs, off until a player or a pack picks it. */
    public static void add(AddPackFindersEvent event) {
        for (String style : Constants.Codex.STYLES) {
            event.addPackFinders(
                    ModIdFormatter.id("resourcepacks/" + style),
                    PackType.CLIENT_RESOURCES,
                    Component.translatable("pack.equivalent_access." + style),
                    PackSource.BUILT_IN,
                    false,
                    Pack.Position.TOP);
        }
    }
}
