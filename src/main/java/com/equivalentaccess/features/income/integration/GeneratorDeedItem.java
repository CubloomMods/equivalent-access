package com.equivalentaccess.features.income.integration;

import com.equivalentaccess.features.income.data.GeneratorCatalog;
import com.equivalentaccess.features.income.domain.Generator;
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

/** Right-click to receive one free generator, named by the item's component. */
public final class GeneratorDeedItem extends Item {
    public GeneratorDeedItem(Properties properties) {
        super(properties);
    }

    static String generatorOf(ItemStack stack) {
        return stack.getOrDefault(IncomeSlice.DEED_GENERATOR.get(), "");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.fail(stack);

        var gen = GeneratorCatalog.find(generatorOf(stack));
        if (gen.isEmpty() || !Ledger.grant(sp, gen.get().id())) {
            sp.displayClientMessage(
                    Component.translatable(
                                    "message.equivalent_access.deed_unknown", generatorOf(stack))
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResultHolder.fail(stack);
        }
        stack.shrink(1);
        sp.displayClientMessage(
                Component.translatable(
                        "message.equivalent_access.deed_signed",
                        Component.literal(gen.get().name()).withStyle(ChatFormatting.AQUA)),
                true);
        level.playSound(
                null,
                sp.blockPosition(),
                SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS,
                0.6f,
                1.4f);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public Component getName(ItemStack stack) {
        String id = generatorOf(stack);
        String shown = GeneratorCatalog.find(id).map(Generator::name).orElse(id);
        return Component.translatable("item.equivalent_access.generator_deed.named", shown);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.deed")
                        .withStyle(ChatFormatting.GRAY));
    }
}
