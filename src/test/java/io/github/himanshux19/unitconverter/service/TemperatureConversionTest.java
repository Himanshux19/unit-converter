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
                Measurement input = new Measurement(BigDecimal.ZERO, TemperatureUnit.CELSIUS);
                Unit targetUnit = TemperatureUnit.FAHRENHEIT;
                BigDecimal expectedValue = new BigDecimal("32");
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be FAHRENHEIT");
                assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                                "0°C -> °F conversion value mismatch. Expected exactly: 32");
        }

        @Test
        @DisplayName("100 degrees Celsius should convert to 212 degrees Fahrenheit")
        void testCelsiusToFahrenheit_Boiling() throws ConversionException {
                Measurement input = new Measurement(new BigDecimal("100"), TemperatureUnit.CELSIUS);
                Unit targetUnit = TemperatureUnit.FAHRENHEIT;
                BigDecimal expectedValue = new BigDecimal("212");
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be FAHRENHEIT");
                assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                                "100°C -> °F conversion value mismatch. Expected exactly: 212");
        }

        @Test
        @DisplayName("32 degrees Fahrenheit should convert to 0 degrees Celsius")
        void testFahrenheitToCelsius_Freezing() throws ConversionException {
                Measurement input = new Measurement(new BigDecimal("32"), TemperatureUnit.FAHRENHEIT);
                Unit targetUnit = TemperatureUnit.CELSIUS;
                BigDecimal expectedValue = BigDecimal.ZERO;
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be CELSIUS");
                assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                                "32°F -> °C conversion value mismatch. Expected exactly: 0");
        }

        @Test
        @DisplayName("20 degrees Celsius should convert to 293.15 Kelvin")
        void testCelsiusToKelvin() throws ConversionException {
                Measurement input = new Measurement(new BigDecimal("20"), TemperatureUnit.CELSIUS);
                Unit targetUnit = TemperatureUnit.KELVIN;
                BigDecimal expectedValue = new BigDecimal("293.15");
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be KELVIN");
                assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                                "20°C -> K conversion value mismatch. Expected exactly: 293.15");
        }

}