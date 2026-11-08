// Location: src/test/java/io/github/yourusername/unitconverter/service/WeightConversionTest.java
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
        // Arrange: 1 Kilogram
        Measurement input = new Measurement(BigDecimal.ONE, WeightUnit.KILOGRAM);
        Unit targetUnit = WeightUnit.POUND;
        BigDecimal expectedValue = new BigDecimal("2.2046226218");
        Measurement result = converterService.convert(input, targetUnit);

        assertNotNull(result);
        assertEquals(targetUnit, result.getUnit());
        assertEquals(0, expectedValue.compareTo(result.getValue().setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)),
                "1 KG should convert to approximately 2.2046226218 Pounds");
        System.out.printf("Executed testKilogramToPounds: 1 KG -> %s POUND (Expected: ~%s)%n",
                result.getValue().toPlainString(), expectedValue.toPlainString());
    }

    @Test
    @DisplayName("100 Grams should convert to 3.527396195 Ounces")
    void testGramsToOunces() throws ConversionException {
        Measurement input = new Measurement(new BigDecimal("100"), WeightUnit.GRAM);
        Unit targetUnit = WeightUnit.OUNCE;
        BigDecimal expectedValue = new BigDecimal("100").multiply(
                BigDecimal.ONE.divide(new BigDecimal("28.349523125"), DEFAULT_SCALE + 5, RoundingMode.HALF_UP))
                .setScale(DEFAULT_SCALE, RoundingMode.HALF_UP);

        Measurement result = converterService.convert(input, targetUnit);

        assertNotNull(result);
        assertEquals(targetUnit, result.getUnit());
        assertEquals(0, expectedValue.compareTo(result.getValue().setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)),
                "100 G should convert to approximately 3.5273961950 Ounces");
        System.out.printf("Executed testGramsToOunces: 100 G -> %s OUNCE (Expected: ~%s)%n",
                result.getValue().toPlainString(), expectedValue.toPlainString());
    }

}