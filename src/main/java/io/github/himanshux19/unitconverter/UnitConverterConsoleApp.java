package io.github.himanshux19.unitconverter;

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
                System.out.println("<<< Placeholder for conversion steps >>>");
                System.out.print("\nPerform another conversion? (yes/no): ");
                String userChoice = scanner.nextLine().trim().toLowerCase();
                if (!userChoice.equals("yes") && !userChoice.equals("y")) {
                    isRunning = false;
                }
            }
            System.out.println("\nThank you for using the Unit Converter. Goodbye!");
        }
    }
}