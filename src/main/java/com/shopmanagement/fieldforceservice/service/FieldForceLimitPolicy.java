package com.shopmanagement.fieldforceservice.service;

import com.shopmanagement.fieldforceservice.exception.ConflictException;

/** Plan caps. {@code null} or negative means unlimited. Existing rows are never deleted. */
public final class FieldForceLimitPolicy {

    private FieldForceLimitPolicy() {
    }

    public static void assertRoom(String label, long currentCount, Long maxAllowed, String planName) {
        if (maxAllowed == null || maxAllowed < 0) {
            return;
        }
        if (currentCount >= maxAllowed) {
            String plan = planName == null || planName.isBlank() ? "your current plan" : planName;
            throw new ConflictException(
                    label + " limit reached. " + plan + " allows " + maxAllowed + " " + label.toLowerCase()
                            + ". Upgrade the plan or contact your administrator.");
        }
    }
}
