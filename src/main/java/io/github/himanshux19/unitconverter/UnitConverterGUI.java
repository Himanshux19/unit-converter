package io.github.himanshux19.unitconverter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;

import io.github.himanshux19.unitconverter.model.*;
import io.github.himanshux19.unitconverter.service.ConverterService;
import io.github.himanshux19.unitconverter.exception.ConversionException;

public class UnitConverterGUI {

    private JTextField valueField;
    private JComboBox<UnitType> categoryCombo;
    private JComboBox<Unit> fromUnitCombo;
    private JComboBox<Unit> toUnitCombo;
    private JButton convertButton;
    private JLabel resultLabel;
    private final ConverterService converterService;

    public UnitConverterGUI() {
        this.converterService = new ConverterService();
        SwingUtilities.invokeLater(this::createAndShowGUI);
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Comprehensive Unit Converter");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JLabel categoryLabel = new JLabel("Category:");
        JLabel valueLabel = new JLabel("Enter Value:");
        JLabel fromUnitLabel = new JLabel("From Unit:");
        JLabel toUnitLabel = new JLabel("To Unit:");
        valueField = new JTextField(15);
        resultLabel = new JLabel(" ");
        resultLabel.setHorizontalAlignment(JLabel.CENTER);
        resultLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
        categoryCombo = new JComboBox<>(UnitType.values());
        fromUnitCombo = new JComboBox<>();
        toUnitCombo = new JComboBox<>();
        convertButton = new JButton("Convert");
        ActionListener categoryListener = e -> updateUnitComboBoxesBasedOnCategory();
        categoryCombo.addActionListener(categoryListener);
        convertButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String valueText = valueField.getText().trim();
                Unit selectedSourceUnit = (Unit) fromUnitCombo.getSelectedItem();
                Unit selectedTargetUnit = (Unit) toUnitCombo.getSelectedItem();
                if (selectedSourceUnit == null || selectedTargetUnit == null) {
                    resultLabel.setText("Error: Please select both source and target units.");
                    return;
                }
                if (valueText.isEmpty()) {
                    resultLabel.setText("Error: Please enter a value to convert.");
                    return;
                }
                System.out.println("Inputs Retrieved:");
                System.out.println("  Value Text: " + valueText);
                System.out.println("  Source Unit: " + selectedSourceUnit);
                System.out.println("  Target Unit: " + selectedTargetUnit);
                resultLabel.setText("Processing... (Implementation pending)");
            }
        });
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
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(convertButton);
        frame.getContentPane().add(inputPanel, BorderLayout.NORTH);
        frame.getContentPane().add(buttonPanel, BorderLayout.CENTER);
        frame.getContentPane().add(resultLabel, BorderLayout.SOUTH);
        updateUnitComboBoxesBasedOnCategory();
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void updateUnitComboBoxesBasedOnCategory() {
        UnitType selectedType = (UnitType) categoryCombo.getSelectedItem();
        Unit[] unitsToShow = null;
        if (selectedType != null) {
            switch (selectedType) {
                case LENGTH:
                    unitsToShow = LengthUnit.values();
                    break;
                case WEIGHT:
                    unitsToShow = WeightUnit.values();
                    break;
                case TEMPERATURE:
                    unitsToShow = TemperatureUnit.values();
                    break;
                case CURRENCY:
                    unitsToShow = new Unit[] {};
                    break;
            }
        }
        updateUnitComboBoxes(unitsToShow);
    }

    private void updateUnitComboBoxes(Unit[] units) {
        Unit oldFrom = (Unit) fromUnitCombo.getSelectedItem();
        Unit oldTo = (Unit) toUnitCombo.getSelectedItem();
        fromUnitCombo.removeAllItems();
        toUnitCombo.removeAllItems();
        if (units != null && units.length > 0) {
            for (Unit unit : units) {
                fromUnitCombo.addItem(unit);
                toUnitCombo.addItem(unit);
            }
            fromUnitCombo.setSelectedItem(oldFrom);
            toUnitCombo.setSelectedItem(oldTo);
            if (fromUnitCombo.getSelectedIndex() == -1)
                fromUnitCombo.setSelectedIndex(0);
            if (toUnitCombo.getSelectedIndex() == -1)
                toUnitCombo.setSelectedIndex(0);
        } else {
        }
    }

    // --- main method (same as before) ---
    public static void main(String[] args) {
        new UnitConverterGUI();
    }
}