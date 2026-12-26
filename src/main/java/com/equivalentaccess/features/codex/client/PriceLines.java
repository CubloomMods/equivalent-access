package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.features.codex.domain.PriceTag;
import com.equivalentaccess.features.economy.money.game.formatters.CoinLabelsFormatter;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Price tags written in the player's language. */
final class PriceLines {
    /** Holds functions only: never made. */
    private PriceLines() {}

    /** One grey line for each tag. */
    static List<Component> of(List<PriceTag> tags) {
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
