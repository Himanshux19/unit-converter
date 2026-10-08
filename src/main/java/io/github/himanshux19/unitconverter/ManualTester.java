package io.github.himanshux19.unitconverter;

import io.github.himanshux19.unitconverter.exception.ConversionException;
import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.service.ConverterService;
import io.github.himanshux19.unitconverter.model.WeightUnit;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;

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

        System.out.println("\n--- Starting Weight Conversion Tests ---");
        testConversion(converter, "1", WeightUnit.KILOGRAM, WeightUnit.POUND, "2.20462");
        testConversion(converter, "1", WeightUnit.OUNCE, WeightUnit.GRAM, "28.3495");
        testConversion(converter, "1000", WeightUnit.GRAM, WeightUnit.KILOGRAM, "1.0");
        testConversion(converter, "5", WeightUnit.POUND, WeightUnit.KILOGRAM, "2.26796");
        testConversion(converter, "0.05", WeightUnit.KILOGRAM, WeightUnit.MILLIGRAM, "50000");
        testConversion(converter, "10000", WeightUnit.MILLIGRAM, WeightUnit.OUNCE, "0.352739");
        testConversion(converter, "150.5", WeightUnit.POUND, WeightUnit.POUND, "150.5");
        System.out.println("\n--- Weight Conversion Tests Complete ---");

        System.out.println("\n--- Starting Temperature Conversion Tests ---");
        testConversion(converter, "0", TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT, "32");
        testConversion(converter, "100", TemperatureUnit.CELSIUS, TemperatureUnit.KELVIN, "373.15");
        testConversion(converter, "32", TemperatureUnit.FAHRENHEIT, TemperatureUnit.CELSIUS, "0");
        testConversion(converter, "98.6", TemperatureUnit.FAHRENHEIT, TemperatureUnit.CELSIUS, "37");
        testConversion(converter, "212", TemperatureUnit.FAHRENHEIT, TemperatureUnit.KELVIN, "373.15");
        testConversion(converter, "0", TemperatureUnit.KELVIN, TemperatureUnit.CELSIUS, "-273.15");
        testConversion(converter, "0", TemperatureUnit.KELVIN, TemperatureUnit.FAHRENHEIT, "-459.67");
        testConversion(converter, "20", TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT, "68");
        testConversion(converter, "68", TemperatureUnit.FAHRENHEIT, TemperatureUnit.KELVIN, "293.15");
        testConversion(converter, "300", TemperatureUnit.KELVIN, TemperatureUnit.KELVIN, "300");
        testConversion(converter, "-40", TemperatureUnit.CELSIUS, TemperatureUnit.FAHRENHEIT, "-40");
        System.out.println("\n--- Temperature Conversion Tests Complete ---");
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