package io.github.himanshux19.unitconverter.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.github.himanshux19.unitconverter.model.*;
import io.github.himanshux19.unitconverter.exception.ConversionException;
import io.github.himanshux19.unitconverter.exception.IncompatibleUnitsException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Length Conversion Tests")
class LengthConversionTest {

        private ConverterService converterService;
        private CustomUnitRegistry customUnitRegistry;
        private static final int DEFAULT_SCALE = 10;

        @BeforeEach
        void setUp() {
                customUnitRegistry = new CustomUnitRegistry();
                converterService = new ConverterService();
        }

        @Test
        @DisplayName("1 Kilometer should convert to 0.6213711922 Miles")
        void testKilometerToMiles() throws ConversionException {
                Measurement input = new Measurement(BigDecimal.ONE, LengthUnit.KILOMETER);
                Unit targetUnit = LengthUnit.MILE;
                BigDecimal expectedValue = BigDecimal.ONE.divide(new BigDecimal("1.609344"), DEFAULT_SCALE,
                                RoundingMode.HALF_UP);
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be MILE");
                assertEquals(0, expectedValue
                                .compareTo(result.getValue().setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)),
                                "1 KM -> MILE conversion value mismatch. Expected approx: "
                                                + expectedValue.toPlainString());
        }

        @Test
        @DisplayName("10 Meters should convert to 32.8083989501 Feet")
        void testMetersToFeet() throws ConversionException {
                Measurement input = new Measurement(BigDecimal.TEN, LengthUnit.METER);
                Unit targetUnit = LengthUnit.FOOT;
                BigDecimal expectedValue = BigDecimal.TEN.divide(
                                new BigDecimal("0.3048"), DEFAULT_SCALE, RoundingMode.HALF_UP);
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be FOOT");
                assertEquals(0, expectedValue
                                .compareTo(result.getValue().setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)),
                                "10 M -> FOOT conversion value mismatch. Expected approx: "
                                                + expectedValue.toPlainString());
        }

        @Test
        @DisplayName("5 Inches should convert to 12.7 Centimeters")
        void testInchesToCentimeters() throws ConversionException {
                Measurement input = new Measurement(new BigDecimal("5"), LengthUnit.INCH);
                Unit targetUnit = LengthUnit.CENTIMETER;
                BigDecimal expectedValue = new BigDecimal("12.7");
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be CENTIMETER");
                assertEquals(0, expectedValue.compareTo(result.getValue()),
                                "5 IN -> CM conversion value mismatch. Expected exactly: "
                                                + expectedValue.toPlainString());
        }

        @Test
        @DisplayName("Converting 0 Meters to Feet should result in 0 Feet")
        void testConvertZeroLength() throws ConversionException {
                Measurement input = new Measurement(BigDecimal.ZERO, LengthUnit.METER);
                Unit targetUnit = LengthUnit.FOOT;
                BigDecimal expectedValue = BigDecimal.ZERO;
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Result should not be null even for zero input");
                assertEquals(targetUnit, result.getUnit(), "Target unit should be FOOT");
                assertEquals(0, expectedValue
                                .compareTo(result.getValue().setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)),
                                "Converting 0 METER should result in 0 FOOT");
                System.out.println("Executed testConvertZeroLength: 0 M -> " + result.getValue().toPlainString()
                                + " FOOT");
        }

        @Test
        @DisplayName("Converting a unit to itself should return the original measurement object")
        void testConvertToSameUnit() throws ConversionException {
                Measurement input = new Measurement(BigDecimal.TEN, LengthUnit.METER);
                Unit targetUnit = LengthUnit.METER;
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Result should not be null");
                assertSame(input, result,
                                "Converting a unit to itself should return the identical Measurement object");
                assertEquals(input.getValue(), result.getValue(), "Value should be unchanged");
                assertEquals(input.getUnit(), result.getUnit(), "Unit should be unchanged");
                System.out.println("Executed testConvertToSameUnit: Confirmed input object was returned directly.");
        }
}