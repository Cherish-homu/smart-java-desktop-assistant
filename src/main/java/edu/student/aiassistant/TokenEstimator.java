package edu.student.aiassistant;

import java.util.List;

public final class TokenEstimator {
    private TokenEstimator() {
    }

    public static int estimateTextTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }

        int cjkCount = 0;
        int asciiLetters = 0;
        int digits = 0;
        int spaces = 0;
        int symbols = 0;

        for (char ch : text.toCharArray()) {
            if (Character.UnicodeScript.of(ch) == Character.UnicodeScript.HAN) {
                cjkCount++;
            } else if (ch <= 127 && Character.isLetter(ch)) {
                asciiLetters++;
            } else if (Character.isDigit(ch)) {
                digits++;
            } else if (Character.isWhitespace(ch)) {
                spaces++;
            } else {
                symbols++;
            }
        }

        int englishTokens = (int) Math.ceil(asciiLetters / 4.0);
        int digitTokens = (int) Math.ceil(digits / 2.0);
        int symbolTokens = (int) Math.ceil(symbols / 2.0);
        int whitespacePenalty = Math.max(1, spaces / 8);
        return cjkCount + englishTokens + digitTokens + symbolTokens + whitespacePenalty;
    }

    public static int estimateMessagesTokens(List<ChatMessage> messages) {
        int total = 0;
        for (ChatMessage message : messages) {
            total += 4;
            total += estimateTextTokens(message.role());
            total += estimateTextTokens(message.content());
        }
        return total + 2;
    }
}
