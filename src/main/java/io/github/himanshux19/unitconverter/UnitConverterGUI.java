package io.github.himanshux19.unitconverter;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;

public class UnitConverterGUI {

    private JTextField valueField;
    private JComboBox<UnitType> categoryCombo;
    private JComboBox<Unit> fromUnitCombo;
    private JComboBox<Unit> toUnitCombo;
    private JButton convertButton;
    private JLabel resultLabel;

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Comprehensive Unit Converter");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JLabel categoryLabel = new JLabel("Category:");
        JLabel valueLabel = new JLabel("Enter Value:");
        JLabel fromUnitLabel = new JLabel("From Unit:");
        JLabel toUnitLabel = new JLabel("To Unit:");
        valueField = new JTextField(15);
        categoryCombo = new JComboBox<>(UnitType.values());
        fromUnitCombo = new JComboBox<>();
        toUnitCombo = new JComboBox<>();
        convertButton = new JButton("Convert");
        resultLabel = new JLabel(" ");
        resultLabel.setHorizontalAlignment(JLabel.CENTER);
        resultLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel inputPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        inputPanel.add(categoryLabel);
        inputPanel.add(categoryCombo);
        inputPanel.add(valueLabel);
        inputPanel.add(valueField);
        inputPanel.add(fromUnitLabel);
        inputPanel.add(fromUnitCombo);
        inputPanel.add(toUnitLabel);
        inputPanel.add(toUnitCombo);
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(convertButton);
        frame.getContentPane().add(inputPanel, BorderLayout.NORTH);
        frame.getContentPane().add(buttonPanel, BorderLayout.CENTER);
        frame.getContentPane().add(resultLabel, BorderLayout.SOUTH);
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