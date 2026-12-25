package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.integration.ItemTradeStacks;
import com.equivalentaccess.features.trade.domain.Appraiser;
import com.equivalentaccess.features.trade.domain.SaleQuote;
import com.equivalentaccess.features.trade.domain.TradeStack;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.platform.CoinLabels;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The lines a hovered inventory item gets about selling it. */
final class SaleHint {
    private SaleHint() {}

    /** What one and the whole stack would pay, or why it cannot be sold. */
    static List<Component> lines(
            PriceList prices,
            Predicate<String> locked,
            ItemStack stack,
            HolderLookup.Provider registries) {
        Appraiser appraiser = new Appraiser(prices);
        SaleQuote whole = appraiser.appraise(ItemTradeStacks.of(stack, registries));
        TradeStack offered = ItemTradeStacks.of(stack, registries);
        if (offered.worstHolding() == Enums.Holding.HOLDS) {
            return List.of(
                    Component.translatable("screen.equivalent_access.holds_items")
                            .withStyle(ChatFormatting.RED));
        }
        if (offered.holdsALock()
                || locked.test(offered.itemId())
                || whole.learns().stream().anyMatch(locked)) {
            return List.of(
                    Component.translatable("screen.equivalent_access.locked")
                            .withStyle(ChatFormatting.GOLD));
        }
        SaleQuote one = appraiser.appraise(ItemTradeStacks.of(stack.copyWithCount(1), registries));
        List<Component> lines = new ArrayList<>();
        if (!one.untradable().isEmpty()) {
            String why =
                    prices.hasValue(ItemTradeStacks.of(stack, registries).itemId())
                            ? "screen.equivalent_access.holds_unsellable"
                            : "screen.equivalent_access.unsellable";
            lines.add(Component.translatable(why).withStyle(ChatFormatting.RED));
            return lines;
        }
        lines.add(
                Component.translatable(
                                "screen.equivalent_access.sell_one",
                                CoinLabels.component(one.total()))
                        .withStyle(ChatFormatting.GRAY));
        if (stack.getCount() > 1) {
            lines.add(
                    Component.translatable(
                                    "screen.equivalent_access.sell_all",
                                    CoinLabels.component(whole.total()))
                            .withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }
}
