package com.deadlinerescue;

import com.deadlinerescue.controller.AppController;
import com.deadlinerescue.view.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppController appController = new AppController();
            MainFrame mainFrame = new MainFrame(appController);
            mainFrame.setVisible(true);
        });
    }
}
