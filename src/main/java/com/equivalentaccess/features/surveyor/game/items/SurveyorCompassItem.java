package com.equivalentaccess.features.surveyor.game.items;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import com.equivalentaccess.features.economy.money.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.surveyor.LocatorSlice;
import com.equivalentaccess.features.surveyor.domain.entities.BearingEntity;
import com.equivalentaccess.features.surveyor.domain.entities.StructureSpotEntity;
import com.equivalentaccess.features.surveyor.domain.usecases.LocateStructureParams;
import com.equivalentaccess.features.surveyor.domain.usecases.LocateStructureResult;
import com.equivalentaccess.features.surveyor.domain.usecases.LocateStructureUseCase;
import com.equivalentaccess.features.surveyor.game.gateways.LevelStructureSearchGateway;
import com.equivalentaccess.shared.text.formatters.NameFormatter;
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
    /** Searches and charges. */
    private final LocateStructureUseCase locate;

    /** The players' money. */
    private final AccountsService accounts;

    /** A compass that searches through {@code locate}. */
    public SurveyorCompassItem(
            Properties properties, LocateStructureUseCase locate, AccountsService accounts) {
        super(properties);
        this.locate = locate;
        this.accounts = accounts;
    }

    /** The structure or tag on the stack, empty when it has none. */
    static String targetOf(ItemStack stack) {
        return stack.getOrDefault(LocatorSlice.TARGET.get(), "");
    }

    /** Searches, reports and rests for a short while. */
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
                                target, new LevelStructureSearchGateway(sp), accounts.of(sp)));
        ChatFormatting color =
                result.failure().isEmpty() ? ChatFormatting.AQUA : ChatFormatting.RED;
        sp.displayClientMessage(message(target, result).withStyle(color), false);
        sp.getCooldowns().addCooldown(this, Constants.Locator.COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /** The item name, told from what the stack holds. */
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
        String pretty = NameFormatter.capitalized(shown.substring(colon + 1));
        return Component.translatable(
                "item.equivalent_access.surveyor_compass.named",
                Component.translatableWithFallback(key, pretty));
    }

    /** Says in the tooltip what using the item does. */
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.compass")
                        .withStyle(ChatFormatting.GRAY));
    }

    /** What the player is told of a search. */
    private static net.minecraft.network.chat.MutableComponent message(
            String target, LocateStructureResult result) {
        if (result.spot().isPresent() && result.bearing().isPresent()) {
            BearingEntity bearing = result.bearing().get();
            StructureSpotEntity spot = result.spot().get();
            return Component.translatable(
                    "message.equivalent_access.locate_found",
                    NameFormatter.lastSegment(target),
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
                    Component.translatable(
                            "message.equivalent_access.locate_cost",
                            CoinLabelsFormatter.component(result.cost()));
            default -> Component.translatable("message.equivalent_access.locate_none");
        };
    }
}
