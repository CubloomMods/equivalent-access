package com.equivalentaccess.features.codex.client.formatters;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.domain.calculators.PriceHintCalculator;
import com.equivalentaccess.features.codex.game.mappers.ItemTradeStackMapper;
import com.equivalentaccess.features.codex.trade.domain.calculators.AppraiserCalculator;
import com.equivalentaccess.features.codex.trade.domain.entities.SaleQuoteEntity;
import com.equivalentaccess.features.codex.trade.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The lines a hovered item gets about its price, or about why it cannot be sold. */
public final class SaleHintFormatter {
    /** Holds functions only: never made. */
    private SaleHintFormatter() {}

    /**
     * What the stack sells for, and with shift more. Why it cannot be sold is said only inside the
     * Codex; elsewhere such an item gets no line.
     */
    public static List<Component> lines(
            PriceListService prices,
            Predicate<String> locked,
            ItemStack stack,
            HolderLookup.Provider registries,
            boolean inCodex,
            boolean shift) {
        AppraiserCalculator appraiser = new AppraiserCalculator(prices);
        TradeStackEntity offered = of(stack, registries);
        SaleQuoteEntity whole = appraiser.appraise(offered);
        if (offered.worstHolding() == Enums.Holding.HOLDS) {
            return why(inCodex, "screen.equivalent_access.holds_items", ChatFormatting.RED);
        }
        if (inCodex
                && (offered.holdsALock()
                        || locked.test(offered.itemId())
                        || whole.learns().stream().anyMatch(locked))) {
            return why(inCodex, "screen.equivalent_access.locked", ChatFormatting.GOLD);
        }
        if (!whole.untradable().isEmpty()) {
            String key =
                    prices.hasValue(offered.itemId())
                            ? "screen.equivalent_access.holds_unsellable"
                            : "screen.equivalent_access.unsellable";
            return why(inCodex, key, ChatFormatting.RED);
        }
        SaleQuoteEntity one = appraiser.appraise(of(stack.copyWithCount(1), registries));
        return PriceLinesFormatter.of(
                PriceHintCalculator.held(
                        whole.total(),
                        prices.buyPrice(prices.soldAs(offered.itemId())),
                        one.total(),
                        stack.getCount(),
                        shift));
    }

    /** Whether it is altered only decides about asking, which the server does: prices ignore it. */
    private static TradeStackEntity of(ItemStack stack, HolderLookup.Provider registries) {
        return ItemTradeStackMapper.of(stack, registries, item -> DataComponentPatch.EMPTY);
    }

    /** The reason line, only shown inside the Codex. */
    private static List<Component> why(boolean inCodex, String key, ChatFormatting colour) {
        return inCodex ? List.of(Component.translatable(key).withStyle(colour)) : List.of();
    }
}
