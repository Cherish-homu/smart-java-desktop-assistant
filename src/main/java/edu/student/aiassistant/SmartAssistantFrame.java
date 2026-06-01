package edu.student.aiassistant;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SmartAssistantFrame extends JFrame {
    private final AppConfig config = new AppConfig();
    private final ConversationManager conversationManager = new ConversationManager();
    private final AiChatService aiChatService = new AiChatService();
    private final ExecutorService workerPool = Executors.newSingleThreadExecutor();

    private final JTextArea chatArea = new JTextArea();
    private final JTextField inputField = new JTextField();
    private final JTextField baseUrlField = new JTextField(config.getBaseUrl());
    private final JTextField modelField = new JTextField(config.getModel());
    private final JTextField apiKeyField = new JTextField();
    private final JTextArea promptArea = new JTextArea(config.getSystemPrompt(), 4, 20);
    private final JLabel statusLabel = new JLabel("就绪");
    private final JLabel tokenLabel = new JLabel("本次 Token: 0 | 累计 Token: 0");

    private int totalTokens;
    private volatile boolean requesting;

    public SmartAssistantFrame() {
        initLookAndFeel();
        setTitle("智能 Java 桌面助手");
        setSize(1080, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUi();
    }

    private void initLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private void initUi() {
        setLayout(new BorderLayout(12, 12));

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildChatPanel(), buildSettingPanel());
        splitPane.setResizeWeight(0.72);
        splitPane.setDividerLocation(760);

        mainPanel.add(splitPane, BorderLayout.CENTER);
        mainPanel.add(buildFooterPanel(), BorderLayout.SOUTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel buildChatPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("聊天窗口"));

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("PingFang SC", Font.PLAIN, 16));

        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        panel.add(chatScrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(8, 8));
        inputField.setFont(new Font("PingFang SC", Font.PLAIN, 15));
        inputField.addActionListener(e -> sendMessage());

        JButton sendButton = new JButton("发送");
        sendButton.addActionListener(e -> sendMessage());

        JButton clearButton = new JButton("清空会话");
        clearButton.addActionListener(e -> clearConversation());

        JPanel buttonPanel = new JPanel(new BorderLayout(8, 8));
        buttonPanel.add(sendButton, BorderLayout.CENTER);
        buttonPanel.add(clearButton, BorderLayout.EAST);

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);
        panel.add(inputPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildSettingPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("配置面板"));

        panel.add(UiFactory.label("API 地址"));
        panel.add(baseUrlField);
        panel.add(UiFactory.gap());

        panel.add(UiFactory.label("模型名称"));
        panel.add(modelField);
        panel.add(UiFactory.gap());

        panel.add(UiFactory.label("API Key"));
        panel.add(apiKeyField);
        panel.add(UiFactory.gap());

        panel.add(UiFactory.label("系统 Prompt"));
        promptArea.setLineWrap(true);
        promptArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(promptArea));
        panel.add(UiFactory.gap());

        JButton applyButton = new JButton("保存配置");
        applyButton.addActionListener(e -> applyConfig());
        panel.add(applyButton);

        return panel;
    }

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout(12, 12));
        statusLabel.setHorizontalAlignment(SwingConstants.LEFT);
        tokenLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(tokenLabel, BorderLayout.EAST);
        return footer;
    }

    private void applyConfig() {
        config.setBaseUrl(baseUrlField.getText().trim());
        config.setModel(modelField.getText().trim());
        config.setApiKey(apiKeyField.getText().trim());
        config.setSystemPrompt(promptArea.getText().trim());
        appendSystemMessage("配置已更新。当前模型：" + config.getModel());
        updateStatus("配置已保存");
    }

    private void sendMessage() {
        if (requesting) {
            showWarning("当前还有请求正在执行，请稍候。");
            return;
        }

        applyConfig();
        String input = inputField.getText().trim();
        if (input.isEmpty()) {
            showWarning("输入内容不能为空。");
            return;
        }
        if (config.getApiKey().isBlank()) {
            showWarning("请先填写 API Key。");
            return;
        }

        String refinedInput = PromptStrategy.refineUserPrompt(input);
        List<ChatMessage> contextMessages = conversationManager.buildContextMessages(config, refinedInput);
        int contextTokens = TokenEstimator.estimateMessagesTokens(contextMessages);

        appendChat("我", input);
        appendAssistantPrefix();
        inputField.setText("");
        updateStatus("请求发送中，上下文 Token 约 " + contextTokens);
        requesting = true;

        workerPool.submit(() -> aiChatService.streamChat(config, contextMessages, new StreamingCallbacks() {
            private final StringBuilder answerBuilder = new StringBuilder();

            @Override
            public void onStart(TokenUsage usage) {
                SwingUtilities.invokeLater(() -> tokenLabel.setText(
                        "本次 Token: " + usage.getPromptTokens() + " | 累计 Token: " + totalTokens
                ));
            }

            @Override
            public void onDelta(String contentChunk) {
                answerBuilder.append(contentChunk);
                SwingUtilities.invokeLater(() -> chatArea.append(contentChunk));
            }

            @Override
            public void onComplete(TokenUsage usage) {
                conversationManager.addMessage("user", refinedInput);
                conversationManager.addMessage("assistant", answerBuilder.toString());
                totalTokens += usage.getTotalTokens();
                int currentHistoryTokens = conversationManager.estimateCurrentTokens(config);
                SwingUtilities.invokeLater(() -> {
                    chatArea.append("\n\n");
                    tokenLabel.setText("本次 Token: " + usage.getTotalTokens() + " | 累计 Token: " + totalTokens);
                    updateStatus("响应完成，当前会话 Token 约 " + currentHistoryTokens);
                });
                requesting = false;
            }

            @Override
            public void onError(String message, Exception exception) {
                SwingUtilities.invokeLater(() -> {
                    chatArea.append("\n[请求失败]\n\n");
                    showWarning(message == null ? "请求失败，请检查网络或接口配置。" : message);
                    updateStatus("请求失败");
                });
                requesting = false;
            }
        }));
    }

    private void clearConversation() {
        conversationManager.clear();
        chatArea.setText("");
        totalTokens = 0;
        tokenLabel.setText("本次 Token: 0 | 累计 Token: 0");
        updateStatus("会话已清空");
        appendSystemMessage("历史对话已清空。");
    }

    private void appendChat(String role, String content) {
        chatArea.append(role + "：\n" + content + "\n\n");
    }

    private void appendAssistantPrefix() {
        chatArea.append("AI：\n");
    }

    private void appendSystemMessage(String message) {
        chatArea.append("[系统] " + message + "\n\n");
    }

    private void updateStatus(String text) {
        statusLabel.setText(text);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "提示", JOptionPane.WARNING_MESSAGE);
    }
}
