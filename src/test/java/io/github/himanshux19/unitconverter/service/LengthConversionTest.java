package io.github.himanshux19.unitconverter.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.github.himanshux19.unitconverter.model.*;
import io.github.himanshux19.unitconverter.exception.ConversionException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Length Conversion Tests")
class LengthConversionTest {

    private ConverterService converterService;
    private CustomUnitRegistry customUnitRegistry;

    @BeforeEach 
    void setUp() {
        customUnitRegistry = new CustomUnitRegistry();
        converterService = new ConverterService();
        System.out.println("Setting up ConverterService for a new Length test...");
    }

    @Test
    @DisplayName("Placeholder: Kilometers to Miles")
    void testKmToMiles_Placeholder() {
        assertTrue(true, "Placeholder test, needs implementation");
        System.out.println("Ran placeholder test: testKmToMiles_Placeholder");
    }

    @Test
    @DisplayName("Placeholder: Incompatible Units (Length to Weight)")
    void testIncompatibleUnits_Placeholder() {
        assertTrue(true, "Placeholder test, needs implementation");
        System.out.println("Ran placeholder test: testIncompatibleUnits_Placeholder");
    }
}
