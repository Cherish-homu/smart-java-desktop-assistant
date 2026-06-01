package edu.student.aiassistant;

public final class AppConfig {
    private String baseUrl;
    private String apiKey;
    private String model;
    private String systemPrompt;
    private int connectTimeoutMillis;
    private int readTimeoutMillis;
    private int maxContextTokens;
    private double temperature;

    public AppConfig() {
        this.baseUrl = "https://api.openai.com/v1/chat/completions";
        this.apiKey = "";
        this.model = "gpt-4o-mini";
        this.systemPrompt = "你是一名简洁、准确、友好的中文学习助手。回答优先清晰、分点、可执行。";
        this.connectTimeoutMillis = 10000;
        this.readTimeoutMillis = 60000;
        this.maxContextTokens = 2800;
        this.temperature = 0.7;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    public int getConnectTimeoutMillis() {
        return connectTimeoutMillis;
    }

    public void setConnectTimeoutMillis(int connectTimeoutMillis) {
        this.connectTimeoutMillis = connectTimeoutMillis;
    }

    public int getReadTimeoutMillis() {
        return readTimeoutMillis;
    }

    public void setReadTimeoutMillis(int readTimeoutMillis) {
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public int getMaxContextTokens() {
        return maxContextTokens;
    }

    public void setMaxContextTokens(int maxContextTokens) {
        this.maxContextTokens = maxContextTokens;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
}
