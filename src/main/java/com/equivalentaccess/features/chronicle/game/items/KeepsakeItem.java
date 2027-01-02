package com.equivalentaccess.features.chronicle.game.items;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.chronicle.IncomeSlice;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.usecases.GrantStoryParams;
import com.equivalentaccess.features.chronicle.domain.usecases.GrantStoryUseCase;
import com.equivalentaccess.features.chronicle.game.repositories.PlayerChronicleRepository;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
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

/** Right-click to receive one free story, named by the item's component. */
public final class KeepsakeItem extends Item {
    /** The stories that exist. */
    private final StoryRepository stories;

    /** Grants what a keepsake names. */
    private final GrantStoryUseCase grant;

    /** Whether the world has the feature on. */
    private final BooleanSupplier on;

    /** A keepsake that names stories from {@code stories} and grants through {@code grant}. */
    public KeepsakeItem(
            Properties properties,
            StoryRepository stories,
            GrantStoryUseCase grant,
            BooleanSupplier on) {
        super(properties);
        this.on = on;
        this.stories = stories;
        this.grant = grant;
    }

    /** The story id on the stack, empty when it has none. */
    static String storyOf(ItemStack stack) {
        return stack.getOrDefault(IncomeSlice.KEEPSAKE_STORY.get(), "");
    }

    /** Grants the story and uses up the keepsake; an unknown or maxed story keeps it. */
    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.fail(stack);
        if (!on.getAsBoolean()) {
            sp.displayClientMessage(
                    Component.translatable("message.equivalent_access.feature_off"), true);
            return InteractionResultHolder.fail(stack);
        }

        Optional<Failure> refused =
                grant.execute(
                        new GrantStoryParams(
                                storyOf(stack),
                                new PlayerChronicleRepository(sp),
                                IncomeSlice.gameTime(sp)));
        String name = stories.find(storyOf(stack)).map(StoryEntity::name).orElse(storyOf(stack));
        if (refused.isPresent()) {
            String key =
                    refused.get().reason() == Enums.FailureReason.LIMIT_REACHED
                            ? "story_maxed"
                            : "keepsake_unknown";
            sp.displayClientMessage(
                    Component.translatable("message.equivalent_access." + key, name)
                            .withStyle(ChatFormatting.RED),
                    true);
            return InteractionResultHolder.fail(stack);
        }
        stack.shrink(1);
        sp.displayClientMessage(
                Component.translatable(
                        "message.equivalent_access.keepsake_signed",
                        Component.literal(name).withStyle(ChatFormatting.AQUA)),
                true);
        level.playSound(
                null,
                sp.blockPosition(),
                SoundEvent.createVariableRangeEvent(
                        ModIdFormatter.id(Constants.Income.KEEPSAKE_SOUND)),
                SoundSource.PLAYERS,
                1f,
                1f);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /** The item name, told from what the stack holds. */
    @Override
    public Component getName(ItemStack stack) {
        String id = storyOf(stack);
        String shown = stories.find(id).map(StoryEntity::name).orElse(id);
        return Component.translatable("item.equivalent_access.keepsake.named", shown);
    }

    /** Says in the tooltip what using the item does. */
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(
                Component.translatable("tooltip.equivalent_access.keepsake")
                        .withStyle(ChatFormatting.GRAY));
    }
}
