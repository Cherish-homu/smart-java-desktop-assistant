package edu.student.aiassistant;

import javax.swing.SwingUtilities;

public final class SmartAssistantApplication {
    private SmartAssistantApplication() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartAssistantFrame frame = new SmartAssistantFrame();
            frame.setVisible(true);
        });
    }
}
