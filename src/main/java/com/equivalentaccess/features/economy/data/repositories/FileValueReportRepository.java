package com.equivalentaccess.features.economy.data.repositories;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.data.datasources.ReportFileDataSource;
import com.equivalentaccess.features.economy.domain.repositories.ValueReportRepository;
import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.util.List;
import java.util.Optional;

/** Value reports as files. */
public final class FileValueReportRepository implements ValueReportRepository {
    /** The report files. */
    private final ReportFileDataSource files;

    /** Keeps reports in {@code files}. */
    public FileValueReportRepository(ReportFileDataSource files) {
        this.files = files;
    }

    /** Writes the file; a failure is logged. */
    @Override
    public Optional<String> save(String name, List<String> lines) {
        try {
            return Optional.of(files.write(name, lines).toString());
        } catch (ConfigException ex) {
            Constants.Mod.LOG.error("Could not write the value report of {}", name, ex);
            return Optional.empty();
        }
    }
}
