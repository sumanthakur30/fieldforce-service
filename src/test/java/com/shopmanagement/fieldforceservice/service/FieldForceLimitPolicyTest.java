package com.shopmanagement.fieldforceservice.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.shopmanagement.fieldforceservice.exception.ConflictException;

class FieldForceLimitPolicyTest {

    @Test
    void unlimitedWhenCapMissingOrNegative() {
        assertDoesNotThrow(() -> FieldForceLimitPolicy.assertRoom("Promoter", 100, null, "PROFESSIONAL"));
        assertDoesNotThrow(() -> FieldForceLimitPolicy.assertRoom("Promoter", 100, -1L, "PROFESSIONAL"));
    }

    @Test
    void rejectsWhenCountReachesCap() {
        assertThrows(ConflictException.class, () -> FieldForceLimitPolicy.assertRoom("Salesman", 10, 10L, "PROFESSIONAL"));
    }

    @Test
    void allowsBelowCap() {
        assertDoesNotThrow(() -> FieldForceLimitPolicy.assertRoom("Salesman", 9, 10L, "PROFESSIONAL"));
    }
}
