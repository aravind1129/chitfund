package com.chit.fund.chitFund.util;

import java.util.regex.Pattern;

public final class PhoneNumber {

    private static final Pattern VALID_INDIAN_MOBILE = Pattern.compile("[6-9]\\d{9}");

    private PhoneNumber() {
    }

    /**
     * Returns the canonical 10-digit mobile number, or throws
     * IllegalArgumentException.
     */
    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        // remove spaces, dashes, brackets
        String digits = raw.replaceAll("[\\s\\-()]", "");

        if (digits.startsWith("+91")) {
            digits = digits.substring(3);
        } else if (digits.startsWith("91") && digits.length() == 12) {
            digits = digits.substring(2);
        } else if (digits.startsWith("0") && digits.length() == 11) {
            digits = digits.substring(1);
        }

        if (!VALID_INDIAN_MOBILE.matcher(digits).matches()) {
            throw new IllegalArgumentException("Invalid mobile number: " + raw);
        }
        return digits;
    }
}