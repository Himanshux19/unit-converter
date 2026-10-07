package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;
import io.github.himanshux19.unitconverter.exception.ConversionException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class ConverterService {

    private static final MathContext DEFAULT_MATH_CONTEXT = MathContext.DECIMAL64;

    private static final BigDecimal KELVIN_OFFSET_FROM_CELSIUS = new BigDecimal("273.15");
    private static final BigDecimal FAHRENHEIT_OFFSET = new BigDecimal("32");
    private static final BigDecimal FIVE = new BigDecimal("5");
    private static final BigDecimal NINE = new BigDecimal("9");

    public ConverterService() {
    }

    public Measurement convert(Measurement input, Unit targetUnit) throws ConversionException {
        if (input == null) {
            throw new NullPointerException("Input measurement cannot be null.");
        }
        if (targetUnit == null) {
            throw new NullPointerException("Target unit cannot be null.");
        }

        Unit sourceUnit = input.getUnit();
        UnitType sourceType = sourceUnit.getUnitType();
        UnitType targetType = targetUnit.getUnitType();

        if (sourceType != targetType) {
            throw new ConversionException("Cannot convert between different unit types: "
                    + sourceType + " to " + targetType);
        }

        if (sourceUnit.equals(targetUnit)) {
            return input;
        }

        BigDecimal valueInBaseUnit = convertToBaseUnit(input);
        System.out.println("Warning: 'convertFromBaseUnit' logic not yet implemented!");
        BigDecimal finalValue = convertFromBaseUnit(valueInBaseUnit, targetUnit);
        return new Measurement(finalValue, targetUnit);
    }

    private BigDecimal convertToBaseUnit(Measurement measurement) throws ConversionException {
        Unit sourceUnit = measurement.getUnit();
        BigDecimal value = measurement.getValue();
        UnitType sourceType = sourceUnit.getUnitType();

        switch (sourceType) {
            case LENGTH:
                LengthUnit lengthUnit = (LengthUnit) sourceUnit;
                return value.multiply(lengthUnit.getFactorToMeter());
            case WEIGHT:
                WeightUnit weightUnit = (WeightUnit) sourceUnit;
                return value.multiply(weightUnit.getFactorToKilogram());
            case TEMPERATURE:
                TemperatureUnit tempUnit = (TemperatureUnit) sourceUnit;
                switch (tempUnit) {
                    case CELSIUS:
                        return value.add(KELVIN_OFFSET_FROM_CELSIUS);
                    case FAHRENHEIT:
                        BigDecimal tempValue = value.subtract(FAHRENHEIT_OFFSET);
                        tempValue = tempValue.multiply(FIVE);
                        tempValue = tempValue.divide(NINE, DEFAULT_MATH_CONTEXT);
                        return tempValue.add(KELVIN_OFFSET_FROM_CELSIUS);
                    case KELVIN:
                        return value;
                    default:
                        throw new ConversionException("Unknown temperature unit encountered: " + tempUnit);
                }
            case CURRENCY:
                throw new ConversionException("Cannot convert Currency to a fixed base unit using this method.");
            default:
                throw new ConversionException("Unsupported unit type for base conversion: " + sourceType);
        }
    }

    private BigDecimal convertFromBaseUnit(BigDecimal valueInBase, Unit targetUnit) throws ConversionException {
        UnitType targetType = targetUnit.getUnitType();

        switch (targetType) {
            case LENGTH:
                LengthUnit targetLengthUnit = (LengthUnit) targetUnit;
                return valueInBase.divide(targetLengthUnit.getFactorToMeter(), DEFAULT_MATH_CONTEXT);
            case WEIGHT:
                WeightUnit targetWeightUnit = (WeightUnit) targetUnit;
                BigDecimal factorToKilogram = targetWeightUnit.getFactorToKilogram();
                return valueInBase.divide(factorToKilogram, DEFAULT_MATH_CONTEXT);
            case TEMPERATURE:
                TemperatureUnit targetTempUnit = (TemperatureUnit) targetUnit;
                switch (targetTempUnit) {
                    case CELSIUS:
                        return valueInBase.subtract(KELVIN_OFFSET_FROM_CELSIUS);
                    case FAHRENHEIT:
                        BigDecimal tempValue = valueInBase.subtract(KELVIN_OFFSET_FROM_CELSIUS);
                        tempValue = tempValue.multiply(NINE);
                        tempValue = tempValue.divide(FIVE, DEFAULT_MATH_CONTEXT);
                        return tempValue.add(FAHRENHEIT_OFFSET);
                    case KELVIN:
                        return valueInBase;
                    default:
                        throw new ConversionException("Unknown target temperature unit encountered: " + targetTempUnit);
                }
            case CURRENCY:
                throw new ConversionException("Cannot convert Currency from a fixed base unit using this method.");
            default:
                throw new ConversionException("Unsupported unit type for conversion from base: " + targetType);
        }
    }
}