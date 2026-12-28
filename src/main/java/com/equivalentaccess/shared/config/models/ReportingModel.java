package com.equivalentaccess.shared.config.models;

import java.util.List;

/** A config model that loads and can still say what it had to leave out. */
public interface ReportingModel {
    /** What was wrong in the file, one line each. */
    List<String> problems();
}
