package motocare.util;

import java.math.BigDecimal;

public final class ValidationUtil {
    private ValidationUtil() {}

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static BigDecimal parseNonNegativeDecimal(String raw, String fieldName) {
        if (isBlank(raw)) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
        try {
            BigDecimal val = new BigDecimal(raw.trim().replace(",", "."));
            if (val.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(fieldName + " tidak boleh negatif.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka yang valid.");
        }
    }

    public static int parsePositiveInt(String raw, String fieldName) {
        if (isBlank(raw)) {
            throw new IllegalArgumentException(fieldName + " wajib diisi.");
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val <= 0) {
                throw new IllegalArgumentException(fieldName + " harus lebih dari 0.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " harus berupa bilangan bulat.");
        }
    }
}