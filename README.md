# Comprehensive Unit Converter

A Java 17 unit conversion application supporting **Length**, **Weight**, **Temperature**, and **Currency** conversions, complete with custom unit definitions, persistent conversion history, a **Swing desktop GUI**, and an **interactive console interface**.

## Features

- **Standard Unit Conversions**
  - **Length:** Meter (`m`), Kilometer (`km`), Centimeter (`cm`), Millimeter (`mm`), Mile (`mi`), Yard (`yd`), Foot (`ft`), Inch (`in`)
  - **Weight:** Kilogram (`kg`), Gram (`g`), Milligram (`mg`), Pound (`lb`), Ounce (`oz`)
  - **Temperature:** Celsius (`°C`), Fahrenheit (`°F`), Kelvin (`K`)
  - **Currency:** `USD`, `EUR`, `GBP`, `JPY`, `INR`, `CAD`, `AUD`, `CHF`, `CNY`
- **Live Currency Exchange Rates**
  - Supports multiple providers: **Open Exchange Rates** (default), **ExchangeRate-API**, and **Frankfurter** (no API key required)
  - In-memory exchange-rate caching with a 1-hour TTL to minimize network calls
- **Custom Unit Definitions**
  - Add and remove custom units for `LENGTH`, `WEIGHT`, and `CURRENCY` based on any standard unit and a positive conversion factor
  - Automatically persisted to JSON across sessions
- **Conversion History**
  - Stores the last 10 conversions with timestamps in JSON
  - View and clear history from either the GUI or console interface
- **Dual User Interfaces**
  - **Desktop GUI (`UnitConverterGUI`):** Swing interface with category/unit selectors, unit swap button, async conversion execution, live history list, and a custom unit management dialog
  - **Console App (`UnitConverterConsoleApp`):** Menu-driven CLI for conversions, history management, and custom unit CRUD
  - **Unified Launcher (`UnitConverterApp`):** Launches the GUI by default, or the console interface when `--console` / `-c` is passed (or automatically in headless environments)
- **High-Precision Math & Validation**
  - Uses `BigDecimal` (`MathContext.DECIMAL64` for physical units; 16-digit `HALF_UP` calculation precision rounded to 4 decimal places for currency)
  - Typed exception hierarchy (`ConversionException`, `IncompatibleUnitsException`, `ApiException`, `RateNotFoundException`)

## Tech Stack

- **Language:** Java 17
- **Build & Packaging:** Maven (`maven-compiler-plugin`, `maven-shade-plugin`)
- **UI:** Java Swing
- **Networking & JSON:** `java.net.http.HttpClient`, Jackson (`jackson-databind`, `jackson-datatype-jsr310`)
- **Testing:** JUnit 5 (`junit-jupiter-engine`, `junit-jupiter-params`)

## Prerequisites

- **Java Development Kit (JDK):** 17 or newer
- **Maven:** 3.9+ (recommended)

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/himanshux19/unit-converter.git
cd unit-converter
```

### 2. Configure currency conversion (optional for non-currency units)

`CurrencyApiService` supports three providers configured via environment variables or a `config.properties` file (placed in the project root/working directory or on the classpath; `config.properties` is gitignored).

| Provider (`CURRENCY_API_PROVIDER`) | API Key Required | Key Property / Env Var |
| :--- | :--- | :--- |
| `OPEN_EXCHANGE_RATES` *(default)* | Yes | `OPEN_EXCHANGE_RATES_APP_ID` (or `EXCHANGE_RATE_API_KEY` / `api.key`) |
| `EXCHANGE_RATE_API` | Yes | `EXCHANGE_RATE_API_KEY` (or `api.key`) |
| `FRANKFURTER` | No | — |

**Example using `config.properties` with Frankfurter (no API key needed):**

```properties
CURRENCY_API_PROVIDER=FRANKFURTER
```

**Example using `config.properties` with ExchangeRate-API:**

```properties
CURRENCY_API_PROVIDER=EXCHANGE_RATE_API
EXCHANGE_RATE_API_KEY=your_api_key_here
```

**Example using environment variables (PowerShell / Bash):**

```powershell
$env:CURRENCY_API_PROVIDER="EXCHANGE_RATE_API"
$env:EXCHANGE_RATE_API_KEY="your_api_key_here"
```

```bash
export CURRENCY_API_PROVIDER=EXCHANGE_RATE_API
export EXCHANGE_RATE_API_KEY=your_api_key_here
```

### 3. Build the executable JAR

```bash
mvn clean package
```

This compiles the project, runs the test suite, and generates a shaded (uber) JAR with all dependencies bundled at:

```text
target/unit-converter-1.0-SNAPSHOT.jar
```

## Running the Application

### Unified Launcher (`UnitConverterApp`)

Launch the Swing GUI (automatically falls back to console mode if running in a headless environment):

```bash
java -jar target/unit-converter-1.0-SNAPSHOT.jar
```

Launch in console mode explicitly (`--console` or `-c`):

```bash
java -jar target/unit-converter-1.0-SNAPSHOT.jar --console
```

### Launching Specific Entry Points

```bash
# Console interface
java -cp target/unit-converter-1.0-SNAPSHOT.jar io.github.himanshux19.unitconverter.UnitConverterConsoleApp

