package com.equivalentaccess.features.locator.integration;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.constants.LocatorConstants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.locator.domain.Bearing;
import com.equivalentaccess.features.locator.domain.StructureSpot;
import com.equivalentaccess.features.locator.usecases.LocateStructureParams;
import com.equivalentaccess.features.locator.usecases.LocateStructureResult;
import com.equivalentaccess.features.locator.usecases.LocateStructureUseCase;
import com.equivalentaccess.shared.platform.ProjectE;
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

/** Reusable. Right-click to find the nearest structure stored on the compass. */
public final class SurveyorCompassItem extends Item {
    private final LocateStructureUseCase locate;
    private final ProjectE projectE;

    SurveyorCompassItem(Properties properties, LocateStructureUseCase locate, ProjectE projectE) {
        super(properties);
        this.locate = locate;
        this.projectE = projectE;
    }

    static String targetOf(ItemStack stack) {
        return stack.getOrDefault(LocatorSlice.TARGET.get(), "");
    }

    static String prettyName(String target) {
        String t = target.startsWith("#") ? target.substring(1) : target;
        String path = t.substring(t.indexOf(':') + 1);
        path = path.substring(path.lastIndexOf('/') + 1).replace('_', ' ');
        return path.isEmpty() ? path : Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        String target = targetOf(stack);
        if (!(player instanceof ServerPlayer sp) || target.isEmpty()) {
            return InteractionResultHolder.fail(stack);
        }
        LocateStructureResult result =
                locate.execute(
                        new LocateStructureParams(
                                target, new LevelStructureSearch(sp), projectE.wallet(sp)));
        ChatFormatting color =
                result.failure().isEmpty() ? ChatFormatting.AQUA : ChatFormatting.RED;
        sp.displayClientMessage(message(target, result).withStyle(color), false);
        sp.getCooldowns().addCooldown(this, LocatorConstants.COOLDOWN_TICKS);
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

    private static net.minecraft.network.chat.MutableComponent message(
            String target, LocateStructureResult result) {
        if (result.spot().isPresent() && result.bearing().isPresent()) {
            Bearing bearing = result.bearing().get();
            StructureSpot spot = result.spot().get();
            return Component.translatable(
                    "message.equivalent_access.locate_found",
                    prettyName(target),
                    bearing.distance(),
                    Component.translatable("direction.equivalent_access." + bearing.direction()),
                    spot.x(),
                    spot.z());
        }
        Enums.FailureReason reason =
                result.failure().map(Failure::reason).orElse(Enums.FailureReason.NOT_FOUND);
        return switch (reason) {
            case BROKEN ->
                    Component.translatable("message.equivalent_access.locate_unknown", target);
            case CANNOT_AFFORD ->
                    Component.translatable("message.equivalent_access.locate_cost", result.cost());
            default -> Component.translatable("message.equivalent_access.locate_none");
        };
    }
}
