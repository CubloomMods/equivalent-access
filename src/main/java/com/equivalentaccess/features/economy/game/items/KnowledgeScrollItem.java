package com.equivalentaccess.features.economy.game.items;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.domain.usecases.LearnKnowledgeSetParams;
import com.equivalentaccess.features.economy.domain.usecases.LearnKnowledgeSetUseCase;
import com.equivalentaccess.features.economy.game.gateways.PlayerLearnerGateway;
import com.equivalentaccess.features.economy.game.registries.KnowledgeItemsRegistry;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import com.equivalentaccess.shared.text.formatters.NameFormatter;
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

/** Right-click to learn every item of the scroll's knowledge set. */
public final class KnowledgeScrollItem extends Item {
    /** Teaches a set. */
    private final LearnKnowledgeSetUseCase learn;

    /** The players' accounts. */
    private final AccountsService accounts;

    /** Which items have a value. */
    private final PriceListService prices;

    /** A scroll that teaches through {@code learn}. */
    public KnowledgeScrollItem(
            Properties properties,
            LearnKnowledgeSetUseCase learn,
            AccountsService accounts,
            PriceListService prices) {
        super(properties);
        this.learn = learn;
        this.accounts = accounts;
        this.prices = prices;
    }

    /** The set the stack teaches, the starter set when it names none. */
    static String setOf(ItemStack stack) {
        return stack.getOrDefault(
                KnowledgeItemsRegistry.SET.get(), Constants.Knowledge.DEFAULT_SET);
    }

    /** Teaches the set and uses up the scroll; a scroll with nothing new is kept. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.fail(stack);

        String setId = setOf(stack);
        Optional<Integer> learned =
                learn.execute(
                        new LearnKnowledgeSetParams(
                                setId, new PlayerLearnerGateway(accounts, prices, sp)));
        if (learned.isEmpty()) {
            sp.displayClientMessage(
                    Component.translatable("message.equivalent_access.unknown_set", setId)
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResultHolder.fail(stack);
        }
        if (learned.get() == 0) { // nothing new: keep the scroll for later instead of wasting it
            sp.displayClientMessage(
                    Component.translatable("message.equivalent_access.scroll_known")
                            .withStyle(ChatFormatting.YELLOW),
                    true);
            return InteractionResultHolder.fail(stack);
        }
        stack.shrink(1);
        sp.displayClientMessage(
                Component.translatable(
                        "message.equivalent_access.scroll_read",
                        Component.literal(String.valueOf(learned.get()))
                                .withStyle(ChatFormatting.AQUA)),
                true);
        level.playSound(
                null,
                sp.blockPosition(),
                SoundEvent.createVariableRangeEvent(
                        ModIdFormatter.id(Constants.Knowledge.USE_SOUND)),
                SoundSource.PLAYERS,
                0.8f,
                1.0f);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /** The item name, told from what the stack holds. */
    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                "item.equivalent_access.knowledge_scroll.named",
                NameFormatter.capitalized(setOf(stack)));
    }

    /** Says in the tooltip what using the item does. */
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.scroll")
                        .withStyle(ChatFormatting.GRAY));
    }
}
