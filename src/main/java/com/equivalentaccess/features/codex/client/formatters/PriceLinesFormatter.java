package com.equivalentaccess.features.codex.client.formatters;

import com.equivalentaccess.features.codex.domain.entities.PriceTagEntity;
import com.equivalentaccess.features.economy.money.game.formatters.CoinLabelsFormatter;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Price tags written in the player's language. */
public final class PriceLinesFormatter {
    /** Holds functions only: never made. */
    private PriceLinesFormatter() {}

    /** One grey line for each tag. */
    public static List<Component> of(List<PriceTagEntity> tags) {
        return tags.stream()
                .<Component>map(tag ->
                        Component.translatable(
                                        "screen.equivalent_access.price_"
                                                + tag.line().name().toLowerCase(Locale.ROOT),
                                        CoinLabelsFormatter.component(tag.copper()))
                                .withStyle(ChatFormatting.GRAY))
                .toList();
    }
}
