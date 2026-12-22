package com.equivalentaccess.summon;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

import java.util.List;
import java.util.Optional;

/** One use. Right-click to summon the entity stored on the sigil next to you; consumed only if the summon succeeds. */
public final class SummonSigilItem extends Item {
    private final SummonService service = new SummonService();

    public SummonSigilItem(Properties properties) {
        super(properties);
    }

    static Optional<ResourceLocation> targetOf(ItemStack stack) {
        return Optional.ofNullable(stack.get(SummonSlice.TARGET.get()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.fail(stack);

        Optional<ResourceLocation> target = targetOf(stack);
        if (target.isEmpty()) return InteractionResultHolder.fail(stack);
        Optional<Component> error = service.summon(sp, target.get());
        if (error.isPresent()) {
            sp.displayClientMessage(error.get().copy().withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        stack.shrink(1);
        level.playSound(null, sp.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0f, 0.6f);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public Component getName(ItemStack stack) {
        Component who = targetOf(stack)
                .map(id -> (Component) Component.translatableWithFallback("entity." + id.getNamespace() + "." + id.getPath(), id.getPath()))
                .orElse(Component.literal("?"));
        return Component.translatable("item.equivalent_access.summon_sigil.named", who);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.equivalent_access.sigil").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.equivalent_access.sigil_once").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
