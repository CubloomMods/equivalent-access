package com.equivalentaccess.features.knowledge.integration;

import com.equivalentaccess.features.knowledge.data.KnowledgeSetRepository;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import java.util.List;
import java.util.Locale;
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

/** Right-click to learn every item of the scroll's knowledge set in your Transmutation Table. */
public final class KnowledgeScrollItem extends Item {
    private final KnowledgeSetRepository repository;

    public KnowledgeScrollItem(Properties properties, KnowledgeSetRepository repository) {
        super(properties);
        this.repository = repository;
    }

    static String setOf(ItemStack stack) {
        return stack.getOrDefault(KnowledgeSlice.SET.get(), "starter");
    }

    static String pretty(String id) {
        String s = id.replace('_', ' ');
        return s.isEmpty() ? s : s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.fail(stack);

        String setId = setOf(stack);
        var items = repository.resolve(setId);
        if (items.isEmpty()) {
            sp.displayClientMessage(
                    Component.translatable("message.equivalent_access.unknown_set", setId)
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResultHolder.fail(stack);
        }
        int learned = 0;
        for (Item item : items.get()) {
            if (ProjectEBridge.learn(sp, item)) learned++;
        }
        if (learned == 0) { // nothing new: keep the scroll for later instead of wasting it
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
                        Component.literal(String.valueOf(learned)).withStyle(ChatFormatting.AQUA)),
                true);
        level.playSound(
                null,
                sp.blockPosition(),
                SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.PLAYERS,
                0.8f,
                1.0f);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                "item.equivalent_access.knowledge_scroll.named", pretty(setOf(stack)));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.scroll")
                        .withStyle(ChatFormatting.GRAY));
    }
}
