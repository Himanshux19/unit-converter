package io.github.himanshux19.unitconverter;

import io.github.himanshux19.unitconverter.exception.ConversionException;
import io.github.himanshux19.unitconverter.history.ConversionHistoryService;
import io.github.himanshux19.unitconverter.model.ConversionRecord;
import io.github.himanshux19.unitconverter.model.CustomUnitDefinition;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.service.ConverterService;
import io.github.himanshux19.unitconverter.service.CustomUnitRegistry;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public class UnitConverterGUI {

    private static final DateTimeFormatter HISTORY_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private JFrame frame;
    private JTextField valueField;
    private JComboBox<UnitType> categoryCombo;
    private JComboBox<Unit> fromUnitCombo;
    private JComboBox<Unit> toUnitCombo;
    private JButton convertButton;
    private JButton swapButton;
    private JButton manageCustomUnitsButton;
    private JButton clearHistoryButton;
    private JLabel resultLabel;
    private DefaultListModel<String> historyListModel;

    private final ConverterService converterService;
    private final CustomUnitRegistry customUnitRegistry;
    private final ConversionHistoryService historyService;

    public UnitConverterGUI() {
        this(new ConverterService(), new CustomUnitRegistry(), new ConversionHistoryService());
    }

    public UnitConverterGUI(
            ConverterService converterService,
            CustomUnitRegistry customUnitRegistry,
            ConversionHistoryService historyService) {
        this.converterService = Objects.requireNonNull(converterService, "ConverterService cannot be null");
        this.customUnitRegistry = Objects.requireNonNull(customUnitRegistry, "CustomUnitRegistry cannot be null");
        this.historyService = Objects.requireNonNull(historyService, "ConversionHistoryService cannot be null");
        SwingUtilities.invokeLater(this::createAndShowGUI);
    }

    private void createAndShowGUI() {
        frame = new JFrame("Comprehensive Unit Converter");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel mainContainer = new JPanel(new BorderLayout(10, 10));
        mainContainer.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Converter Input Panel
        JPanel converterPanel = new JPanel(new GridBagLayout());
        converterPanel.setBorder(new TitledBorder("Convert Units"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        categoryCombo = new JComboBox<>(UnitType.values());
        valueField = new JTextField(16);
        fromUnitCombo = new JComboBox<>();
        toUnitCombo = new JComboBox<>();
        swapButton = new JButton("Swap");
        convertButton = new JButton("Convert");
        manageCustomUnitsButton = new JButton("Custom Units...");

        resultLabel = new JLabel("Enter a value and click Convert.");
        resultLabel.setHorizontalAlignment(SwingConstants.CENTER);
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 14f));
        resultLabel.setBorder(new EmptyBorder(8, 6, 6, 6));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        converterPanel.add(new JLabel("Category:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.gridwidth = 2;
        converterPanel.add(categoryCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        converterPanel.add(new JLabel("Value:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.gridwidth = 2;
        converterPanel.add(valueField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        converterPanel.add(new JLabel("From Unit:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        converterPanel.add(fromUnitCombo, gbc);

        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridheight = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.VERTICAL;
        converterPanel.add(swapButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridheight = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        converterPanel.add(new JLabel("To Unit:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        converterPanel.add(toUnitCombo, gbc);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        actionsPanel.add(convertButton);
        actionsPanel.add(manageCustomUnitsButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        converterPanel.add(actionsPanel, gbc);

        gbc.gridy = 5;
        converterPanel.add(resultLabel, gbc);

        // History Panel
        JPanel historyPanel = new JPanel(new BorderLayout(6, 6));
        historyPanel.setBorder(new TitledBorder("Conversion History (Last " + ConversionHistoryService.MAX_HISTORY_SIZE + ")"));

        historyListModel = new DefaultListModel<>();
        JList<String> historyList = new JList<>(historyListModel);
        historyList.setVisibleRowCount(6);
        JScrollPane historyScrollPane = new JScrollPane(historyList);
        historyScrollPane.setPreferredSize(new Dimension(420, 140));

        clearHistoryButton = new JButton("Clear History");
        JPanel historyFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        historyFooter.add(clearHistoryButton);

        historyPanel.add(historyScrollPane, BorderLayout.CENTER);
        historyPanel.add(historyFooter, BorderLayout.SOUTH);

        mainContainer.add(converterPanel, BorderLayout.NORTH);
        mainContainer.add(historyPanel, BorderLayout.CENTER);
        frame.add(mainContainer, BorderLayout.CENTER);

        // Event Listeners
        categoryCombo.addActionListener(e -> updateUnitComboBoxesBasedOnCategory());
        convertButton.addActionListener(e -> triggerConversion());
        valueField.addActionListener(e -> triggerConversion());
        swapButton.addActionListener(e -> swapSelectedUnits());
        manageCustomUnitsButton.addActionListener(e -> openCustomUnitsDialog());
        clearHistoryButton.addActionListener(e -> {
            historyService.clearHistory();
            refreshHistoryList();
        });

        updateUnitComboBoxesBasedOnCategory();
        refreshHistoryList();

        frame.pack();
        frame.setMinimumSize(new Dimension(520, 440));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void swapSelectedUnits() {
        Unit from = (Unit) fromUnitCombo.getSelectedItem();
        Unit to = (Unit) toUnitCombo.getSelectedItem();
        if (from != null && to != null) {
            fromUnitCombo.setSelectedItem(to);
            toUnitCombo.setSelectedItem(from);
        }
    }

    private void triggerConversion() {
        String valueText = valueField.getText().trim();
        Unit selectedSourceUnit = (Unit) fromUnitCombo.getSelectedItem();
        Unit selectedTargetUnit = (Unit) toUnitCombo.getSelectedItem();

        if (selectedSourceUnit == null || selectedTargetUnit == null) {
            showError("Please select both source and target units.");
            return;
        }
        if (valueText.isEmpty()) {
            showError("Please enter a value to convert.");
            return;
        }

        BigDecimal valueBigDecimal;
        try {
            valueBigDecimal = new BigDecimal(valueText);
        } catch (NumberFormatException nfe) {
            showError("\"" + valueText + "\" is not a valid number.");
            return;
        }

        Measurement inputMeasurement = new Measurement(valueBigDecimal, selectedSourceUnit);
        convertButton.setEnabled(false);
        resultLabel.setForeground(Color.DARK_GRAY);
        resultLabel.setText("Converting...");

        SwingWorker<Measurement, Void> worker = new SwingWorker<>() {
            @Override
            protected Measurement doInBackground() throws Exception {
                return converterService.convert(inputMeasurement, selectedTargetUnit);
            }

            @Override
            protected void done() {
                convertButton.setEnabled(true);
                try {
                    Measurement conversionResult = get();
                    ConversionRecord record = new ConversionRecord(
                            inputMeasurement, conversionResult, LocalDateTime.now());
                    historyService.addRecord(record);
                    refreshHistoryList();

                    resultLabel.setForeground(new Color(0, 100, 0));
                    resultLabel.setText(String.format("%s = %s",
                            formatMeasurement(inputMeasurement),
                            formatMeasurement(conversionResult)));
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    String errorMessage = (cause instanceof ConversionException)
                            ? cause.getMessage()
                            : "An unexpected error occurred during conversion: " + cause.getMessage();
                    showError(errorMessage);
                }
            }
        };
        worker.execute();
    }

    private void showError(String errorMessage) {
        resultLabel.setText(" ");
        JOptionPane.showMessageDialog(
                frame,
                errorMessage != null ? errorMessage : "An unknown error occurred.",
                "Conversion Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void updateUnitComboBoxesBasedOnCategory() {
        UnitType selectedType = (UnitType) categoryCombo.getSelectedItem();
        List<Unit> unitsToShow = selectedType != null
                ? customUnitRegistry.getAllUnitsByType(selectedType)
                : List.of();
        updateUnitComboBoxes(unitsToShow);
    }

    private void updateUnitComboBoxes(List<Unit> units) {
        Unit oldFrom = (Unit) fromUnitCombo.getSelectedItem();
        Unit oldTo = (Unit) toUnitCombo.getSelectedItem();
        fromUnitCombo.removeAllItems();
        toUnitCombo.removeAllItems();
        if (units != null && !units.isEmpty()) {
            for (Unit unit : units) {
                fromUnitCombo.addItem(unit);
                toUnitCombo.addItem(unit);
            }
            if (oldFrom != null) {
                fromUnitCombo.setSelectedItem(oldFrom);
            }
            if (oldTo != null) {
                toUnitCombo.setSelectedItem(oldTo);
            }
            if (fromUnitCombo.getSelectedIndex() == -1) {
                fromUnitCombo.setSelectedIndex(0);
            }
            if (toUnitCombo.getSelectedIndex() == -1) {
                toUnitCombo.setSelectedIndex(units.size() > 1 ? 1 : 0);
            }
        }
    }

    private void refreshHistoryList() {
        historyListModel.clear();
        List<ConversionRecord> history = historyService.getHistoryNewestFirst();
        if (history.isEmpty()) {
            historyListModel.addElement("No conversions recorded yet.");
            clearHistoryButton.setEnabled(false);
        } else {
            clearHistoryButton.setEnabled(true);
            for (ConversionRecord record : history) {
                String line = String.format("[%s] %s => %s",
                        record.timestamp().format(HISTORY_TIMESTAMP_FORMAT),
                        formatMeasurement(record.inputMeasurement()),
                        formatMeasurement(record.outputMeasurement()));
                historyListModel.addElement(line);
            }
        }
    }

    private void openCustomUnitsDialog() {
        JDialog dialog = new JDialog(frame, "Manage Custom Units", true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Add Form
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBorder(new TitledBorder("Add Custom Unit"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<UnitType> typeCombo = new JComboBox<>(
                new UnitType[] { UnitType.LENGTH, UnitType.WEIGHT, UnitType.CURRENCY });
        JTextField nameField = new JTextField(14);
        JComboBox<Unit> baseUnitCombo = new JComboBox<>();
        JTextField factorField = new JTextField(14);
        JButton addButton = new JButton("Add Custom Unit");

        Runnable populateBaseUnits = () -> {
            baseUnitCombo.removeAllItems();
            UnitType type = (UnitType) typeCombo.getSelectedItem();
            if (type != null) {
                for (Unit u : customUnitRegistry.getStandardUnits(type)) {
                    baseUnitCombo.addItem(u);
                }
            }
        };
        typeCombo.addActionListener(e -> populateBaseUnits.run());
        populateBaseUnits.run();

        gbc.gridx = 0;
        gbc.gridy = 0;
        addPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        addPanel.add(typeCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        addPanel.add(new JLabel("Unit Name:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        addPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        addPanel.add(new JLabel("Base Unit:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        addPanel.add(baseUnitCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        addPanel.add(new JLabel("Factor (1 Custom = ? Base):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        addPanel.add(factorField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        addPanel.add(addButton, gbc);

        // Existing Custom Units List
        DefaultListModel<CustomUnitDefinition> customModel = new DefaultListModel<>();
        JList<CustomUnitDefinition> customList = new JList<>(customModel);
        customList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customList.setVisibleRowCount(6);

        Runnable reloadCustomList = () -> {
            customModel.clear();
            for (CustomUnitDefinition def : customUnitRegistry.getAllCustomUnits()) {
                customModel.addElement(def);
            }
        };
        reloadCustomList.run();

        JButton removeButton = new JButton("Remove Selected");
        JButton closeButton = new JButton("Close");

        addButton.addActionListener(e -> {
            UnitType selectedType = (UnitType) typeCombo.getSelectedItem();
            Unit baseUnit = (Unit) baseUnitCombo.getSelectedItem();
            String name = nameField.getText().trim();
            String factorText = factorField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a unit name.", "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            BigDecimal factor;
            try {
                factor = new BigDecimal(factorText);
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dialog, "Factor must be a valid positive number.", "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                CustomUnitDefinition def = new CustomUnitDefinition(name, selectedType, baseUnit, factor);
                customUnitRegistry.addCustomUnit(def);
                nameField.setText("");
                factorField.setText("");
                reloadCustomList.run();
                updateUnitComboBoxesBasedOnCategory();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        removeButton.addActionListener(e -> {
            CustomUnitDefinition selected = customList.getSelectedValue();
            if (selected == null) {
                return;
            }
            customUnitRegistry.removeCustomUnit(selected.name(), selected.type());
            reloadCustomList.run();
            updateUnitComboBoxesBasedOnCategory();
        });

        closeButton.addActionListener(e -> dialog.dispose());

        JPanel listPanel = new JPanel(new BorderLayout(6, 6));
        listPanel.setBorder(new TitledBorder("Defined Custom Units"));
        listPanel.add(new JScrollPane(customList), BorderLayout.CENTER);

        JPanel listButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        listButtons.add(removeButton);
        listButtons.add(closeButton);
        listPanel.add(listButtons, BorderLayout.SOUTH);

        content.add(addPanel, BorderLayout.NORTH);
        content.add(listPanel, BorderLayout.CENTER);
        dialog.add(content);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(440, 420));
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    public ConverterService getConverterService() {
        return converterService;
    }

    public CustomUnitRegistry getCustomUnitRegistry() {
        return customUnitRegistry;
    }

    public ConversionHistoryService getHistoryService() {
        return historyService;
    }

    private String formatMeasurement(Measurement measurement) {
        BigDecimal value = measurement.getValue();
        String formattedValue = value.compareTo(BigDecimal.ZERO) == 0
                ? "0"
                : value.stripTrailingZeros().toPlainString();
        return String.format("%s %s", formattedValue, measurement.getUnit().getSymbol());
    }

    public static void main(String[] args) {
        new UnitConverterGUI();
    }
}
