package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;
import io.github.himanshux19.unitconverter.exception.ConversionException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class ConverterService {

    private static final MathContext DEFAULT_MATH_CONTEXT = MathContext.DECIMAL64;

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
                System.out.println("DEBUG: Reached convertToBaseUnit for TEMPERATURE (Not Implemented)");
                throw new UnsupportedOperationException("Temperature conversion to base unit not yet implemented.");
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
                throw new UnsupportedOperationException("Temperature conversion from base unit not yet implemented.");
            case CURRENCY:
                throw new ConversionException("Cannot convert Currency from a fixed base unit using this method.");
            default:
                throw new ConversionException("Unsupported unit type for conversion from base: " + targetType);
        }
    }
}