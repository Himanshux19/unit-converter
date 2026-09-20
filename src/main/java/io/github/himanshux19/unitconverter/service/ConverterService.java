package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.exception.ConversionException;

public class ConverterService {

    public ConverterService() {
    }

    public Measurement convert(Measurement input, Unit targetUnit) throws ConversionException {
        System.out.println("Warning: Conversion logic not yet implemented!");
        if (input != null && targetUnit != null) {
            return new Measurement(input.getValue(), targetUnit);
        }
        throw new UnsupportedOperationException("Conversion logic needs implementation, or inputs were null.");
    }
}