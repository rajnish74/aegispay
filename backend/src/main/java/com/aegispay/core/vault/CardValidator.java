package com.aegispay.core.vault;

import java.time.YearMonth;

public final class CardValidator {

    private CardValidator() {}

    public static boolean isValidLuhn(String cardNumber) {
        if (cardNumber == null || !cardNumber.matches("^[0-9]{13,19}$")) {
            return false;
        }
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = cardNumber.charAt(i) - '0';
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    public static boolean isExpired(int expiryMonth, int expiryYear) {
        YearMonth expiry = YearMonth.of(expiryYear, expiryMonth);
        return expiry.isBefore(YearMonth.now());
    }

    public static CardNetwork detectNetwork(String cardNumber) {
        if (cardNumber.startsWith("4")) {
            return CardNetwork.VISA;
        }
        if (cardNumber.matches("^5[1-5].*") || cardNumber.matches("^2[2-7].*")) {
            return CardNetwork.MASTERCARD;
        }
        if (cardNumber.matches("^3[47].*")) {
            return CardNetwork.AMEX;
        }
        if (cardNumber.matches("^(60|65|81|82|508).*")) {
            return CardNetwork.RUPAY;
        }
        return CardNetwork.UNKNOWN;
    }
}