package com.equivalentaccess.features.bestiary.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.data.OverrideModel;
import com.equivalentaccess.features.bestiary.domain.BestiaryRules;
import com.equivalentaccess.features.bestiary.domain.CreatureOverride;
import com.equivalentaccess.features.bestiary.domain.DropLine;
import com.equivalentaccess.features.bestiary.domain.Journal;
import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.features.bestiary.domain.KillBook;
import com.equivalentaccess.features.bestiary.domain.Progress;
import com.equivalentaccess.features.bestiary.domain.SigilOffer;
import com.equivalentaccess.features.bestiary.domain.Standing;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ReadJournalUseCase}. */
class ReadJournalUseCaseTest {
    /** A kill book with fixed counts. */
    private final KillBook kills =
            new KillBook() {
                /** One met creature, and one met but hidden. */
                @Override
                public Progress of(String entityId) {
                    return entityId.equals("m:new") ? new Progress(0, 0) : new Progress(2, 1);
                }

                /** Reading counts nothing. */
                @Override
                public void record(String entityId, boolean summoned) {
                    throw new AssertionError("reading must not count");
                }

                /** One drop seen. */
                @Override
                public List<String> drops(String entityId) {
                    return List.of("m:fur");
                }

                /** Reading remembers nothing. */
                @Override
                public void found(String entityId, List<String> itemIds) {
                    throw new AssertionError("reading must not remember");
                }

                /** The met creature is pinned. */
                @Override
                public boolean favourite(String entityId) {
                    return entityId.equals("m:met");
                }

                /** Reading pins nothing. */
                @Override
                public void toggleFavourite(String entityId) {
                    throw new AssertionError("reading must not pin");
                }
            };

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Nothing is told about the unmet, and the hidden do not count at all. */
        @Test
        void executeListsMetCreaturesAndOnlyCountsTheRest() {
            CreatureOverride hidden =
                    OverrideModel.fromJson(
                                    JsonParser.parseString("{\"shown\": false}").getAsJsonObject())
                            .override();

            Journal journal =
                    new ReadJournalUseCase()
                            .execute(
                                    new ReadJournalParams(
                                            List.of("m:met", "m:new", "m:hidden"),
                                            id ->
                                                    BestiaryRules.DEFAULT.resolve(
                                                            id,
                                                            false,
                                                            id.equals("m:hidden")
                                                                    ? hidden
                                                                    : CreatureOverride.NOTHING),
                                            kills,
                                            id ->
                                                    new SigilOffer(
                                                            36,
                                                            Map.of("m:fur", 1.0),
                                                            Map.of("m:fur", 2.0)),
                                            Enums.UnseenDrops.CHANCE,
                                            item -> Optional.empty()));

            assertEquals(
                    List.of(
                            new JournalRow(
                                    "m:met",
                                    new Progress(2, 1),
                                    10,
                                    true,
                                    36,
                                    List.of(
                                            new DropLine(
                                                    Optional.of("m:fur"),
                                                    Enums.DropRarity.COMMON,
                                                    true,
                                                    Optional.of(1.0),
                                                    Optional.of(2.0),
                                                    Optional.empty())),
                                    1,
                                    true,
                                    new Standing(0, "", 0, "Hunter", 50))),
                    journal.known());
            assertEquals(1, journal.unknown());
        }
    }
}
