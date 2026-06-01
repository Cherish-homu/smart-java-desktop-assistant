package edu.student.aiassistant;

public final class PromptStrategy {
    private PromptStrategy() {
    }

    public static String refineUserPrompt(String input) {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        return "请用中文回答，并保持内容准确、简洁、结构清晰。若适合，请优先使用分点说明。\n用户问题：" + trimmed;
    }
}
