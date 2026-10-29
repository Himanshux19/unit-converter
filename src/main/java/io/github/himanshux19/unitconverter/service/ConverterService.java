package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;
import io.github.himanshux19.unitconverter.exception.ApiException;
import io.github.himanshux19.unitconverter.exception.ConversionException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Map;

public class ConverterService {
    private final CurrencyApiService currencyApiService;

    private static final MathContext DEFAULT_MATH_CONTEXT = MathContext.DECIMAL64;
    private static final BigDecimal KELVIN_OFFSET_FROM_CELSIUS = new BigDecimal("273.15");
    private static final BigDecimal FAHRENHEIT_OFFSET = new BigDecimal("32");
    private static final BigDecimal FIVE = new BigDecimal("5");
    private static final BigDecimal NINE = new BigDecimal("9");

    private static final RoundingMode CURRENCY_ROUNDING_MODE = null;
    private static final String DEFAULT_API_BASE_CURRENCY = null;
    private static final int CURRENCY_CALCULATION_PRECISION = 0;
    private static final int CURRENCY_RESULT_PRECISION = 0;

    public ConverterService() {
        this.currencyApiService = new CurrencyApiService();
    }

    public Measurement convert(Measurement input, Unit targetUnit) throws ConversionException {
        Unit sourceUnit = input.getUnit();
        BigDecimal inputValue = input.getValue();
        if (inputValue == null) {
            throw new ConversionException("Input value cannot be null.");
        }
        if (input == null || targetUnit == null) {
            throw new ConversionException("Input measurement and target unit cannot be null.");
        }
        UnitType sourceType = sourceUnit.getUnitType();
        UnitType targetType = targetUnit.getUnitType();

        if (sourceType != targetType) {
            throw new ConversionException("Cannot convert between different unit types: "
                    + sourceType + " to " + targetType);
        }

        if (sourceUnit.equals(targetUnit)) {
            return input;
        }

        if (sourceUnit.getUnitType() == UnitType.CURRENCY && targetUnit.getUnitType() == UnitType.CURRENCY) {
            try {
                System.out.println("Handling currency conversion...");
                return handleCurrencyConversion(input, targetUnit);
            } catch (ApiException e) {
                System.err.println("Currency API exception occurred: " + e.getMessage());
                throw new ConversionException("Currency conversion failed due to API error: " + e.getMessage(), e);
            } catch (Exception e) {
                System.err.println("Unexpected error during currency conversion: " + e.getMessage());
                throw new ConversionException("An unexpected error occurred during currency conversion.", e);
            }
        }

        if (sourceUnit.getUnitType() != targetUnit.getUnitType()) {
            throw new ConversionException("Incompatible unit types: Cannot convert "
                    + sourceUnit.getUnitType() + " to " + targetUnit.getUnitType());
        }

        if (sourceUnit.equals(targetUnit)) {
            return input;
        }

        System.out.println("Handling non-currency conversion for type: " + sourceUnit.getUnitType());
        try {
            switch (sourceUnit.getUnitType()) {
                case LENGTH:
                case WEIGHT:
                    BigDecimal valueInBase = convertToBaseUnit(input);
                    BigDecimal resultValue = convertFromBaseUnit(valueInBase, targetUnit);
                    return new Measurement(resultValue.setScale(6, CURRENCY_ROUNDING_MODE), targetUnit);
                case TEMPERATURE:
                    BigDecimal kelvinValue = convertToKelvin(input);
                    BigDecimal tempResultValue = convertFromKelvin(kelvinValue, targetUnit);
                    return new Measurement(tempResultValue.setScale(2, CURRENCY_ROUNDING_MODE), targetUnit);
                default:
                    throw new ConversionException("Unsupported unit type for conversion: " + sourceUnit.getUnitType());
            }
        } catch (UnsupportedOperationException e) {
            System.err.println("Conversion logic for " + sourceUnit.getUnitType() + " not implemented yet.");
            throw new ConversionException("Conversion for " + sourceUnit.getUnitType() + " is not yet supported.", e);
        } catch (Exception e) {
            System.err
                    .println("Unexpected error during " + sourceUnit.getUnitType() + " conversion: " + e.getMessage());
            throw new ConversionException(
                    "An unexpected error occurred during " + sourceUnit.getUnitType() + " conversion.", e);
        }
    }

    private BigDecimal convertFromKelvin(BigDecimal kelvinValue, Unit targetUnit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'convertFromKelvin'");
    }

    private BigDecimal convertToKelvin(Measurement input) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'convertToKelvin'");
    }

    private Measurement handleCurrencyConversion(Measurement input, Unit targetUnit) throws ConversionException {
        Unit sourceUnit = input.getUnit();
        BigDecimal inputValue = input.getValue();
        String sourceCode = sourceUnit.getSymbol();
        String targetCode = targetUnit.getSymbol();
        if (sourceCode == null || sourceCode.isBlank() || targetCode == null || targetCode.isBlank()) {
            throw new ConversionException("Currency units must provide valid ISO codes via getSymbol().");
        }
        sourceCode = sourceCode.toUpperCase();
        targetCode = targetCode.toUpperCase();
        if (sourceCode.equals(targetCode)) {
            System.out.println("Source and target currency are the same (" + sourceCode + "). No conversion needed.");
            return input;
        }
        System.out.println("Fetching exchange rates from API relative to base: " + DEFAULT_API_BASE_CURRENCY);
        Map<String, BigDecimal> rates = currencyApiService.fetchExchangeRates(DEFAULT_API_BASE_CURRENCY);
        BigDecimal sourceRate = rates.get(sourceCode);
        BigDecimal targetRate = rates.get(targetCode);
        if (sourceRate == null) {
            throw new ConversionException("Exchange rate not available for source currency: " + sourceCode +
                    " (relative to " + DEFAULT_API_BASE_CURRENCY + "). Check API provider coverage.");
        }
        if (targetRate == null) {
            throw new ConversionException("Exchange rate not available for target currency: " + targetCode +
                    " (relative to " + DEFAULT_API_BASE_CURRENCY + "). Check API provider coverage.");
        }
        if (sourceRate.compareTo(BigDecimal.ZERO) == 0) {
            throw new ConversionException(
                    "Source currency rate (" + sourceCode + ") is zero, cannot perform division.");
        }

        System.out.printf("Rates obtained: 1 %s = %s %s | 1 %s = %s %s%n",
                DEFAULT_API_BASE_CURRENCY, sourceRate.toPlainString(), sourceCode,
                DEFAULT_API_BASE_CURRENCY, targetRate.toPlainString(), targetCode);
        MathContext mc = new MathContext(CURRENCY_CALCULATION_PRECISION, CURRENCY_ROUNDING_MODE);
        BigDecimal conversionFactor = targetRate.divide(sourceRate, mc);
        BigDecimal outputValue = inputValue.multiply(conversionFactor, mc);
        outputValue = outputValue.setScale(CURRENCY_RESULT_PRECISION, CURRENCY_ROUNDING_MODE);
        System.out.printf("Calculation: %s %s * (%s / %s) = %s %s%n",
                inputValue.toPlainString(), sourceCode,
                targetRate.toPlainString(), sourceRate.toPlainString(),
                outputValue.toPlainString(), targetCode);
        return new Measurement(outputValue, targetUnit);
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