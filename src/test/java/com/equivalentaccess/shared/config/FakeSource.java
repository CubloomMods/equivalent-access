package com.equivalentaccess.shared.config;

import java.util.OptionalLong;

/** A config source a test changes by hand. */
final class FakeSource implements ConfigSource<String> {
    /** The modification stamp reported. */
    long stamp = 1;

    /** What a read returns. */
    String content = "first";

    /** Whether reading fails. */
    boolean broken;

    /** How often the stamp was asked for. */
    int looks;

    /** Test double name. */
    @Override
    public String name() {
        return "fake";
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
