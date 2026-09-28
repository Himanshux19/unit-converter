package io.github.himanshux19.unitconverter;

import io.github.himanshux19.unitconverter.exception.ConversionException;
import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.service.ConverterService;

import java.math.BigDecimal;

public class ManualTester {

    public static void main(String[] args) {
        ConverterService converter = new ConverterService();
        System.out.println("--- Starting Length Conversion Tests ---");
        testConversion(converter, "1", LengthUnit.KILOMETER, LengthUnit.MILE, "0.621371");
        testConversion(converter, "1", LengthUnit.FOOT, LengthUnit.CENTIMETER, "30.48");
        testConversion(converter, "10", LengthUnit.METER, LengthUnit.INCH, "393.700787");
        testConversion(converter, "5280", LengthUnit.FOOT, LengthUnit.MILE, "1.0");
        testConversion(converter, "1", LengthUnit.INCH, LengthUnit.MILLIMETER, "25.4");
        testConversion(converter, "123.45", LengthUnit.METER, LengthUnit.METER, "123.45");
        testConversion(converter, "10000", LengthUnit.MILLIMETER, LengthUnit.YARD, "10.936132");
        testConversion(converter, "1", LengthUnit.CENTIMETER, LengthUnit.MILE, "0.0000062137");
        System.out.println("\n--- Length Conversion Tests Complete ---");
    }

    private static void testConversion(ConverterService converter, String valueStr, Unit sourceUnit, Unit targetUnit,
            String expectedValuePrefix) {
        System.out.println("\nTesting: " + valueStr + " " + sourceUnit.getSymbol() + " -> " + targetUnit.getSymbol());
        try {
            Measurement input = new Measurement(new BigDecimal(valueStr), sourceUnit);
            Measurement result = converter.convert(input, targetUnit);
            System.out.println("  Input : " + input);
            System.out.println("  Result: " + result);
            System.out.println("  (Expected prefix: " + expectedValuePrefix + "...)");
        } catch (ConversionException e) {
            System.err.println("  ERROR: Conversion failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("  ERROR: An unexpected error occurred during conversion: " + e);
            e.printStackTrace();
        }
    }
}