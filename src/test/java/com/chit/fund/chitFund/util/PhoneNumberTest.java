package com.chit.fund.chitFund.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhoneNumberTest {

    @ParameterizedTest
    @CsvSource({
            "9876543210,        9876543210",
            "'98765 43210',     9876543210",
            "'+91 98765-43210', 9876543210",
            "+919876543210,     9876543210",
            "919876543210,      9876543210",
            "09876543210,       9876543210",
            "'(98765) 43210',   9876543210"
    })
    void normalizesValidFormats(String input, String expected) {
        assertThat(PhoneNumber.normalize(input)).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = { "987654321", "98765432100", "5876543210", "98765abcde", "+1 5551234567" })
    void rejectsInvalidNumbers(String input) {
        assertThatThrownBy(() -> PhoneNumber.normalize(input))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   " })
    void rejectsMissingNumbers(String input) {
        assertThatThrownBy(() -> PhoneNumber.normalize(input))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sameNumberInDifferentFormatsGivesOneResult() {
        assertThat(PhoneNumber.normalize("+91 98765 43210"))
                .isEqualTo(PhoneNumber.normalize("09876543210"));
    }
}
