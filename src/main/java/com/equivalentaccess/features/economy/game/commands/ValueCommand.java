package com.equivalentaccess.features.economy.game.commands;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.formatters.AmountTextFormatter;
import com.equivalentaccess.features.economy.domain.formatters.IngredientListFormatter;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import com.equivalentaccess.features.economy.domain.usecases.ReportValuesParams;
import com.equivalentaccess.features.economy.domain.usecases.ReportValuesResult;
import com.equivalentaccess.features.economy.domain.usecases.ReportValuesUseCase;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.economy.game.mappers.StackDataMapper;
import com.equivalentaccess.shared.platform.commands.RootCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * {@code /equivalentaccess value get|report|set|reset|remove|learns}: {@code get} for everyone, the
 * rest for operators.
 */
public final class ValueCommand {
    /** The pack's value changes. */
    private final OverrideRepository overrides;

    /** Prices, and where values come from. */
    private final PriceListService prices;

    /** Lists a mod's values. */
    private final ReportValuesUseCase report;

    /** Reads {@code prices} and changes values in {@code overrides}. */
    public ValueCommand(
            OverrideRepository overrides, PriceListService prices, ReportValuesUseCase report) {
        this.overrides = overrides;
        this.prices = prices;
        this.report = report;
    }

    /** Adds the value subcommands. */
    public void register(
            CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(
                RootCommand.literal()
                        .then(
                                Commands.literal("value")
                                        .then(
                                                Commands.literal("get")
                                                        .executes(this::getHeld)
                                                        .then(
                                                                item(context)
                                                                        .executes(c ->
                                                                                get(
                                                                                        c
                                                                                                .getSource(),
                                                                                        id(
                                                                                                c,
                                                                                                "item"),
                                                                                        Optional
                                                                                                .empty()))))
                                        .then(
                                                Commands.literal("report")
                                                        .requires(RootCommand::isOperator)
                                                        .then(mod()))
                                        .then(
                                                Commands.literal("set")
                                                        .requires(RootCommand::isOperator)
                                                        .then(item(context).then(amount())))
                                        .then(
                                                Commands.literal("reset")
                                                        .requires(RootCommand::isOperator)
                                                        .then(
                                                                item(context)
                                                                        .executes(c ->
                                                                                run(
                                                                                        c,
                                                                                        Optional
                                                                                                .empty(),
                                                                                        "value_reset"))))
                                        .then(
                                                Commands.literal("learns")
                                                        .requires(RootCommand::isOperator)
                                                        .then(learns(context)))
                                        .then(
                                                Commands.literal("remove")
                                                        .requires(RootCommand::isOperator)
                                                        .then(
                                                                item(context)
                                                                        .executes(c ->
                                                                                run(
                                                                                        c,
                                                                                        Optional.of(
                                                                                                0L),
                                                                                        "value_removed"))))));
    }

    /** Answers for the item in the sender's hand; a console has none and is told so. */
    private int getHeld(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ItemStack stack = context.getSource().getPlayerOrException().getMainHandItem();
        if (stack.isEmpty()) {
            context.getSource().sendFailure(line("value_empty_hand"));
            return 0;
        }
        return get(
                context.getSource(),
                BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                Optional.of(stack));
    }

    /** Says what the item is worth, why, what selling it teaches and what its rules read. */
    private int get(CommandSourceStack source, String id, Optional<ItemStack> held) {
        say(source, Component.literal(id));
        Optional<ValueOriginEntity> origin = prices.origin(id);
        Optional<AmountEntity> value = prices.item(id).value();
        boolean ruled = !prices.keys(id).isEmpty();
        if (value.isEmpty() && !ruled) {
            say(source, line(origin.isPresent() ? "value_removed_by_pack" : "value_none"));
            return 0;
        }
        value.ifPresentOrElse(
                amount -> {
                    say(
                            source,
                            line(
                                    "value_get",
                                    AmountTextFormatter.plain(amount),
                                    CoinLabelsFormatter.readable(prices.buyPrice(id)),
                                    CoinLabelsFormatter.readable(prices.sellPrice(id, 0, 0))));
                    origin.ifPresent(found -> say(source, from(id, found)));
                },
                () -> say(source, line("value_only_by_rules")));
        say(
                source,
                prices.teaches(id)
                        .map(target -> line("value_teaches", target))
                        .orElseGet(() -> line("value_teaches_nothing")));
        if (!ruled) return 1;
        return held.map(stack -> variant(source, id, stack))
                .orElseGet(() -> {
                    prices.keys(id)
                            .forEach(key -> say(source, line("value_priced_by", key.label())));
                    return 1;
                });
    }

    /** Says what each rule reads on the held stack and what that makes it worth. */
    private int variant(CommandSourceStack source, String id, ItemStack stack) {
        List<DataKeyEntity> keys = prices.keys(id);
        Map<DataKeyEntity, DataReadEntity> data =
                StackDataMapper.of(stack, source.registryAccess(), keys);
        keys.forEach(key ->
                say(
                        source,
                        Optional.ofNullable(data.get(key))
                                .map(read -> line("value_reads", key.label(), read.describe()))
                                .orElseGet(() -> line("value_reads_nothing", key.label()))));
        Optional<AmountEntity> worth = prices.item(id).worth(id, data);
        say(
                source,
                worth.map(amount ->
                                line(
                                        "value_this_one",
                                        AmountTextFormatter.plain(amount),
                                        CoinLabelsFormatter.readable(
                                                prices.sellValue(id, data, 0, 0).roundedUp())))
                        .orElseGet(() -> line("value_this_one_unsellable")));
        return worth.isPresent() ? 1 : 0;
    }

