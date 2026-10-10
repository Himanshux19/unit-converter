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