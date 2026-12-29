package com.imranbasha.shortlink.util;

/**
 * Converts a numeric database id into a short, URL-safe code.
 * Alphabet order is fixed so the same id always produces the same code.
 */
public final class Base62Codec {

    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final long OFFSET = 100_000L; // keeps early codes at least 3 characters

    private Base62Codec() {
    }

    public static String encode(long id) {
        long value = id + OFFSET;
        StringBuilder code = new StringBuilder();
        do {
            code.append(ALPHABET.charAt((int) (value % 62)));
            value /= 62;
        } while (value > 0);
        return code.reverse().toString();
    }
}
