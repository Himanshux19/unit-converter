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
        convertButton = new JButton("Convert");
        resultLabel = new JLabel(" ");
        resultLabel.setHorizontalAlignment(JLabel.CENTER);
        resultLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
        categoryCombo = new JComboBox<>(UnitType.values());
        fromUnitCombo = new JComboBox<>();
        toUnitCombo = new JComboBox<>();
        ActionListener categoryListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateUnitComboBoxesBasedOnCategory();
            }
        };
        categoryCombo.addActionListener(categoryListener);
        convertButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String valueText = valueField.getText().trim();
                try {
                    BigDecimal value = new BigDecimal(valueText);
                    Unit sourceUnit = (Unit) fromUnitCombo.getSelectedItem();
                    Unit targetUnit = (Unit) toUnitCombo.getSelectedItem();
                    if (sourceUnit == null || targetUnit == null) {
                        JOptionPane.showMessageDialog(
                                frame,
                                "Please select valid units.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    Measurement inputMeasurement = new Measurement(value, sourceUnit);
                    Measurement result = converterService.convert(inputMeasurement, targetUnit);
                    resultLabel.setText(result.getValue() + " " + targetUnit);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                            frame,
                            "Please enter a valid number.",
                            "Invalid Input",
                            JOptionPane.ERROR_MESSAGE);
                } catch (ConversionException ex) {
                    JOptionPane.showMessageDialog(
                            frame,
                            ex.getMessage(),
                            "Conversion Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel inputPanel = new JPanel(
                new GridLayout(0, 2, 5, 5));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        inputPanel.add(categoryLabel);
        inputPanel.add(categoryCombo);
        inputPanel.add(valueLabel);
        inputPanel.add(valueField);
        inputPanel.add(fromUnitLabel);
        inputPanel.add(fromUnitCombo);
        inputPanel.add(toUnitLabel);
        inputPanel.add(toUnitCombo);
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER));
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
        fromUnitCombo.removeAllItems();
        toUnitCombo.removeAllItems();
        if (units != null && units.length > 0) {
            for (Unit unit : units) {
                fromUnitCombo.addItem(unit);
                toUnitCombo.addItem(unit);
            }
            fromUnitCombo.setSelectedIndex(0);
            toUnitCombo.setSelectedIndex(0);
        }
    }

    public static void main(String[] args) {
        new UnitConverterGUI();
    }
}