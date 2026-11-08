// Location: src/test/java/io/github/yourusername/unitconverter/service/TemperatureConversionTest.java
package io.github.himanshux19.unitconverter.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.github.himanshux19.unitconverter.model.*;
import io.github.himanshux19.unitconverter.exception.ConversionException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Temperature Conversion Tests")
class TemperatureConversionTest {

    private ConverterService converterService;
    private CustomUnitRegistry customUnitRegistry;
    private static final int TEMP_SCALE = 5;

    @BeforeEach
    void setUp() {
        customUnitRegistry = new CustomUnitRegistry();
        converterService = new ConverterService();
    }

    @Test
    @DisplayName("0 degrees Celsius should convert to 32 degrees Fahrenheit")
    void testCelsiusToFahrenheit_Zero() throws ConversionException {
        // Arrange: 0 Celsius
        Measurement input = new Measurement(BigDecimal.ZERO, TemperatureUnit.CELSIUS);
        Unit targetUnit = TemperatureUnit.FAHRENHEIT;
        BigDecimal expectedValue = new BigDecimal("32");

        Measurement result = converterService.convert(input, targetUnit);

        assertNotNull(result);
        assertEquals(targetUnit, result.getUnit());
        assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                "0°C should be exactly 32°F");
        System.out.printf("Executed testCelsiusToFahrenheit_Zero: 0 C -> %s F (Expected: %s)%n",
                result.getValue().toPlainString(), expectedValue.toPlainString());
    }

    @Test
    @DisplayName("100 degrees Celsius should convert to 212 degrees Fahrenheit")
    void testCelsiusToFahrenheit_Boiling() throws ConversionException {
        Measurement input = new Measurement(new BigDecimal("100"), TemperatureUnit.CELSIUS);
        Unit targetUnit = TemperatureUnit.FAHRENHEIT;
        BigDecimal expectedValue = new BigDecimal("212");

        Measurement result = converterService.convert(input, targetUnit);

        assertNotNull(result);
        assertEquals(targetUnit, result.getUnit());
        assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                "100°C should be exactly 212°F");
        System.out.printf("Executed testCelsiusToFahrenheit_Boiling: 100 C -> %s F (Expected: %s)%n",
                result.getValue().toPlainString(), expectedValue.toPlainString());
    }

    @Test
    @DisplayName("32 degrees Fahrenheit should convert to 0 degrees Celsius")
    void testFahrenheitToCelsius_Freezing() throws ConversionException {
        Measurement input = new Measurement(new BigDecimal("32"), TemperatureUnit.FAHRENHEIT);
        Unit targetUnit = TemperatureUnit.CELSIUS;
        BigDecimal expectedValue = BigDecimal.ZERO;

        Measurement result = converterService.convert(input, targetUnit);

        assertNotNull(result);
        assertEquals(targetUnit, result.getUnit());
        assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                "32°F should be exactly 0°C");
        System.out.printf("Executed testFahrenheitToCelsius_Freezing: 32 F -> %s C (Expected: %s)%n",
                result.getValue().toPlainString(), expectedValue.toPlainString());
    }

    @Test
    @DisplayName("20 degrees Celsius should convert to 293.15 Kelvin")
    void testCelsiusToKelvin() throws ConversionException {
        Measurement input = new Measurement(new BigDecimal("20"), TemperatureUnit.CELSIUS);
        Unit targetUnit = TemperatureUnit.KELVIN;
        BigDecimal expectedValue = new BigDecimal("293.15");

        Measurement result = converterService.convert(input, targetUnit);

        assertNotNull(result);
        assertEquals(targetUnit, result.getUnit());
        assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                "20°C should be 293.15 K");
        System.out.printf("Executed testCelsiusToKelvin: 20 C -> %s K (Expected: %s)%n",
                result.getValue().toPlainString(), expectedValue.toPlainString());
    }

}