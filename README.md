# Comprehensive Unit Converter

A versatile command-line (or GUI) utility built with Java to perform various unit conversions, including length, weight, temperature, and real-time currency exchange rates. It also supports user-defined custom units with persistence.

## Features

*   **Standard Unit Conversions:**
    *   **Length:** Meters (m), Kilometers (km), Centimeters (cm), Millimeters (mm), Miles (mi), Yards (yd), Feet (ft), Inches (in).
    *   **Weight:** Kilograms (kg), Grams (g), Milligrams (mg), Pounds (lb), Ounces (oz).
    *   **Temperature:** Celsius (°C), Fahrenheit (°F), Kelvin (K). (Handles conversion formulae with offsets).
*   **Real-time Currency Conversion:**
    *   Fetches up-to-date exchange rates from an external API (e.g., ExchangeRate-API - *mention the specific one you used if known*).
    *   Supports common currency codes (e.g., USD, EUR, GBP, JPY, INR - *list the main ones you added*).
*   **Custom Units:**
    *   Define your own units based on existing standard units (e.g., define "Furlong" based on "Mile").
    *   Custom units are saved and persist across application sessions.
*   **Conversion History:**
    *   Remembers the last 10 successful conversions performed.
    *   History persists across application sessions.
*   **User Interface:**
    *   [*Choose ONE based on your implementation:*] Simple and interactive Console Interface.
    *   [*Choose ONE based on your implementation:*] Basic Graphical User Interface using [Java Swing / JavaFX].
*   **Precision:** Uses `BigDecimal` for accurate calculations, especially important for financial conversions.
*   **Error Handling:** Provides feedback for invalid inputs, incompatible units, or API communication issues.

## Prerequisites

To run this application, you only need:

*   **Java Runtime Environment (JRE):** Version 17 or later. (Verify this matches the Java version you used for development, specified in your `pom.xml` or `build.gradle`). You can download Java from [Oracle](https://www.oracle.com/java/technologies/downloads/) or opt for an open-source distribution like [OpenJDK](https://openjdk.java.net/).

    You can check your installed Java version by opening a terminal or command prompt and typing:
    ```bash
    java -version
    ```

## How to Run

1.  **Download the JAR:** Obtain the executable JAR file (e.g., `unit-converter-app-1.0.0.jar`).
    *   *If you built it yourself:* You can find it in the `target/` directory (for Maven builds) or `build/libs/` directory (for Gradle builds) after running the build command.
    *   *If distributing:* Mention where users can download it from (e.g., GitHub Releases page).

2.  **Open Terminal/Command Prompt:** Open your system's terminal (Linux/macOS) or command prompt (Windows).

3.  **Navigate to the Directory:** Use the `cd` command to go to the directory where you downloaded or located the JAR file.
    ```bash
    cd path/to/the/directory/containing/the/jar
    ```

4.  **Run the Application:** Execute the following command, replacing `<your-jar-file-name.jar>` with the actual name of the downloaded JAR file:
    ```bash
    java -jar <your-jar-file-name.jar>
    ```
    For example:
    ```bash
    java -jar unit-converter-app-1.0.0.jar
    ```

5.  **Follow On-Screen Instructions:** The application will start, and you can interact with it according to its UI (console prompts or GUI elements).

## Configuration & Data Files

This application stores user-defined data persistently on your computer:

*   **Custom Units:** Your custom unit definitions are saved in a file named `custom_units.json`.
*   **Conversion History:** Your recent conversion history is saved in a file named `conversion_history.json`.

These files are located in a hidden directory within your user home directory:

*   **Location:** `~/.unit-converter/`
    *   On Windows: `C:\\Users\\YourUsername\\.unit-converter\\`
    *   On macOS/Linux: `/Users/YourUsername/.unit-converter/` or `/home/YourUsername/.unit-converter/`

You can view or manually edit these JSON files if needed, but be cautious as invalid JSON might prevent the application from loading the data correctly. Deleting these files will reset your custom units or history.

## Building from Source (Optional)

If you want to build the project yourself:

1.  **Clone the Repository:**
    ```bash
    git clone <repository-url>
    cd comprehensive-unit-converter
    ```
2.  **Prerequisites for Building:**
    *   Java Development Kit (JDK) version 17 or later.
    *   [*Choose one:*] Apache Maven ([installation guide](https://maven.apache.org/install.html))
    *   [*Choose one:*] Gradle ([installation guide](https://gradle.org/install/)) (The project includes a Gradle wrapper `./gradlew`, so you might not need a system-wide install).
    *   (Optional) An API key for the currency conversion service, potentially set as an environment variable (mention details if applicable).

3.  **Build Command:**
    *   **Maven:**
      ```bash
      mvn clean package
      ```
      (The executable JAR will be in the `target/` directory).
    *   **Gradle:**
      ```bash
      ./gradlew shadowJar
      # or possibly: ./gradlew build
      ```
      (The executable JAR will be in the `build/libs/` directory).

## License (Optional)

[*If you want to add a license, state it here. Common choices for open source:*]
*   This project is licensed under the MIT License - see the [LICENSE.md](LICENSE.md) file for details.
*   This project is licensed under the Apache License 2.0 - see the [LICENSE.md](LICENSE.md) file for details.
*   This project is provided "as is" with no license specified.
