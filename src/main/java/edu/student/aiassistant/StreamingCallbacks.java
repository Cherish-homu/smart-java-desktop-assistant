package edu.student.aiassistant;

public interface StreamingCallbacks {
    void onStart(TokenUsage usage);

    void onDelta(String contentChunk);

    void onComplete(TokenUsage usage);

    void onError(String message, Exception exception);
}
