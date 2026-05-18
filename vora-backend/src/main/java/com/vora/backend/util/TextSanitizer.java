package com.vora.backend.util;

import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;

public final class TextSanitizer {

    private TextSanitizer() {}

    public static String clean(String text) {
        if (text == null) {
            return "";
        }

        String cleaned = text.trim();
        if (looksLikeMojibake(cleaned)) {
            cleaned = bestRepair(cleaned);
        }

        return cleaned;
    }

    public static boolean isUsable(String text) {
        String cleaned = clean(text);
        return !cleaned.isBlank() && !isCorrupted(cleaned);
    }

    public static boolean isCorrupted(String text) {
        if (text == null || text.isBlank()) {
            return true;
        }

        long letters = text.codePoints().filter(Character::isLetter).count();
        long questionMarks = text.chars().filter(ch -> ch == '?').count();
        long replacementChars = text.chars().filter(ch -> ch == '\uFFFD').count();

        if (replacementChars > 0) {
            return true;
        }

        return questionMarks >= 4 && questionMarks >= letters;
    }

    private static boolean looksLikeMojibake(String text) {
        return text.contains("\u00D8") || text.contains("\u00D9") || text.contains("\u00C3") || text.contains("\u00C2");
    }

    private static String bestRepair(String text) {
        String isoRepair = repairWith(text, StandardCharsets.ISO_8859_1);
        String windowsRepair = repairWith(text, Charset.forName("windows-1252"));

        String best = text;
        if (arabicScore(isoRepair) > arabicScore(best) && !isCorrupted(isoRepair)) {
            best = isoRepair;
        }
        if (arabicScore(windowsRepair) > arabicScore(best) && !isCorrupted(windowsRepair)) {
            best = windowsRepair;
        }
        return best.trim();
    }

    private static String repairWith(String text, Charset sourceCharset) {
        return new String(text.getBytes(sourceCharset), StandardCharsets.UTF_8).trim();
    }

    private static long arabicScore(String text) {
        return text.codePoints()
            .filter(codePoint -> codePoint >= 0x0600 && codePoint <= 0x06FF)
            .count();
    }
}
