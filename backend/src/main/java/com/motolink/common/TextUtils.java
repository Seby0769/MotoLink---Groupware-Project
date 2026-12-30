package com.motolink.common;

// Curatarea textelor primite de la frontend
public final class TextUtils {

    private TextUtils() {
    }

    // Fara spatii la capete; text gol -> null (valoare stearsa)
    public static String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
