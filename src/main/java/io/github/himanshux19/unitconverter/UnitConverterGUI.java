package io.github.himanshux19.unitconverter;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class UnitConverterGUI {

    public UnitConverterGUI() {
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Comprehensive Unit Converter");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JLabel valueLabel = new JLabel("Enter Value:");
        JLabel fromUnitLabel = new JLabel("From Unit:");
        JLabel toUnitLabel = new JLabel("To Unit:");
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(0, 2, 5, 5));
        inputPanel.add(valueLabel);
        inputPanel.add(new JLabel("<Value Input Field Placeholder>"));
        inputPanel.add(fromUnitLabel);
        inputPanel.add(new JLabel("<From Unit Dropdown Placeholder>"));
        inputPanel.add(toUnitLabel);
        inputPanel.add(new JLabel("<To Unit Dropdown Placeholder>"));
        frame.getContentPane().add(inputPanel, BorderLayout.NORTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                UnitConverterGUI gui = new UnitConverterGUI();
                gui.createAndShowGUI();
            }
        });
    }
}