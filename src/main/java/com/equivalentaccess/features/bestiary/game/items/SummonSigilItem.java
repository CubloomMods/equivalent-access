package com.equivalentaccess.features.bestiary.game.items;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.bestiary.domain.entities.SummonPlacementEntity;
import com.equivalentaccess.features.bestiary.domain.usecases.SummonCreatureParams;
import com.equivalentaccess.features.bestiary.domain.usecases.SummonCreatureUseCase;
import com.equivalentaccess.features.bestiary.game.gateways.LevelSummonWorldGateway;
import com.equivalentaccess.features.bestiary.game.registries.SummonItemsRegistry;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Right-click a block to summon the entity stored on the sigil where you clicked, like a spawn egg
 * (on top of a solid block, in place of a block you can walk through). One sigil is used up per
 * summon, and only if it succeeds. Sigils stack to 64.
 */
public final class SummonSigilItem extends Item {

    /** Decides whether a sigil works here, and spawns. */
    private final SummonCreatureUseCase summon;

    /** A sigil that summons through {@code summon}. */
    public SummonSigilItem(Properties properties, SummonCreatureUseCase summon) {
        super(properties);
        this.summon = summon;
    }

    /** The creature on the stack. */
    static Optional<ResourceLocation> targetOf(ItemStack stack) {
        return Optional.ofNullable(stack.get(SummonItemsRegistry.TARGET.get()));
    }

    /** Summons at the clicked block; the sigil is used up only on success. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayer player)) return InteractionResult.FAIL;
        ItemStack stack = context.getItemInHand();
        Optional<ResourceLocation> target = targetOf(stack);
        if (target.isEmpty()) return InteractionResult.FAIL;

        BlockPos clicked = context.getClickedPos();
        boolean solid = !level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty();
        SummonPlacementEntity placement =
                SummonPlacementEntity.of(solid, context.getClickedFace() == Direction.UP);
        BlockPos spot =
                placement.besideClicked() ? clicked.relative(context.getClickedFace()) : clicked;
        Optional<Failure> failure =
                summon.execute(
                        new SummonCreatureParams(
                                target.get().toString(),
                                new LevelSummonWorldGateway(player, spot, placement.onTop())));
        if (failure.isPresent()) {
            player.displayClientMessage(
                    message(failure.get(), target.get()).withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        stack.shrink(1);
        level.playSound(
                null,
                spot,
                SoundEvent.createVariableRangeEvent(ModIdFormatter.id(Constants.Summon.USE_SOUND)),
                SoundSource.PLAYERS,
                1.0f,
                0.6f);
        return InteractionResult.CONSUME;
    }

    /** Why the sigil did not work, for the player. */
    private static MutableComponent message(Failure failure, ResourceLocation target) {
        return switch (failure.reason()) {
            case NOT_ALLOWED ->
                    Component.translatable(
                            "message.equivalent_access.summon_not_allowed", target.toString());
            case NOT_FOUND ->
                    Component.translatable(
                            "message.equivalent_access.summon_unknown", target.toString());
            case NO_ROOM -> Component.translatable("message.equivalent_access.summon_no_room");
            case PEACEFUL -> Component.translatable("message.equivalent_access.summon_peaceful");
            default -> Component.translatable("message.equivalent_access.summon_failed");
        };
    }

    /** Aimed at the air there is nowhere to put it: say so, and keep the sigil. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            sp.displayClientMessage(
                    Component.translatable("message.equivalent_access.summon_aim")
                            .withStyle(ChatFormatting.YELLOW),
                    true);
        }
        return InteractionResultHolder.fail(stack);
    }

    /** The item name, told from what the stack holds. */
    @Override
    public Component getName(ItemStack stack) {
        Component who =
                targetOf(stack)
                        .map(id ->
                                (Component)
                                        Component.translatableWithFallback(
                                                "entity." + id.getNamespace() + "." + id.getPath(),
                                                id.getPath()))
                        .orElse(Component.literal("?"));
        return Component.translatable("item.equivalent_access.summon_sigil.named", who);
    }

    /** Says in the tooltip what using the item does. */
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.sigil")
                        .withStyle(ChatFormatting.GRAY));
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.sigil_once")
                        .withStyle(ChatFormatting.DARK_PURPLE));
    }
}
