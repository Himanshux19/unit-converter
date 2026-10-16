package io.github.himanshux19.unitconverter;

import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;
import io.github.himanshux19.unitconverter.service.ConverterService;

import java.math.BigDecimal;
import java.util.Scanner;

public class UnitConverterConsoleApp {
    public static void main(String[] args) {
        ConverterService converterService = new ConverterService();
        try (Scanner scanner = new Scanner(System.in)) {
            boolean isRunning = true;
            System.out.println("Welcome to the Comprehensive Unit Converter!");
            while (isRunning) {
                System.out.println("\n----------------------------------------");
                System.out.println("Please select the category of conversion:");
                UnitType[] categories = UnitType.values();
                for (int i = 0; i < categories.length; i++) {
                    System.out.printf("%d. %s%n", i + 1, categories[i].name());
                }
                UnitType selectedCategory = null;
                int categoryChoice = -1;
                System.out.printf("Enter category choice (1-%d): ", categories.length);
                String inputLine = scanner.nextLine();
                try {
                    categoryChoice = Integer.parseInt(inputLine.trim());
                    if (categoryChoice < 1 || categoryChoice > categories.length) {
                        System.out.println(
                                "Error: Invalid choice number. Must be between 1 and " + categories.length + ".");
                        continue;
                    }
                    selectedCategory = categories[categoryChoice - 1];
                    System.out.println("Selected category: " + selectedCategory.name());
                } catch (NumberFormatException e) {
                    System.out.println("Error: Invalid input. Please enter a number.");
                    continue;
                }
                BigDecimal valueToConvert = null;
                System.out.print("Enter the value to convert: ");
                String valueInputLine = scanner.nextLine();
                try {
                    valueToConvert = new BigDecimal(valueInputLine.trim());
                } catch (NumberFormatException e) {
                    System.out.println("Error: Invalid input. Please enter a valid number (e.g., 100, 1.5, -20.0).");
                    continue;
                }
                System.out.println("\nAvailable units for " + selectedCategory.name() + ":");
                Unit[] availableUnits = null;
                switch (selectedCategory) {
                    case LENGTH:
                        availableUnits = LengthUnit.values();
                        break;
                    case WEIGHT:
                        availableUnits = WeightUnit.values();
                        break;
                    case TEMPERATURE:
                        availableUnits = TemperatureUnit.values();
                        break;
                    case CURRENCY:
                        System.out.println(
                                "Error: Currency units are handled dynamically via API and are not listed here yet.");
                        continue;
                    default:
                        System.out.println(
                                "Error: The selected category is currently not supported or has no defined units.");
                        continue;
                }
                if (availableUnits == null || availableUnits.length == 0) {
                    System.out.println("Error: Could not retrieve units for the selected category.");
                    continue;
                }
                for (int i = 0; i < availableUnits.length; i++) {
                    Unit currentUnit = availableUnits[i];
                    System.out.printf("%d. %s (%s)%n", i + 1, currentUnit.getName(), currentUnit.getSymbol());
                }
                Unit sourceUnit = null;
                System.out.printf("Select source unit number (1-%d): ", availableUnits.length);
                String sourceUnitInputLine = scanner.nextLine();
                try {
                    int sourceChoice = Integer.parseInt(sourceUnitInputLine.trim());
                    if (sourceChoice < 1 || sourceChoice > availableUnits.length) {
                        System.out.println("Error: Invalid source unit number. Must be between 1 and "
                                + availableUnits.length + ".");
                        continue;
                    }
                    sourceUnit = availableUnits[sourceChoice - 1];
                    System.out.println(
                            "Selected source unit: " + sourceUnit.getName() + " (" + sourceUnit.getSymbol() + ")");
                } catch (NumberFormatException e) {
                    System.out.println("Error: Invalid input. Please enter a number for the source unit.");
                    continue;
                }
                Unit targetUnit = null;
                System.out.printf("Select target unit number (1-%d): ", availableUnits.length);
                String targetUnitInputLine = scanner.nextLine();
                try {
                    int targetChoice = Integer.parseInt(targetUnitInputLine.trim());
                    if (targetChoice < 1 || targetChoice > availableUnits.length) {
                        System.out.println("Error: Invalid target unit number. Must be between 1 and "
                                + availableUnits.length + ".");
                        continue;
                    }
                    targetUnit = availableUnits[targetChoice - 1];
                    System.out.println(
                            "Selected target unit: " + targetUnit.getName() + " (" + targetUnit.getSymbol() + ")");
                } catch (NumberFormatException e) {
                    System.out.println("Error: Invalid input. Please enter a number for the target unit.");
                    continue;
                }
                System.out.println("<<< Ready to perform conversion... >>>");
                System.out.println("   (Next: Call ConverterService.convert and display result/error)");
                System.out.print("\nPerform another conversion? (yes/no): ");
                String userChoice = scanner.nextLine();
                String normalizedChoice = userChoice.trim().toLowerCase();
                if (!normalizedChoice.equals("yes") && !normalizedChoice.equals("y")) {
                    isRunning = false;
                }
            }
            System.out.println("\nThank you for using the Unit Converter. Goodbye!");
        }
    }
}