package io.github.himanshux19.unitconverter.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.github.himanshux19.unitconverter.model.*;
import io.github.himanshux19.unitconverter.exception.ConversionException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Weight Conversion Tests")
class WeightConversionTest {

    private ConverterService converterService;
    private CustomUnitRegistry customUnitRegistry;

    @BeforeEach
    void setUp() {
        customUnitRegistry = new CustomUnitRegistry();
        converterService = new ConverterService();
        System.out.println("Setting up ConverterService for a new Weight test...");
    }

    @Test
    @DisplayName("Placeholder: Kilograms to Pounds")
    void testKgToPounds_Placeholder() {
        assertTrue(true, "Placeholder test, needs implementation");
        System.out.println("Ran placeholder test: testKgToPounds_Placeholder");
    }
}