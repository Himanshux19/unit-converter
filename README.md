# Comprehensive Unit Converter

A Java-based unit conversion application for length, weight, temperature, and currency conversions. The project is structured around clean model/service classes and includes both a console-based interface and a Swing-based GUI.

## Features

- Length conversions (for example meters, kilometers, miles, feet)
- Weight conversions (for example kilograms, grams, pounds, ounces)
- Temperature conversions (Celsius, Fahrenheit, Kelvin)
- Currency conversions using external exchange-rate data with in-memory caching
- Custom unit definitions (add, remove, and persist to JSON for length, weight, and currency)
- Persistent conversion history (last 10 conversions with timestamps)
- Console interface for interactive conversion workflows, history, and custom units
- Swing GUI for quick conversions, history viewing, and custom unit management
- Validation and exception handling for invalid input and unsupported conversions

## Project status

This project is actively being developed and organized around a reusable conversion architecture. The current codebase includes the main conversion service, unit definitions, custom exception classes, and both command-line and graphical entry points.

## Tech stack

- Java 17
- Maven
- Swing for the desktop GUI
- HTTP-based currency API integration
- BigDecimal-based precision for calculations

## Prerequisites

- Java 17 or newer
- Maven 3.9+ (recommended)

## Getting started

Clone the repository:

```bash
git clone https://github.com/himanshux19/unit-converter.git
cd unit-converter
```

Compile the project:

```bash
mvn clean compile
```

## Running the application

### Launcher (`UnitConverterApp`)

Launch the GUI by default, or pass `--console` (`-c`) for the console interface:

```bash
java -cp target/classes io.github.himanshux19.unitconverter.UnitConverterApp
java -cp target/classes io.github.himanshux19.unitconverter.UnitConverterApp --console
```

### Console version

After compiling:

```bash
java -cp target/classes io.github.himanshux19.unitconverter.UnitConverterConsoleApp
```

### GUI version

```bash
java -cp target/classes io.github.himanshux19.unitconverter.UnitConverterGUI
```

### Running tests

```bash
mvn test
```

## Example usage

The console app prompts you to:

1. Select a category such as LENGTH, WEIGHT, TEMPERATURE, or CURRENCY
2. Enter a numeric value
3. Choose the source unit
4. Choose the target unit
5. View the converted result

The GUI version performs the same workflow in a desktop form with dropdown selectors and a conversion button.

## Repository structure

```text
src/
  main/
    java/
      io/github/himanshux19/unitconverter/
        model/            # Unit definitions and measurement types
        service/          # Conversion and API logic
        exception/        # Custom exceptions
        util/             # Supporting utilities
        UnitConverterConsoleApp.java
        UnitConverterGUI.java
        UnitConverterApp.java
  test/
    java/
```

## Notes

- Currency conversion depends on the configured exchange-rate provider and network access.
- Unit conversion logic is designed to be extensible as the project grows.
- The application is intended to evolve toward a richer conversion experience with additional validation and UX improvements.

## Roadmap

- Improve conversion accuracy and validation across all unit types
- Extend unit coverage and custom user-defined units
- Harden currency API error handling and fallback behavior
- Improve the GUI and make the overall experience more polished
- Add automated tests for conversion scenarios
