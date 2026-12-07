package com.library;

import com.library.controller.support.InputValidation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class InputValidationTest {
    @Test
    void trimsTextAndAcceptsValidPublicationYearBoundaries() {
        assertEquals("b1", InputValidation.requiredText(" b1 ", "도서 ID"));
        assertEquals(2026, InputValidation.publicationYear(" 2026 "));
        assertEquals(1, InputValidation.publicationYear("1"));
        assertEquals(9999, InputValidation.publicationYear("9999"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void requiredTextProvidesInputErrors(String value) {
        assertThrows(IllegalArgumentException.class, () -> InputValidation.requiredText(value, "도서 ID"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "연도", "2026.5", "0", "-1", "10000", "99999999999999"})
    void invalidYearIsReportedAsAnInputError(String value) {
        assertThrows(IllegalArgumentException.class, () -> InputValidation.publicationYear(value));
    }
}
