package io.github.himanshux19.unitconverter.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.github.himanshux19.unitconverter.model.*;
import io.github.himanshux19.unitconverter.exception.ConversionException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Weight Conversion Tests")
class WeightConversionTest {

        private ConverterService converterService;
        private CustomUnitRegistry customUnitRegistry;
        private static final int DEFAULT_SCALE = 10;

        @BeforeEach
        void setUp() {
                customUnitRegistry = new CustomUnitRegistry();
                converterService = new ConverterService();
        }

        @Test
        @DisplayName("1 Kilogram should convert to 2.2046226218 Pounds")
        void testKilogramToPounds() throws ConversionException {
                Measurement input = new Measurement(BigDecimal.ONE, WeightUnit.KILOGRAM);
                Unit targetUnit = WeightUnit.POUND;
                BigDecimal expectedValue = new BigDecimal("2.2046226218");
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be POUND");
                assertEquals(0,
                                expectedValue.compareTo(
                                                result.getValue().setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)),
                                "1 KG -> POUND conversion value mismatch. Expected approx: "
                                                + expectedValue.toPlainString());
        }

        @Test
        @DisplayName("100 Grams should convert to 3.5273961950 Ounces")
        void testGramsToOunces() throws ConversionException {
                Measurement input = new Measurement(new BigDecimal("100"), WeightUnit.GRAM);
                Unit targetUnit = WeightUnit.OUNCE;
                BigDecimal gramsPerOunce = new BigDecimal("28.349523125");
                BigDecimal ouncesPerGram = BigDecimal.ONE.divide(gramsPerOunce, DEFAULT_SCALE + 5,
                                RoundingMode.HALF_UP);
                BigDecimal expectedValue = new BigDecimal("100").multiply(ouncesPerGram);
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Conversion result should not be null");
                assertEquals(targetUnit, result.getUnit(), "Result unit should be OUNCE");
                assertEquals(0,
                                expectedValue.setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)
                                                .compareTo(result.getValue().setScale(DEFAULT_SCALE,
                                                                RoundingMode.HALF_UP)),
                                "100 G -> OUNCE conversion value mismatch. Expected approx: " + expectedValue
                                                .setScale(DEFAULT_SCALE, RoundingMode.HALF_UP).toPlainString());
        }

        @Test
        @DisplayName("Converting 0 Kilograms to Pounds should result in 0 Pounds")
        void testConvertZeroWeight() throws ConversionException {
                Measurement input = new Measurement(BigDecimal.ZERO, WeightUnit.KILOGRAM);
                Unit targetUnit = WeightUnit.POUND;
                BigDecimal expectedValue = BigDecimal.ZERO;
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Result should not be null for zero input");
                assertEquals(targetUnit, result.getUnit(), "Target unit should be POUND");
                assertEquals(0, expectedValue
                                .compareTo(result.getValue().setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)),
                                "Converting 0 KG should result in 0 POUND");
                System.out.println("Executed testConvertZeroWeight: 0 KG -> " + result.getValue().toPlainString()
                                + " POUND");
        }

        @Test
        @DisplayName("Converting Grams to Grams should return the original measurement object")
        void testConvertToSameWeightUnit() throws ConversionException {
                Measurement input = new Measurement(new BigDecimal("500"), WeightUnit.GRAM);
                Unit targetUnit = WeightUnit.GRAM;
                Measurement result = converterService.convert(input, targetUnit);
                assertNotNull(result, "Result should not be null");
                assertSame(input, result,
                                "Converting a weight unit to itself should return the identical Measurement object");
                assertEquals(input.getValue(), result.getValue(), "Value should remain 500");
                assertEquals(input.getUnit(), result.getUnit(), "Unit should remain GRAM");
                System.out.println(
                                "Executed testConvertToSameWeightUnit: Confirmed input object was returned directly.");
        }
}