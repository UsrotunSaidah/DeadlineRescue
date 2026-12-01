package com.deadlinerescue.view;

import com.deadlinerescue.controller.AppController;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Compact dashboard page shown beside Focus Mode in the card layout. */
public class DashboardPanel extends JPanel {
    public DashboardPanel(AppController appController) {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_APP);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER_BAR);
        header.setBorder(new EmptyBorder(17, 24, 17, 24));
        JLabel title = new JLabel("DASHBOARD");
        title.setFont(Theme.font(20, Font.BOLD));
        title.setForeground(Theme.TEXT);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.CARD);
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(24, 24, 24, 24),
                new EmptyBorder(22, 20, 22, 20)));
        JLabel summary = new JLabel("<html><div style='text-align:center;'>"
                + "<b>Selamat datang kembali!</b><br><br>"
                + appController.getDashboardController().getPendingTaskCount()
                + " tugas menunggu untuk diselesaikan.</div></html>", SwingConstants.CENTER);
        summary.setFont(Theme.font(17, Font.PLAIN));
        summary.setForeground(Theme.TEXT);
        content.add(summary, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }
}
