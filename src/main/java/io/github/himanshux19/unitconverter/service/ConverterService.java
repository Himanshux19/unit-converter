package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.exception.ConversionException;

public class ConverterService {

    public ConverterService() {
    }

    public Measurement convert(Measurement input, Unit targetUnit) throws ConversionException {

        if (targetUnit == null) {
            throw new IllegalArgumentException("Target unit cannot be null.");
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

        System.out.println("Warning: Actual conversion logic for " + sourceType + " not yet implemented!");
        return new Measurement(input.getValue(), targetUnit);
    }
}