# Swing GUI
java -cp target/unit-converter-1.0-SNAPSHOT.jar io.github.himanshux19.unitconverter.UnitConverterGUI

# Manual conversion smoke test runner
java -cp target/unit-converter-1.0-SNAPSHOT.jar io.github.himanshux19.unitconverter.ManualTester
```

## Usage Overview

### Console Interface

The main menu provides four actions:

1. **Convert Units** — Choose a category (`LENGTH`, `WEIGHT`, `TEMPERATURE`, `CURRENCY`), enter a numeric value, select source and target units (including any custom units), and view the converted result.
2. **View Conversion History** — Displays up to the 10 most recent conversions (newest first) with timestamps and prompts to optionally clear history.
3. **Manage Custom Units** — List defined custom units, add a new custom unit (name, category, base standard unit, and factor), or remove an existing custom unit.
4. **Exit** — Quit the application.

### Desktop GUI

- Select a **Category**, enter a **Value**, and choose **From Unit** / **To Unit** (or click **Swap** to reverse them).
- Click **Convert** (or press **Enter** in the value field) to compute the conversion asynchronously.
- Click **Custom Units...** to add or remove custom unit definitions.
- View recent conversions in the **Conversion History** panel or click **Clear History** to reset it.

## Persistence

User data is stored as JSON in `~/.unit-converter/` (falling back to the current working directory if the home directory is unavailable):

- `~/.unit-converter/custom_units.json` — Saved custom unit definitions
- `~/.unit-converter/conversion_history.json` — Up to 10 most recent conversion records

## Running Tests

Run the JUnit 5 test suite with Maven:

```bash
mvn test
```

The test suite includes 39 unit tests across 8 test classes covering `ConverterService`, `CurrencyApiService`, `CustomUnitRegistry`, `ConversionHistoryService`, `UnitRegistry`, and length, weight, and temperature conversions.

## Project Structure

```text
unit-converter/
├── pom.xml                                        # Maven configuration and shade plugin setup
├── README.md
└── src/
    ├── main/java/io/github/himanshux19/unitconverter/
    │   ├── UnitConverterApp.java                  # Unified GUI/CLI launcher
    │   ├── UnitConverterConsoleApp.java           # Interactive console interface
    │   ├── UnitConverterGUI.java                  # Swing desktop GUI
    │   ├── ManualTester.java                      # Standalone manual conversion smoke runner
    │   ├── exception/                             # Custom checked conversion and API exceptions
    │   │   ├── ApiException.java
    │   │   ├── ConversionException.java
    │   │   ├── IncompatibleUnitsException.java
    │   │   └── RateNotFoundException.java
    │   ├── history/
    │   │   └── ConversionHistoryService.java      # Bounded (10-entry) JSON conversion history
    │   ├── model/                                 # Domain models, unit enums, and API DTOs
    │   │   ├── CurrencyUnit.java
    │   │   ├── CustomUnitDefinition.java
    │   │   ├── ConversionRecord.java
    │   │   ├── LengthUnit.java
    │   │   ├── Measurement.java
    │   │   ├── TemperatureUnit.java
    │   │   ├── Unit.java
    │   │   ├── UnitType.java
    │   │   ├── WeightUnit.java
    │   │   └── api/CurrencyApiResponse.java
    │   ├── persistence/
    │   │   └── CustomUnitData.java                # JSON serialization record for custom units
    │   ├── service/                               # Core conversion, custom unit, and API services
    │   │   ├── ConverterService.java
    │   │   ├── CurrencyApiService.java
    │   │   └── CustomUnitRegistry.java
    │   └── util/
    │       └── UnitRegistry.java                  # Standard unit lookup utility
    └── test/java/io/github/himanshux19/unitconverter/
        ├── history/ConversionHistoryServiceTest.java
        ├── service/ConverterServiceTest.java
        ├── service/CurrencyApiServiceTest.java
        ├── service/CustomUnitRegistryTest.java
        ├── service/LengthConversionTest.java
        ├── service/TemperatureConversionTest.java
        ├── service/WeightConversionTest.java
        └── util/UnitRegistryTest.java
```
