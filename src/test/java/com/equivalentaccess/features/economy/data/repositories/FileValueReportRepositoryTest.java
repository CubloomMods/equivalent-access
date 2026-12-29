package com.equivalentaccess.features.economy.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.data.datasources.ReportFileDataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests of {@link FileValueReportRepository}. */
class FileValueReportRepositoryTest {
    /** Cases for {@code save()}. */
    @Nested
    @DisplayName("Method save() behaves correctly")
    class Save {
        /** A folder for the files written. */
        @TempDir Path folder;

        /** The lines are written under the name, replacing what was there. */
        @Test
        void saveWritesTheLinesAndSaysWhere() throws IOException {
            FileValueReportRepository reports =
                    new FileValueReportRepository(
                            new ReportFileDataSource(folder.resolve("reports")));
            reports.save("a", List.of("old"));

            Optional<String> file = reports.save("a", List.of("one", "two"));

            Path written = folder.resolve("reports/a.tsv");
            assertEquals(Optional.of(written.toString()), file);
            assertEquals(List.of("one", "two"), Files.readAllLines(written));
        }

        /** A folder that cannot be made gives no file. */
        @Test
        void saveThatCannotBeWrittenSaysNothing() throws IOException {
            Path blocker = Files.writeString(folder.resolve("blocker"), "a file");

            assertEquals(
                    Optional.empty(),
                    new FileValueReportRepository(
                                    new ReportFileDataSource(blocker.resolve("reports")))
                            .save("a", List.of("x")));
        }
    }
}
