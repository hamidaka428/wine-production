package bg.tuvarna.wine.ui.controller;

import bg.tuvarna.wine.service.ValidationException;

import java.math.BigDecimal;

final class NumberInput {

    private NumberInput() {
    }

    static BigDecimal parse(String text, String what) {
        String value = text == null ? "" : text.trim().replace(',', '.');
        if (value.isEmpty()) {
            throw new ValidationException("Въведете " + what);
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new ValidationException("Невалидно число за " + what + ": " + text);
        }
    }

    static String format(BigDecimal number) {
        return number.stripTrailingZeros().toPlainString();
    }
}