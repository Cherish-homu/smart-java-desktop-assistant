package edu.student.aiassistant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ConversationManager {
    private final List<ChatMessage> history = new ArrayList<>();

    public synchronized void clear() {
        history.clear();
    }

    public synchronized void addMessage(String role, String content) {
        history.add(new ChatMessage(role, content));
    }

    public synchronized List<ChatMessage> getHistorySnapshot() {
        return new ArrayList<>(history);
    }

    public synchronized List<ChatMessage> buildContextMessages(AppConfig config, String userInput) {
        List<ChatMessage> full = new ArrayList<>();
        full.add(new ChatMessage("system", config.getSystemPrompt()));
        full.addAll(history);
        full.add(new ChatMessage("user", userInput));

        int maxTokens = config.getMaxContextTokens();
        if (TokenEstimator.estimateMessagesTokens(full) <= maxTokens) {
            return full;
        }

        List<ChatMessage> trimmed = new ArrayList<>();
        trimmed.add(full.get(0));
        trimmed.add(full.get(full.size() - 1));

        for (int i = full.size() - 2; i >= 1; i--) {
            ChatMessage candidate = full.get(i);
            trimmed.add(1, candidate);
            if (TokenEstimator.estimateMessagesTokens(trimmed) > maxTokens) {
                trimmed.remove(1);
                break;
            }
        }
        return trimmed;
    }

    public synchronized int estimateCurrentTokens(AppConfig config) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", config.getSystemPrompt()));
        messages.addAll(history);
        return TokenEstimator.estimateMessagesTokens(messages);
    }

    public synchronized List<ChatMessage> unmodifiableHistory() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }
}
