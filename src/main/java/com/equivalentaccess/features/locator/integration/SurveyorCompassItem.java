package com.equivalentaccess.features.locator.integration;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Reusable. Right-click to find the nearest structure stored on the compass; tells you the
 * direction and distance.
 */
public final class SurveyorCompassItem extends Item {
    private final LocatorService service = new LocatorService();

    public SurveyorCompassItem(Properties properties) {
        super(properties);
    }

    static String targetOf(ItemStack stack) {
        return stack.getOrDefault(LocatorSlice.TARGET.get(), "");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp) || targetOf(stack).isEmpty())
            return InteractionResultHolder.fail(stack);

        var result = service.locate(sp, targetOf(stack));
        sp.displayClientMessage(
                result.message()
                        .copy()
                        .withStyle(result.success() ? ChatFormatting.AQUA : ChatFormatting.RED),
                false);
        sp.getCooldowns().addCooldown(this, 40);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public Component getName(ItemStack stack) {
        String t = targetOf(stack);
        String shown = t.startsWith("#") ? t.substring(1) : t;
        int colon = shown.indexOf(':');
        String key =
                colon > 0
                        ? "structure."
                                + shown.substring(0, colon)
                                + "."
                                + shown.substring(colon + 1)
                        : shown;
        String pretty = shown.substring(colon + 1).replace('_', ' ');
        pretty =
                pretty.isEmpty()
                        ? pretty
                        : Character.toUpperCase(pretty.charAt(0)) + pretty.substring(1);
        return Component.translatable(
                "item.equivalent_access.surveyor_compass.named",
                Component.translatableWithFallback(key, pretty));
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.compass")
                        .withStyle(ChatFormatting.GRAY));
    }
}