    /** The line that names a value's source. */
    private Component from(String id, ValueOriginEntity origin) {
        return switch (origin.kind()) {
            case PACK_ITEM ->
                    overrides
                            .fileOf(id)
                            .map(file -> line("value_from_file", file))
                            .orElseGet(() -> line("value_from_datapack"));
            case PACK_TAG -> fromTag(origin.from().get(0));
            case COPIED -> line("value_from_item", origin.from().get(0));
            case BUILT_IN -> line("value_from_mod");
            case RECIPE ->
                    line("value_from_recipe", IngredientListFormatter.counted(origin.from()));
            case REMOVED -> line("value_removed_by_pack");
        };
    }

    /** The line for a value that a tag gives. */
    private Component fromTag(String tag) {
        return overrides
                .fileOf("#" + tag)
                .map(file -> line("value_from_file_tag", tag, file))
                .orElseGet(() -> line("value_from_datapack_tag", tag));
    }

    /** One translated line. */
    private static Component line(String key, Object... args) {
        return Component.translatable("message.equivalent_access." + key, args);
    }

    /** Answers the sender only. */
    private static void say(CommandSourceStack source, Component line) {
        source.sendSuccess(() -> line, false);
    }

    /** The mod argument of the report subcommand. */
    private RequiredArgumentBuilder<CommandSourceStack, String> mod() {
        return Commands.argument("mod", StringArgumentType.word())
                .suggests((c, b) ->
                        SharedSuggestionProvider.suggest(
                                BuiltInRegistries.ITEM.keySet().stream()
                                        .map(ResourceLocation::getNamespace)
                                        .distinct(),
                                b))
                .executes(c -> report(c.getSource(), StringArgumentType.getString(c, "mod")));
    }

    /** Writes the mod's list and says how much of it has a value. */
    private int report(CommandSourceStack source, String mod) {
        List<String> items =
                BuiltInRegistries.ITEM.keySet().stream()
                        .filter(key -> key.getNamespace().equals(mod))
                        // air is how the game says nothing, not an item to price
                        .filter(key -> !key.equals(BuiltInRegistries.ITEM.getDefaultKey()))
                        .map(ResourceLocation::toString)
                        .toList();
        if (items.isEmpty()) {
            source.sendFailure(line("value_report_no_items", mod));
            return 0;
        }
        ReportValuesResult result = report.execute(new ReportValuesParams(mod, items));
        say(
                source,
                line(
                        "value_report",
                        mod,
                        result.priced(),
                        result.variants(),
                        result.missing().size(),
                        result.removed()));
        result.missing().stream()
                .limit(Constants.Value.MOST_MISSING_SHOWN)
                .forEach(item -> say(source, Component.literal("  " + item)));
        int hidden = result.missing().size() - Constants.Value.MOST_MISSING_SHOWN;
        if (hidden > 0) say(source, line("value_report_more", hidden));
        result.file()
                .ifPresentOrElse(
                        file -> say(source, line("value_report_file", file)),
                        () -> source.sendFailure(line("value_report_failed")));
        // a script must not read a list that was not written as success
        return result.file().isPresent() ? result.priced() + result.variants() : 0;
    }

    /** {@code learns <item>}, then another item or {@code nothing}. */
    private RequiredArgumentBuilder<CommandSourceStack, Holder.Reference<Item>> learns(
            CommandBuildContext context) {
        return item(context)
                .then(Commands.literal("nothing").executes(c -> teach(c, Optional.empty())))
                .then(
                        Commands.argument(
                                        "target",
                                        ResourceArgument.resource(context, Registries.ITEM))
                                .executes(c -> teach(c, Optional.of(id(c, "target")))));
    }

    /** Writes what a sale of the item teaches and says so. */
    private int teach(CommandContext<CommandSourceStack> context, Optional<String> target)
            throws CommandSyntaxException {
        String id = id(context, "item");
        CommandSourceStack source = context.getSource();
        if (overrides.teach(id, target).isPresent()) {
            source.sendFailure(
                    Component.translatable("message.equivalent_access.value_file_broken"));
            return 0;
        }
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access."
                                        + (target.isPresent() ? "value_learns" : "value_no_learns"),
                                id,
                                target.orElse("")),
                true);
        return 1;
    }

    /** The id of an item argument. */
    private static String id(CommandContext<CommandSourceStack> context, String name)
            throws CommandSyntaxException {
        return ResourceArgument.getResource(context, name, Registries.ITEM)
                .key()
                .location()
                .toString();
    }

    /** The item argument of a subcommand. */
    private static RequiredArgumentBuilder<CommandSourceStack, Holder.Reference<Item>> item(
            CommandBuildContext context) {
        return Commands.argument("item", ResourceArgument.resource(context, Registries.ITEM));
    }

    /** The price argument of the set subcommand. */
    private RequiredArgumentBuilder<CommandSourceStack, Long> amount() {
        return Commands.argument("value", LongArgumentType.longArg(1))
                .executes(c ->
                        run(c, Optional.of(LongArgumentType.getLong(c, "value")), "value_set"));
    }

    /** Applies the change and says how it went. */
    private int run(CommandContext<CommandSourceStack> context, Optional<Long> value, String done)
            throws CommandSyntaxException {
        String id = id(context, "item");
        CommandSourceStack source = context.getSource();
        if (overrides.change(id, value).isPresent()) {
            source.sendFailure(
                    Component.translatable("message.equivalent_access.value_file_broken"));
            return 0;
        }
        source.sendSuccess(
                () ->
                        Component.translatable(
                                "message.equivalent_access." + done,
                                id,
                                CoinLabelsFormatter.readable(value.orElse(0L))),
                true);
        return 1;
    }
}
