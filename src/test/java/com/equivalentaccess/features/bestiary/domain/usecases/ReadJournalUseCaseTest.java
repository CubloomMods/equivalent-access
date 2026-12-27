package com.equivalentaccess.features.bestiary.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.bestiary.data.models.OverrideModel;
import com.equivalentaccess.features.bestiary.domain.entities.BestiaryRulesEntity;
import com.equivalentaccess.features.bestiary.domain.entities.CreatureOverrideEntity;
import com.equivalentaccess.features.bestiary.domain.entities.DropLineEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalEntity;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.ProgressEntity;
import com.equivalentaccess.features.bestiary.domain.entities.SigilOfferEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;
import com.equivalentaccess.features.bestiary.domain.repositories.KillBookRepository;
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
    private final KillBookRepository kills =
            new KillBookRepository() {
                /** One met creature, and one met but hidden. */
                @Override
                public ProgressEntity of(String entityId) {
                    return entityId.equals("m:new")
                            ? new ProgressEntity(0, 0)
                            : new ProgressEntity(2, 1);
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
            CreatureOverrideEntity hidden =
                    OverrideModel.fromJson(
                                    JsonParser.parseString("{\"shown\": false}").getAsJsonObject())
                            .override();

            JournalEntity journal =
                    new ReadJournalUseCase()
                            .execute(
                                    new ReadJournalParams(
                                            List.of("m:met", "m:new", "m:hidden"),
                                            id ->
                                                    BestiaryRulesEntity.DEFAULT.resolve(
                                                            id,
                                                            false,
                                                            id.equals("m:hidden")
                                                                    ? hidden
                                                                    : CreatureOverrideEntity
                                                                            .NOTHING),
                                            kills,
                                            id ->
                                                    new SigilOfferEntity(
                                                            36,
                                                            Map.of("m:fur", 1.0),
                                                            Map.of("m:fur", 2.0)),
                                            Enums.UnseenDrops.CHANCE,
                                            item -> Optional.empty()));

            assertEquals(
                    List.of(
                            new JournalRowEntity(
                                    "m:met",
                                    new ProgressEntity(2, 1),
                                    10,
                                    true,
                                    36,
                                    List.of(
                                            new DropLineEntity(
                                                    Optional.of("m:fur"),
                                                    Enums.DropRarity.COMMON,
                                                    true,
                                                    Optional.of(1.0),
                                                    Optional.of(2.0),
                                                    Optional.empty())),
                                    1,
                                    true,
                                    new StandingEntity(0, "", 0, "Hunter", 50))),
                    journal.known());
            assertEquals(1, journal.unknown());
        }
    }
}
