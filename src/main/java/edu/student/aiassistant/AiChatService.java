package edu.student.aiassistant;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class AiChatService {
    public void streamChat(AppConfig config, List<ChatMessage> messages, StreamingCallbacks callbacks) {
        TokenUsage usage = new TokenUsage();
        usage.setPromptTokens(TokenEstimator.estimateMessagesTokens(messages));
        callbacks.onStart(usage);

        HttpURLConnection connection = null;
        StringBuilder responseBuilder = new StringBuilder();
        try {
            URL url = new URL(config.getBaseUrl());
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(config.getConnectTimeoutMillis());
            connection.setReadTimeout(config.getReadTimeoutMillis());
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Authorization", "Bearer " + config.getApiKey());
            connection.setRequestProperty("Accept", "text/event-stream");

            String requestBody = JsonUtils.buildChatRequest(config, messages);
            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(requestBody.getBytes(StandardCharsets.UTF_8));
            }

            int statusCode = connection.getResponseCode();
            InputStream stream = statusCode >= 200 && statusCode < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();
            if (statusCode < 200 || statusCode >= 300) {
                String error = readWholeStream(stream);
                throw new IOException("接口调用失败，HTTP " + statusCode + "，响应：" + error);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank() || !line.startsWith("data:")) {
                        continue;
                    }
                    String payload = line.substring(5).trim();
                    if ("[DONE]".equals(payload)) {
                        break;
                    }
                    for (String chunk : JsonUtils.extractContentsFromStreamJson(payload)) {
                        if (!chunk.isEmpty()) {
                            responseBuilder.append(chunk);
                            callbacks.onDelta(chunk);
                        }
                    }
                }
            }

            usage.setCompletionTokens(TokenEstimator.estimateTextTokens(responseBuilder.toString()));
            callbacks.onComplete(usage);
        } catch (Exception exception) {
            callbacks.onError(exception.getMessage(), exception);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String readWholeStream(InputStream stream) throws IOException {
        if (stream == null) {
            return "空响应";
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
            return builder.toString().trim();
        }
    }
}
