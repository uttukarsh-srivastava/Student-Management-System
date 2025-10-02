package com.java.collections;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppGUI window = new AppGUI();
            window.setVisible(true);
        });
    }
}
