package edu.student.aiassistant;

import javax.swing.Box;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

public final class UiFactory {
    private UiFactory() {
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("PingFang SC", Font.BOLD, 14));
        return label;
    }

    public static Component gap() {
        return Box.createRigidArea(new Dimension(0, 8));
    }
}
