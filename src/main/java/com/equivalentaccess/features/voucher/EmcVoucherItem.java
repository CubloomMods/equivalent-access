package com.equivalentaccess.features.voucher;

import com.equivalentaccess.shared.codex.Fmt;
import com.equivalentaccess.shared.platform.ProjectE;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Right-click to bank the voucher's EMC into your ProjectE account. The tier only changes the look
 * and name; the amount is a data component.
 */
public final class EmcVoucherItem extends Item {
    private final String tier;

    private final ProjectE projectE;

    /** A voucher of one tier, banked through {@code projectE}. */
    EmcVoucherItem(Properties properties, String tier, ProjectE projectE) {
        super(properties);
        this.projectE = projectE;
        this.tier = tier;
    }

    /** The EMC on the stack, 0 when it has none. */
    public static long amountOf(ItemStack stack) {
        return stack.getOrDefault(VoucherSlice.EMC.get(), 0L);
    }

    /** Banks the EMC and uses up one voucher. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        long amount = amountOf(stack);
        if (amount <= 0) return InteractionResultHolder.fail(stack);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);

        if (player instanceof ServerPlayer sp && projectE.wallet(sp).add(amount)) {
            stack.shrink(1);
            sp.displayClientMessage(
                    Component.translatable(
                            "message.equivalent_access.voucher_redeemed",
                            Component.literal(Fmt.full(amount)).withStyle(ChatFormatting.AQUA)),
                    true);
            level.playSound(
                    null,
                    sp.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_RESONATE,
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
                "item.equivalent_access.emc_voucher.named",
                Component.translatable("tier.equivalent_access." + tier),
                Fmt.full(amountOf(stack)));
    }

    /** Says in the tooltip what using the item does. */
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable(
                                "tooltip.equivalent_access.voucher",
                                Component.literal(Fmt.full(amountOf(stack)))
                                        .withStyle(ChatFormatting.AQUA))
                        .withStyle(ChatFormatting.GRAY));
    }
}
