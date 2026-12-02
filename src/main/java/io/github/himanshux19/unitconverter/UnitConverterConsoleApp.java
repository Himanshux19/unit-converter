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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class UnitConverterConsoleApp {

    private static final DateTimeFormatter HISTORY_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ConverterService converterService;
    private final CustomUnitRegistry customUnitRegistry;
    private final ConversionHistoryService historyService;

    public UnitConverterConsoleApp() {
        this(new ConverterService(), new CustomUnitRegistry(), new ConversionHistoryService());
    }

    public UnitConverterConsoleApp(
            ConverterService converterService,
            CustomUnitRegistry customUnitRegistry,
            ConversionHistoryService historyService) {
        this.converterService = Objects.requireNonNull(converterService, "ConverterService cannot be null");
        this.customUnitRegistry = Objects.requireNonNull(customUnitRegistry, "CustomUnitRegistry cannot be null");
        this.historyService = Objects.requireNonNull(historyService, "ConversionHistoryService cannot be null");
    }

    public void run() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Welcome to the Comprehensive Unit Converter!");
            boolean isRunning = true;
            while (isRunning) {
                System.out.println("\n========================================");
                System.out.println("Main Menu:");
                System.out.println("1. Convert Units");
                System.out.println("2. View Conversion History");
                System.out.println("3. Manage Custom Units");
                System.out.println("4. Exit");
                System.out.print("Select an option (1-4): ");

                String choice = readLineOrNull(scanner);
                if (choice == null) {
                    break;
                }

                switch (choice.trim()) {
                    case "1" -> performConversionFlow(scanner);
                    case "2" -> viewHistoryFlow(scanner);
                    case "3" -> manageCustomUnitsFlow(scanner);
                    case "4", "exit", "quit" -> isRunning = false;
                    default -> System.out.println("Error: Invalid option. Please enter a number between 1 and 4.");
                }
            }
            System.out.println("\nThank you for using the Unit Converter. Goodbye!");
        }
    }

    private void performConversionFlow(Scanner scanner) {
        UnitType selectedCategory = promptCategory(scanner, UnitType.values());
        if (selectedCategory == null) {
            return;
        }

        BigDecimal valueToConvert = promptBigDecimal(scanner, "Enter the value to convert: ");
        if (valueToConvert == null) {
            return;
        }

        List<Unit> availableUnits = customUnitRegistry.getAllUnitsByType(selectedCategory);
        if (availableUnits.isEmpty()) {
            System.out.println("Error: No units available for " + selectedCategory.name() + ".");
            return;
        }

        System.out.println("\nAvailable units for " + selectedCategory.name() + ":");
        printUnitsList(availableUnits);

        Unit sourceUnit = promptUnitSelection(scanner, availableUnits, "Select source unit number");
        if (sourceUnit == null) {
            return;
        }
        System.out.println("Selected source unit: " + sourceUnit.getName() + " (" + sourceUnit.getSymbol() + ")");

        Unit targetUnit = promptUnitSelection(scanner, availableUnits, "Select target unit number");
        if (targetUnit == null) {
            return;
        }
        System.out.println("Selected target unit: " + targetUnit.getName() + " (" + targetUnit.getSymbol() + ")");

        try {
            Measurement inputMeasurement = new Measurement(valueToConvert, sourceUnit);
            Measurement conversionResult = converterService.convert(inputMeasurement, targetUnit);

            ConversionRecord record = new ConversionRecord(inputMeasurement, conversionResult, LocalDateTime.now());
            historyService.addRecord(record);

            System.out.printf("%nResult: %s = %s%n",
                    formatMeasurement(inputMeasurement),
                    formatMeasurement(conversionResult));
        } catch (ConversionException e) {
            System.out.println("\nError: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\nError: An unexpected error occurred during conversion: " + e.getMessage());
        }
    }

    private void viewHistoryFlow(Scanner scanner) {
        System.out.println("\n--- Conversion History (Last " + ConversionHistoryService.MAX_HISTORY_SIZE + ") ---");
        List<ConversionRecord> history = historyService.getHistoryNewestFirst();
        if (history.isEmpty()) {
            System.out.println("No conversion history recorded yet.");
            return;
        }

        int index = 1;
        for (ConversionRecord record : history) {
            String formattedTimestamp = record.timestamp().format(HISTORY_TIMESTAMP_FORMAT);
            System.out.printf("%d. [%s] %s => %s%n",
                    index++,
                    formattedTimestamp,
                    formatMeasurement(record.inputMeasurement()),
                    formatMeasurement(record.outputMeasurement()));
        }

        System.out.print("\nClear history? (yes/no): ");
        String answer = readLineOrNull(scanner);
        if (answer != null) {
            String normalized = answer.trim().toLowerCase();
            if (normalized.equals("yes") || normalized.equals("y")) {
                historyService.clearHistory();
                System.out.println("Conversion history cleared.");
            }
        }
    }

    private void manageCustomUnitsFlow(Scanner scanner) {
        boolean managing = true;
        while (managing) {
            System.out.println("\n--- Custom Units ---");
            System.out.println("1. List Custom Units");
            System.out.println("2. Add Custom Unit");
            System.out.println("3. Remove Custom Unit");
            System.out.println("4. Back to Main Menu");
            System.out.print("Select an option (1-4): ");

            String choice = readLineOrNull(scanner);
            if (choice == null) {
                return;
            }

            switch (choice.trim()) {
                case "1" -> listCustomUnits();
                case "2" -> addCustomUnitFlow(scanner);
                case "3" -> removeCustomUnitFlow(scanner);
                case "4" -> managing = false;
                default -> System.out.println("Error: Invalid option. Please enter 1-4.");
            }
        }
    }

    private void listCustomUnits() {
        List<CustomUnitDefinition> customUnits = customUnitRegistry.getAllCustomUnits();
        if (customUnits.isEmpty()) {
            System.out.println("No custom units defined yet.");
            return;
        }
        System.out.println("\nDefined Custom Units:");
        for (int i = 0; i < customUnits.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, customUnits.get(i));
        }
    }

    private void addCustomUnitFlow(Scanner scanner) {
        UnitType[] supportedTypes = { UnitType.LENGTH, UnitType.WEIGHT, UnitType.CURRENCY };
        UnitType type = promptCategory(scanner, supportedTypes);
        if (type == null) {
            return;
        }

        System.out.print("Enter custom unit name (e.g., Furlong): ");
        String name = readLineOrNull(scanner);
        if (name == null || name.isBlank()) {
            System.out.println("Error: Custom unit name cannot be blank.");
            return;
        }

        List<Unit> standardUnits = customUnitRegistry.getStandardUnits(type);
        System.out.println("\nSelect the base standard unit:");
        printUnitsList(standardUnits);

        Unit baseUnit = promptUnitSelection(scanner, standardUnits, "Select base unit number");
        if (baseUnit == null) {
            return;
        }

        BigDecimal factor = promptBigDecimal(scanner,
                "Enter conversion factor (1 " + name.trim() + " = ? " + baseUnit.getSymbol() + "): ");
        if (factor == null) {
            return;
        }

        try {
            CustomUnitDefinition definition = new CustomUnitDefinition(name.trim(), type, baseUnit, factor);
            customUnitRegistry.addCustomUnit(definition);
            System.out.println("Added custom unit: " + definition);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void removeCustomUnitFlow(Scanner scanner) {
        List<CustomUnitDefinition> customUnits = customUnitRegistry.getAllCustomUnits();
        if (customUnits.isEmpty()) {
            System.out.println("No custom units to remove.");
            return;
        }
        System.out.println("\nSelect custom unit to remove:");
        for (int i = 0; i < customUnits.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, customUnits.get(i));
        }
        System.out.printf("Enter unit number (1-%d): ", customUnits.size());
        String input = readLineOrNull(scanner);
        if (input == null) {
            return;
        }
        try {
            int choice = Integer.parseInt(input.trim());
            if (choice < 1 || choice > customUnits.size()) {
                System.out.println("Error: Invalid selection.");
                return;
            }
            CustomUnitDefinition selected = customUnits.get(choice - 1);
            if (customUnitRegistry.removeCustomUnit(selected.name(), selected.type())) {
                System.out.println("Removed custom unit: " + selected.name());
            } else {
                System.out.println("Error: Could not remove custom unit.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid number.");
        }
    }

    private UnitType promptCategory(Scanner scanner, UnitType[] categories) {
        System.out.println("\nPlease select the category:");
        for (int i = 0; i < categories.length; i++) {
            System.out.printf("%d. %s%n", i + 1, categories[i].name());
        }
        System.out.printf("Enter category choice (1-%d): ", categories.length);
        String inputLine = readLineOrNull(scanner);
        if (inputLine == null) {
            return null;
        }
        try {
            int categoryChoice = Integer.parseInt(inputLine.trim());
            if (categoryChoice < 1 || categoryChoice > categories.length) {
                System.out.println("Error: Invalid choice number. Must be between 1 and " + categories.length + ".");
                return null;
            }
            UnitType selected = categories[categoryChoice - 1];
            System.out.println("Selected category: " + selected.name());
            return selected;
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid input. Please enter a number.");
            return null;
        }
    }

    private BigDecimal promptBigDecimal(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String line = readLineOrNull(scanner);
        if (line == null) {
            return null;
        }
        try {
            return new BigDecimal(line.trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid input. Please enter a valid number (e.g., 100, 1.5, -20.0).");
            return null;
        }
    }

    private void printUnitsList(List<Unit> units) {
        for (int i = 0; i < units.size(); i++) {
            Unit currentUnit = units.get(i);
            if (currentUnit instanceof CustomUnitDefinition) {
                System.out.printf("%d. %s%n", i + 1, currentUnit);
            } else {
                System.out.printf("%d. %s (%s)%n", i + 1, currentUnit.getName(), currentUnit.getSymbol());
            }
        }
    }

    private Unit promptUnitSelection(Scanner scanner, List<Unit> units, String promptPrefix) {
        System.out.printf("%s (1-%d): ", promptPrefix, units.size());
        String inputLine = readLineOrNull(scanner);
        if (inputLine == null) {
            return null;
        }
        try {
            int choice = Integer.parseInt(inputLine.trim());
            if (choice < 1 || choice > units.size()) {
                System.out.println("Error: Invalid unit number. Must be between 1 and " + units.size() + ".");
                return null;
            }
            return units.get(choice - 1);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid input. Please enter a number.");
            return null;
        }
    }

    private String readLineOrNull(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    private String formatMeasurement(Measurement measurement) {
        BigDecimal value = measurement.getValue();
        String formattedValue = value.compareTo(BigDecimal.ZERO) == 0
                ? "0"
                : value.stripTrailingZeros().toPlainString();
        return String.format("%s %s", formattedValue, measurement.getUnit().getSymbol());
    }

    public static void main(String[] args) {
        new UnitConverterConsoleApp().run();
    }
}
