package com.equivalentaccess.features.economy.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValuesFileModel}. */
class ValuesFileModelTest {
    /** A file with these entries, written with single quotes. */
    private static ValuesFileModel file(String entries) {
        return new ValuesFileModel(
                JsonParser.parseString("{'values':" + entries + "}").getAsJsonObject());
    }

    /** Cases for {@code setValue()}. */
    @Nested
    @DisplayName("Method setValue() behaves correctly")
    class SetValue {
        /** A plain entry stays a number, unless other files say more of it. */
        @Test
        void setValueWritesANumberOrAnObject() {
            ValuesFileModel file = file("{'a:b':1}");

            file.setValue("a:b", 2, false);
            file.setValue("a:c", 3, true);

            assertEquals(file("{'a:b':2,'a:c':{'value':3}}"), file);
        }
    }
}
