package com.equivalentaccess.features.economy.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.formatters.AmountTextFormatter;
import com.equivalentaccess.features.economy.domain.repositories.ValueReportRepository;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Lists every item of a mod with its value and source, and keeps the list. */
public final class ReportValuesUseCase {
    /** What items are worth. */
    private final PriceListService prices;

    /** Where the list is kept. */
    private final ValueReportRepository reports;

    /** Reports the values of {@code prices} to {@code reports}. */
    public ReportValuesUseCase(PriceListService prices, ValueReportRepository reports) {
        this.prices = prices;
        this.reports = reports;
    }

    /** Builds the list, saves it and counts it. */
    public ReportValuesResult execute(ReportValuesParams params) {
        List<String> lines = new ArrayList<>(List.of("item\tvalue\tsource\tselling teaches"));
        List<String> missing = new ArrayList<>();
        int priced = 0;
        int removed = 0;
        int variants = 0;
        for (String item : params.items().stream().sorted().toList()) {
            ItemValueEntity known = prices.item(item);
            Optional<AmountEntity> value = known.value();
            Optional<ValueOriginEntity> origin = known.origin();
            boolean byVariant = value.isEmpty() && !known.rules().isEmpty();
            if (value.isPresent()) {
                priced++;
            } else if (byVariant) {
                variants++;
            } else if (origin.isPresent()) {
                removed++;
            } else {
                missing.add(item);
            }
            lines.add(
                    String.join(
                            "\t",
                            item,
                            value.map(AmountTextFormatter::plain).orElse(""),
                            byVariant
                                    ? "variants"
                                    : origin.map(o -> source(o.kind())).orElse("none"),
                            known.teaches().orElse("nothing")));
        }
        return new ReportValuesResult(
                priced, variants, removed, missing, reports.save(params.mod(), lines));
    }

    /** The source as the file names it. */
    private static String source(Enums.ValueOrigin kind) {
        return kind.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }
}
