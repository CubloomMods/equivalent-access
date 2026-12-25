package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.domain.PriceHint;
import com.equivalentaccess.features.codex.integration.ItemTradeStacks;
import com.equivalentaccess.features.trade.domain.Appraiser;
import com.equivalentaccess.features.trade.domain.SaleQuote;
import com.equivalentaccess.features.trade.domain.TradeStack;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.features.value.domain.SoldAs;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The lines a hovered item gets about its price, or about why it cannot be sold. */
final class SaleHint {
    private SaleHint() {}

    /**
     * What the stack sells for, and with shift more. Why it cannot be sold is said only inside the
     * Codex; elsewhere such an item gets no line.
     */
    static List<Component> lines(
            PriceList prices,
            Predicate<String> locked,
            ItemStack stack,
            HolderLookup.Provider registries,
            boolean inCodex,
            boolean shift) {
        Appraiser appraiser = new Appraiser(prices);
        TradeStack offered = ItemTradeStacks.of(stack, registries);
        SaleQuote whole = appraiser.appraise(offered);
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
        SaleQuote one = appraiser.appraise(ItemTradeStacks.of(stack.copyWithCount(1), registries));
        return PriceLines.of(
                PriceHint.held(
                        whole.total(),
                        prices.buyPrice(SoldAs.itemId(offered.itemId())),
                        one.total(),
                        stack.getCount(),
                        shift));
    }

    private static List<Component> why(boolean inCodex, String key, ChatFormatting colour) {
        return inCodex ? List.of(Component.translatable(key).withStyle(colour)) : List.of();
    }
}
