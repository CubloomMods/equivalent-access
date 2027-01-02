package com.equivalentaccess.features.chronicle.data.repositories;

import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.shared.settings.calculators.PercentCalculator;
import java.util.List;
import java.util.function.IntSupplier;

/** The pack's stories, earning the world's generator income. */
public final class ScaledStoryRepository implements StoryRepository {
    /** The stories the pack defines. */
    private final StoryRepository pack;

    /** The world's generator income, in percent. */
    private final IntSupplier generatorIncome;

    /** The pack's stories the last answer was made from. */
    private List<StoryEntity> from = List.of();

    /** The percentage the last answer was made with. */
    private int with = 100;

    /** The last answer, kept because stories are asked for every tick. */
    private List<StoryEntity> scaled = List.of();

    /** Scales what {@code pack} holds by {@code generatorIncome} percent. */
    public ScaledStoryRepository(StoryRepository pack, IntSupplier generatorIncome) {
        this.pack = pack;
        this.generatorIncome = generatorIncome;
    }

    /** Every story with its income scaled. */
    @Override
    public List<StoryEntity> all() {
        List<StoryEntity> set = pack.all();
        int percent = generatorIncome.getAsInt();
        if (percent == 100) return set;
        if (set != from || percent != with) {
            scaled = set.stream().map(story -> scale(story, percent)).toList();
            from = set;
            with = percent;
        }
        return scaled;
    }

    /** The story earning the percentage, at least 1 while it earns anything at all. */
    private static StoryEntity scale(StoryEntity story, int percent) {
        long income = PercentCalculator.of(story.incomePerMinute(), percent);
        if (percent > 0 && story.incomePerMinute() > 0) income = Math.max(1, income);
        return new StoryEntity(
                story.id(),
                story.name(),
                story.icon(),
                story.baseCost(),
                income,
                story.costGrowth(),
                story.tiers(),
                story.capMinutes(),
                story.scene(),
                story.maxOwned());
    }
}
