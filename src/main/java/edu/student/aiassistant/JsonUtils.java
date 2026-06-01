package edu.student.aiassistant;

import java.util.ArrayList;
import java.util.List;

public final class JsonUtils {
    private JsonUtils() {
    }

    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (char ch : text.toCharArray()) {
            switch (ch) {
                case '\\' -> builder.append("\\\\");
                case '"' -> builder.append("\\\"");
                case '\n' -> builder.append("\\n");
                case '\r' -> builder.append("\\r");
                case '\t' -> builder.append("\\t");
                case '\b' -> builder.append("\\b");
                case '\f' -> builder.append("\\f");
                default -> {
                    if (ch < 32) {
                        builder.append(String.format("\\u%04x", (int) ch));
                    } else {
                        builder.append(ch);
                    }
                }
            }
        }
        return builder.toString();
    }

    public static String buildChatRequest(AppConfig config, List<ChatMessage> messages) {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        builder.append("\"model\":\"").append(escape(config.getModel())).append("\",");
        builder.append("\"stream\":true,");
        builder.append("\"temperature\":").append(config.getTemperature()).append(",");
        builder.append("\"messages\":[");
        for (int i = 0; i < messages.size(); i++) {
            ChatMessage message = messages.get(i);
            if (i > 0) {
                builder.append(",");
            }
            builder.append("{\"role\":\"")
                    .append(escape(message.role()))
                    .append("\",\"content\":\"")
                    .append(escape(message.content()))
                    .append("\"}");
        }
        builder.append("]}");
        return builder.toString();
    }

    public static List<String> extractContentsFromStreamJson(String jsonLine) {
        List<String> contents = new ArrayList<>();
        String target = "\"content\":\"";
        int index = 0;
        while (index >= 0 && index < jsonLine.length()) {
            index = jsonLine.indexOf(target, index);
            if (index < 0) {
                break;
            }
            int start = index + target.length();
            StringBuilder builder = new StringBuilder();
            boolean escaping = false;
            for (int i = start; i < jsonLine.length(); i++) {
                char ch = jsonLine.charAt(i);
                if (escaping) {
                    builder.append(unescapeChar(ch, jsonLine, i));
                    if (ch == 'u') {
                        i += 4;
                    }
                    escaping = false;
                    continue;
                }
                if (ch == '\\') {
                    escaping = true;
                    continue;
                }
                if (ch == '"') {
                    index = i + 1;
                    break;
                }
                builder.append(ch);
                index = i + 1;
            }
            contents.add(builder.toString());
        }
        return contents;
    }

    private static char unescapeChar(char escaped, String text, int index) {
        return switch (escaped) {
            case 'n' -> '\n';
            case 'r' -> '\r';
            case 't' -> '\t';
            case 'b' -> '\b';
            case 'f' -> '\f';
            case '"' -> '"';
            case '\\' -> '\\';
            case '/' -> '/';
            case 'u' -> {
                String hex = text.substring(index + 1, Math.min(index + 5, text.length()));
                yield (char) Integer.parseInt(hex, 16);
            }
            default -> escaped;
        };
    }
}
