package io.github.himanshux19.unitconverter.exception;

import io.github.himanshux19.unitconverter.model.UnitType;

public class IncompatibleUnitsException extends ConversionException {

    private final UnitType sourceType;
    private final UnitType targetType;

    public IncompatibleUnitsException(UnitType sourceType, UnitType targetType) {
        super(String.format("Incompatible unit types: Cannot convert from %s to %s.",
                sourceType, targetType));
        this.sourceType = sourceType;
        this.targetType = targetType;
    }

    public IncompatibleUnitsException(String message, UnitType sourceType, UnitType targetType) {
        super(message);
        this.sourceType = sourceType;
        this.targetType = targetType;
    }

    public UnitType getSourceType() {
        return sourceType;
    }

    public UnitType getTargetType() {
        return targetType;
    }
}