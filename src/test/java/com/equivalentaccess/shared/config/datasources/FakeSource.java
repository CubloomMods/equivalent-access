package com.equivalentaccess.shared.config.datasources;

import com.equivalentaccess.shared.config.exceptions.ConfigException;
import java.util.OptionalLong;

/** A config source a test changes by hand. */
public final class FakeSource implements ConfigDataSource<String> {
    /** The modification stamp reported. */
    public long stamp = 1;

    /** What a read returns. */
    public String content = "first";

    /** Whether reading fails. */
    public boolean broken;

    /** How often the stamp was asked for. */
    public int looks;

    /** The load number reported. */
    public long generation;

    /** Test double name. */
    @Override
    public String name() {
        return "fake";
    }

    /** Test double: the load number. */
    @Override
    public long generation() {
        return generation;
    }

    /** Test double: counts each look. */
    @Override
    public OptionalLong stamp() {
        looks++;
        return stamp < 0 ? OptionalLong.empty() : OptionalLong.of(stamp);
    }

    /** Test double: the content, or a failure when broken. */
    @Override
    public String read() throws ConfigException {
        if (broken) throw new ConfigException("broken", new IllegalStateException());
        return content;
    }
}
