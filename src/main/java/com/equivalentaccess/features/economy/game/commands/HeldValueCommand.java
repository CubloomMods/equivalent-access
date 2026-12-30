package com.equivalentaccess.features.economy.game.commands;

import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.equivalentaccess.features.economy.domain.entities.TableLineEntity;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.domain.usecases.SetHeldValueParams;
import com.equivalentaccess.features.economy.domain.usecases.SetHeldValueResult;
import com.equivalentaccess.features.economy.domain.usecases.SetHeldValueUseCase;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.economy.game.mappers.StackDataMapper;
import com.equivalentaccess.shared.platform.commands.RootCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Map;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * {@code /equivalentaccess value set hand} and {@code value data}: prices written from the item in
 * hand, so that no one types data names.
 */
public final class HeldValueCommand {
    /** Writes the price. */
    private final SetHeldValueUseCase price;

    /** Says which data the item's rules read. */
    private final PriceListService prices;

    /** Prices held items with {@code price}. */
    public HeldValueCommand(SetHeldValueUseCase price, PriceListService prices) {
        this.price = price;
        this.prices = prices;
    }

    /** Adds the subcommands. */
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                RootCommand.literal()
                        .then(
                                Commands.literal("value")
                                        .then(
                                                Commands.literal("data")
                                                        .requires(RootCommand::isOperator)
                                                        .executes(this::data))
                                        .then(
                                                Commands.literal("set")
                                                        .requires(RootCommand::isOperator)
                                                        .then(hand()))));
    }

    /** {@code hand <value> [component]}. */
    private com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> hand() {
        return Commands.literal("hand")
                .then(
                        Commands.argument("value", LongArgumentType.longArg(1))
                                .executes(c -> set(c, Optional.empty()))
                                .then(
                                        Commands.argument(
                                                        "component", ResourceLocationArgument.id())
                                                .suggests((c, b) ->
                                                        SharedSuggestionProvider.suggest(
                                                                found(c.getSource())
                                                                        .keySet()
                                                                        .stream()
                                                                        .map(
                                                                                DataKeyEntity
                                                                                        ::component),
                                                                b))
                                                .executes(c ->
                                                        set(
                                                                c,
                                                                Optional.of(
                                                                        ResourceLocationArgument
                                                                                .getId(
                                                                                        c,
                                                                                        "component")
                                                                                .toString())))));
    }

    /** What the sender holds could be priced by; nothing for a console. */
    private static Map<DataKeyEntity, DataReadEntity> found(CommandSourceStack source) {
        return Optional.ofNullable(source.getPlayer())
                .map(player ->
                        StackDataMapper.found(player.getMainHandItem(), source.registryAccess()))
                .orElseGet(Map::of);
    }

    /** Lists the held item's data, each component with a click that copies it. */
    private int data(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        source.getPlayerOrException();
        Map<DataKeyEntity, DataReadEntity> found = found(source);
        if (found.isEmpty()) say(source, line("value_data_none"));
        found.forEach((key, read) ->
                say(
                        source,
                        Component.literal("  ")
                                .append(copied(key.component()))
                                .append(
                                        key.field().map(field -> " " + field).orElse("")
                                                + ": "
                                                + read.describe())));
        return found.size();
    }

    /** Sets the price of what the sender holds. */
    private int set(CommandContext<CommandSourceStack> context, Optional<String> component)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ItemStack stack = source.getPlayerOrException().getMainHandItem();
        if (stack.isEmpty()) {
            source.sendFailure(line("value_empty_hand"));
            return 0;
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        long value = LongArgumentType.getLong(context, "value");
        Map<DataKeyEntity, DataReadEntity> read =
                StackDataMapper.of(stack, source.registryAccess(), prices.keys(id));
        Map<DataKeyEntity, DataReadEntity> found = found(source);
        SetHeldValueResult result =
                price.execute(new SetHeldValueParams(id, value, component, read, found));
        String coins = CoinLabelsFormatter.readable(value).getString();
        return switch (result.outcome()) {
            case VALUE_SET -> {
                tell(source, line("value_set", id, coins));
                if (!found.isEmpty()) say(source, line("value_hand_data_hint"));
                yield 1;
            }
            case LINE_SET -> {
                TableLineEntity written = result.line().orElseThrow();
                tell(
                        source,
                        line(
                                "value_hand_line",
                                written.entry(),
                                written.name(),
                                coins,
                                written.key().component()));
                yield 1;
            }
            case SEVERAL_TABLES ->
                    fail(source, "value_hand_several", String.join(", ", result.components()));
            case NOT_ON_ITEM -> fail(source, "value_hand_not_on_item");
            case MANY_ENTRIES -> fail(source, "value_hand_many");
            case HIGHER_LEVEL -> fail(source, "value_hand_level");
            case MULTIPLIER -> fail(source, "value_hand_multiplier");
            case ONE_RULE_ENTRY ->
                    fail(source, "value_hand_one_rule", result.line().orElseThrow().entry());
            case BROKEN -> fail(source, "value_file_broken");
        };
    }

    /** The component's id, copied by a click. */
    private static Component copied(String id) {
        return Component.literal(id)
                .withStyle(style ->
                        style.withUnderlined(true)
                                .withClickEvent(
                                        new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, id)));
    }

    /** One translated line. */
    private static Component line(String key, Object... args) {
        return Component.translatable("message.equivalent_access." + key, args);
    }

    /** Answers the sender only. */
    private static void say(CommandSourceStack source, Component line) {
        source.sendSuccess(() -> line, false);
    }

    /** Answers the sender and tells the other operators, as a change was made. */
    private static void tell(CommandSourceStack source, Component line) {
        source.sendSuccess(() -> line, true);
    }

    /** Says why nothing was changed. */
    private static int fail(CommandSourceStack source, String key, Object... args) {
        source.sendFailure(line(key, args));
        return 0;
    }
}
