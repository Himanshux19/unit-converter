package io.github.himanshux19.unitconverter;

import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.service.ConverterService;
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
                System.out.println("\n<<< Placeholder for entering value and selecting units for "
                        + selectedCategory.name() + " >>>");
                System.out.println("\n<<< Placeholder for category selection and conversion steps >>>");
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