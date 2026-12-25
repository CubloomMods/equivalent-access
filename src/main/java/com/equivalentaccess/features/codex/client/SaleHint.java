package com.equivalentaccess.features.codex.client;

import com.equivalentaccess.features.codex.integration.ItemTradeStacks;
import com.equivalentaccess.features.trade.domain.Appraiser;
import com.equivalentaccess.features.trade.domain.SaleQuote;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.platform.CoinLabels;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The lines a hovered inventory item gets about selling it. */
final class SaleHint {
    private SaleHint() {}

    /** What one and the whole stack would pay, or why it cannot be sold. */
    static List<Component> lines(PriceList prices, ItemStack stack) {
        Appraiser appraiser = new Appraiser(prices);
        SaleQuote one = appraiser.appraise(ItemTradeStacks.of(stack.copyWithCount(1)));
        List<Component> lines = new ArrayList<>();
        if (!one.untradable().isEmpty()) {
            String why =
                    prices.hasValue(ItemTradeStacks.of(stack).itemId())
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
            long all = appraiser.appraise(ItemTradeStacks.of(stack)).total();
            lines.add(
                    Component.translatable(
                                    "screen.equivalent_access.sell_all", CoinLabels.component(all))
                            .withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }
}
