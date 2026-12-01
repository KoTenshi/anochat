package com.example.anochat.Generation;

import java.security.SecureRandom;

public class StringGeneration {

    private static final String UPPERCASE_LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String uppercaseLetterString(int length) {
        StringBuilder code = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(UPPERCASE_LETTERS.length());
            code.append(UPPERCASE_LETTERS.charAt(index));
        }

        return code.toString();
    }
}
