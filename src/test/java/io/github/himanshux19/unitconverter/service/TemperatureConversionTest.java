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

        @Test
        @DisplayName("Converting Celsius to Celsius should return the original measurement object")
        void testConvertToSameTemperatureUnit() throws ConversionException {
                Measurement input = new Measurement(new BigDecimal("20"), TemperatureUnit.CELSIUS);
                Unit targetUnit = TemperatureUnit.CELSIUS;
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Result should not be null");
                assertSame(input, result,
                                "Converting a temperature unit to itself should return the identical Measurement object");
                assertEquals(input.getValue(), result.getValue());
                assertEquals(input.getUnit(), result.getUnit());
                System.out.println(
                                "Executed testConvertToSameTemperatureUnit: Confirmed input object was returned directly.");
        }

        @Test
        @DisplayName("Converting -40 Celsius should convert to -40 Fahrenheit (Intersection Point)")
        void testCelsiusToFahrenheit_Intersection() throws ConversionException {
                // Arrange: -40 Celsius
                Measurement input = new Measurement(new BigDecimal("-40"), TemperatureUnit.CELSIUS);
                Unit targetUnit = TemperatureUnit.FAHRENHEIT;
                BigDecimal expectedValue = new BigDecimal("-40");
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be FAHRENHEIT");
                assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                                "-40°C should be exactly -40°F");
                System.out.println("Executed testCelsiusToFahrenheit_Intersection: -40 C -> "
                                + result.getValue().toPlainString() + " F");
        }

        @Test
        @DisplayName("Converting 0 Kelvin (Absolute Zero) to Celsius should be -273.15 C")
        void testKelvinToCelsius_AbsoluteZero() throws ConversionException {
                Measurement input = new Measurement(BigDecimal.ZERO, TemperatureUnit.KELVIN);
                Unit targetUnit = TemperatureUnit.CELSIUS;
                BigDecimal expectedValue = new BigDecimal("-273.15");
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be CELSIUS");
                assertEquals(0, expectedValue.compareTo(result.getValue().setScale(TEMP_SCALE, RoundingMode.HALF_UP)),
                                "0 K should be exactly -273.15°C");
                System.out.println("Executed testKelvinToCelsius_AbsoluteZero: 0 K -> "
                                + result.getValue().toPlainString() + " C");
        }

        @Test
        @DisplayName("Converting 0 Kelvin (Absolute Zero) to Fahrenheit should be -459.67 F")
        void testKelvinToFahrenheit_AbsoluteZero() throws ConversionException {
                Measurement input = new Measurement(BigDecimal.ZERO, TemperatureUnit.KELVIN);
                Unit targetUnit = TemperatureUnit.FAHRENHEIT;
                BigDecimal expectedValue = new BigDecimal("-459.67");
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be FAHRENHEIT");
                assertEquals(0, expectedValue.compareTo(result.getValue().setScale(2, RoundingMode.HALF_UP)),
                                "0 K should be approximately -459.67°F");
                System.out.println("Executed testKelvinToFahrenheit_AbsoluteZero: 0 K -> "
                                + result.getValue().toPlainString() + " F");
        }

}