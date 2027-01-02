package com.equivalentaccess.features.economy.game.items;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.economy.game.registries.VoucherItemsRegistry;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Right-click to bank the voucher's coins. The tier only changes the look and name; the amount is a
 * data component.
 */
public final class CoinVoucherItem extends Item {
    /** The voucher's tier, part of its name. */
    private final String tier;

    /** The players' money. */
    private final AccountsService accounts;

    /** A voucher of one tier, banked in {@code accounts}. */
    public CoinVoucherItem(Properties properties, String tier, AccountsService accounts) {
        super(properties);
        this.accounts = accounts;
        this.tier = tier;
    }

    /** The money on the stack, 0 when it has none. */
    static long amountOf(ItemStack stack) {
        return stack.getOrDefault(VoucherItemsRegistry.COINS.get(), 0L);
    }

    /** Banks the coins and uses up one voucher. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        long amount = amountOf(stack);
        if (amount <= 0) return InteractionResultHolder.fail(stack);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);

        if (player instanceof ServerPlayer sp && accounts.of(sp).add(amount)) {
            stack.shrink(1);
            sp.displayClientMessage(
                    Component.translatable(
                            "message.equivalent_access.voucher_redeemed",
                            CoinLabelsFormatter.component(amount).withStyle(ChatFormatting.AQUA)),
                    true);
            level.playSound(
                    null,
                    sp.blockPosition(),
                    SoundEvent.createVariableRangeEvent(
                            ModIdFormatter.id(Constants.Voucher.USE_SOUND)),
                    SoundSource.PLAYERS,
                    0.8f,
                    1.2f);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }
        return InteractionResultHolder.fail(stack);
    }

    /** The item name, told from what the stack holds. */
    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                "item.equivalent_access.coin_voucher.named",
                Component.translatable("tier.equivalent_access." + tier),
                CoinLabelsFormatter.component(amountOf(stack)));
    }

    /** Says in the tooltip what using the item does. */
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable(
                                "tooltip.equivalent_access.voucher",
                                CoinLabelsFormatter.component(amountOf(stack))
                                        .withStyle(ChatFormatting.AQUA))
                        .withStyle(ChatFormatting.GRAY));
    }
}
