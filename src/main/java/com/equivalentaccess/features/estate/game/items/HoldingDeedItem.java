package com.equivalentaccess.features.estate.game.items;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.estate.IncomeSlice;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.usecases.GrantHoldingParams;
import com.equivalentaccess.features.estate.domain.usecases.GrantHoldingUseCase;
import com.equivalentaccess.features.estate.game.repositories.PlayerEstateRepository;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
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

/** Right-click to receive one free holding, named by the item's component. */
public final class HoldingDeedItem extends Item {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** Grants what a deed names. */
    private final GrantHoldingUseCase grant;

    /** A deed that names holdings from {@code holdings} and grants through {@code grant}. */
    public HoldingDeedItem(
            Properties properties, HoldingRepository holdings, GrantHoldingUseCase grant) {
        super(properties);
        this.holdings = holdings;
        this.grant = grant;
    }

    /** The holding id on the stack, empty when it has none. */
    static String holdingOf(ItemStack stack) {
        return stack.getOrDefault(IncomeSlice.DEED_HOLDING.get(), "");
    }

    /** Grants the holding and uses up the deed; an unknown or maxed holding keeps it. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.fail(stack);

        Optional<Failure> refused =
                grant.execute(
                        new GrantHoldingParams(
                                holdingOf(stack),
                                new PlayerEstateRepository(sp),
                                IncomeSlice.gameTime(sp)));
        String name =
                holdings.find(holdingOf(stack)).map(HoldingEntity::name).orElse(holdingOf(stack));
        if (refused.isPresent()) {
            String key =
                    refused.get().reason() == Enums.FailureReason.LIMIT_REACHED
                            ? "holding_maxed"
                            : "deed_unknown";
            sp.displayClientMessage(
                    Component.translatable("message.equivalent_access." + key, name)
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResultHolder.fail(stack);
        }
        stack.shrink(1);
        sp.displayClientMessage(
                Component.translatable(
                        "message.equivalent_access.deed_signed",
                        Component.literal(name).withStyle(ChatFormatting.AQUA)),
                true);
        level.playSound(
                null,
                sp.blockPosition(),
                SoundEvent.createVariableRangeEvent(ModIdFormatter.id(Constants.Income.DEED_SOUND)),
                SoundSource.PLAYERS,
                1f,
                1f);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /** The item name, told from what the stack holds. */
    @Override
    public Component getName(ItemStack stack) {
        String id = holdingOf(stack);
        String shown = holdings.find(id).map(HoldingEntity::name).orElse(id);
        return Component.translatable("item.equivalent_access.holding_deed.named", shown);
    }

    /** Says in the tooltip what using the item does. */
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.deed")
                        .withStyle(ChatFormatting.GRAY));
    }
}
