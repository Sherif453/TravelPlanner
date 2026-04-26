package com.example.travelplanner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.travelplanner.utils.Validation;

import org.junit.Test;

public class ValidationTest {

    @Test
    public void passwordRequiresLetterNumberAndMinimumLength() {
        assertTrue(Validation.isValidPassword("abc12345"));
        assertFalse(Validation.isValidPassword("abcdefghi"));
        assertFalse(Validation.isValidPassword("12345678"));
        assertFalse(Validation.isValidPassword("abc123"));
    }

    @Test
    public void tripDateValidationAcceptsIsoDatesOnly() {
        assertTrue(Validation.isValidTripDate("2026-04-26"));
        assertFalse(Validation.isValidTripDate("26-04-2026"));
        assertFalse(Validation.isValidTripDate("2026/04/26"));
    }

    @Test
    public void tripEndDateCannotBeBeforeStartDate() {
        assertTrue(Validation.isEndDateOnOrAfterStartDate("2026-04-26", "2026-04-27"));
        assertTrue(Validation.isEndDateOnOrAfterStartDate("2026-04-26", "2026-04-26"));
        assertFalse(Validation.isEndDateOnOrAfterStartDate("2026-04-27", "2026-04-26"));
    }
}
