package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.exception.ApiException;
import io.github.himanshux19.unitconverter.exception.ConversionException;
import io.github.himanshux19.unitconverter.exception.IncompatibleUnitsException;
import io.github.himanshux19.unitconverter.exception.RateNotFoundException;
import io.github.himanshux19.unitconverter.model.CustomUnitDefinition;
import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;

public class ConverterService {
    private final CurrencyApiService currencyApiService;

    private static final MathContext DEFAULT_MATH_CONTEXT = MathContext.DECIMAL64;
    private static final BigDecimal KELVIN_OFFSET_FROM_CELSIUS = new BigDecimal("273.15");
    private static final BigDecimal FAHRENHEIT_OFFSET = new BigDecimal("32");
    private static final BigDecimal FIVE = new BigDecimal("5");
    private static final BigDecimal NINE = new BigDecimal("9");

    private static final RoundingMode CURRENCY_ROUNDING_MODE = RoundingMode.HALF_UP;
    private static final String DEFAULT_API_BASE_CURRENCY = "USD";
    private static final int CURRENCY_CALCULATION_PRECISION = 16;
    private static final int CURRENCY_RESULT_PRECISION = 4;

    public ConverterService() {
        this(new CurrencyApiService());
    }

    public ConverterService(CurrencyApiService currencyApiService) {
        this.currencyApiService = Objects.requireNonNull(currencyApiService, "CurrencyApiService cannot be null.");
    }

    public Measurement convert(Measurement input, Unit targetUnit) throws ConversionException {
        if (input == null || targetUnit == null) {
            throw new ConversionException("Input measurement and target unit cannot be null.");
        }
        Unit sourceUnit = input.getUnit();
        BigDecimal inputValue = input.getValue();
        if (sourceUnit == null || inputValue == null) {
            throw new ConversionException("Input measurement unit and value cannot be null.");
        }

        UnitType sourceType = sourceUnit.getUnitType();
        UnitType targetType = targetUnit.getUnitType();
        if (sourceType == null || targetType == null) {
            throw new ConversionException("Unit types cannot be null.");
        }

        if (sourceType != targetType) {
            throw new IncompatibleUnitsException(sourceType, targetType);
        }

        if (sourceUnit.equals(targetUnit)) {
            return input;
        }

        if (sourceType == UnitType.TEMPERATURE
                && (sourceUnit instanceof CustomUnitDefinition || targetUnit instanceof CustomUnitDefinition)) {
            throw new ConversionException("Custom units are not supported for TEMPERATURE conversions.");
        }

        // Unwrap custom units into their standard base unit, then scale back if target is custom.
        BigDecimal effectiveValue = inputValue;
        Unit effectiveSource = sourceUnit;
        if (sourceUnit instanceof CustomUnitDefinition customSource) {
            effectiveValue = inputValue.multiply(customSource.factorToBase(), DEFAULT_MATH_CONTEXT);
            effectiveSource = customSource.baseUnit();
        }

        Unit effectiveTarget = targetUnit;
        CustomUnitDefinition customTarget = null;
        if (targetUnit instanceof CustomUnitDefinition ct) {
            customTarget = ct;
            effectiveTarget = ct.baseUnit();
        }

        Measurement intermediateResult;
        if (sourceType == UnitType.CURRENCY) {
            try {
                intermediateResult = handleCurrencyConversion(new Measurement(effectiveValue, effectiveSource),
                        effectiveTarget);
            } catch (ConversionException e) {
                throw e;
            } catch (ApiException e) {
                throw new ConversionException("Currency conversion failed due to API error: " + e.getMessage(), e);
            } catch (Exception e) {
                throw new ConversionException("An unexpected error occurred during currency conversion.", e);
            }
        } else {
            try {
                BigDecimal resultValue;
                if (effectiveSource.equals(effectiveTarget)) {
                    resultValue = effectiveValue;
                } else {
                    BigDecimal valueInBase = convertToBaseUnit(new Measurement(effectiveValue, effectiveSource));
                    resultValue = convertFromBaseUnit(valueInBase, effectiveTarget);
                }
                intermediateResult = new Measurement(resultValue, effectiveTarget);
            } catch (ConversionException e) {
                throw e;
            } catch (Exception e) {
                throw new ConversionException(
                        "An unexpected error occurred during " + sourceType + " conversion.", e);
            }
        }

        BigDecimal finalValue = intermediateResult.getValue();
        if (customTarget != null) {
            if (sourceType == UnitType.CURRENCY) {
                MathContext mc = new MathContext(CURRENCY_CALCULATION_PRECISION, CURRENCY_ROUNDING_MODE);
                finalValue = finalValue.divide(customTarget.factorToBase(), mc)
                        .setScale(CURRENCY_RESULT_PRECISION, CURRENCY_ROUNDING_MODE);
            } else {
                finalValue = finalValue.divide(customTarget.factorToBase(), DEFAULT_MATH_CONTEXT);
            }
        }

        return new Measurement(normalizeValue(finalValue), targetUnit);
    }

    private BigDecimal normalizeValue(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return value.stripTrailingZeros();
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
            return new Measurement(
                    normalizeValue(inputValue.setScale(CURRENCY_RESULT_PRECISION, CURRENCY_ROUNDING_MODE)),
                    targetUnit);
        }

        Map<String, BigDecimal> rates = currencyApiService.fetchExchangeRates(DEFAULT_API_BASE_CURRENCY);
        if (rates == null || rates.isEmpty()) {
            throw new ConversionException("Exchange rates could not be retrieved from the API provider.");
        }

        BigDecimal sourceRate = rates.get(sourceCode);
        if (sourceRate == null && sourceCode.equals(DEFAULT_API_BASE_CURRENCY)) {
            sourceRate = BigDecimal.ONE;
        }
        if (sourceRate == null) {
            throw new RateNotFoundException(sourceCode, DEFAULT_API_BASE_CURRENCY);
        }

        BigDecimal targetRate = rates.get(targetCode);
        if (targetRate == null && targetCode.equals(DEFAULT_API_BASE_CURRENCY)) {
            targetRate = BigDecimal.ONE;
        }
        if (targetRate == null) {
            throw new RateNotFoundException(targetCode, DEFAULT_API_BASE_CURRENCY);
        }

        if (sourceRate.compareTo(BigDecimal.ZERO) == 0) {
            throw new ConversionException(
                    "Source currency rate (" + sourceCode + ") is zero, cannot perform division.");
        }

        MathContext mc = new MathContext(CURRENCY_CALCULATION_PRECISION, CURRENCY_ROUNDING_MODE);
        BigDecimal conversionFactor = targetRate.divide(sourceRate, mc);
        BigDecimal outputValue = inputValue.multiply(conversionFactor, mc)
                .setScale(CURRENCY_RESULT_PRECISION, CURRENCY_ROUNDING_MODE);
        return new Measurement(normalizeValue(outputValue), targetUnit);
    }

    private BigDecimal convertToBaseUnit(Measurement measurement) throws ConversionException {
        Unit sourceUnit = measurement.getUnit();
        BigDecimal value = measurement.getValue();
        UnitType sourceType = sourceUnit.getUnitType();

        switch (sourceType) {
            case LENGTH:
                if (!(sourceUnit instanceof LengthUnit lengthUnit)) {
                    throw new ConversionException("Unsupported length unit: " + sourceUnit.getName());
                }
                return value.multiply(lengthUnit.getFactorToMeter());
            case WEIGHT:
                if (!(sourceUnit instanceof WeightUnit weightUnit)) {
                    throw new ConversionException("Unsupported weight unit: " + sourceUnit.getName());
                }
                return value.multiply(weightUnit.getFactorToKilogram());
            case TEMPERATURE:
                if (!(sourceUnit instanceof TemperatureUnit tempUnit)) {
                    throw new ConversionException("Unsupported temperature unit: " + sourceUnit.getName());
                }
                return switch (tempUnit) {
                    case CELSIUS -> value.add(KELVIN_OFFSET_FROM_CELSIUS);
                    case FAHRENHEIT -> value.subtract(FAHRENHEIT_OFFSET)
                            .multiply(FIVE)
                            .divide(NINE, DEFAULT_MATH_CONTEXT)
                            .add(KELVIN_OFFSET_FROM_CELSIUS);
                    case KELVIN -> value;
                };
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
                if (!(targetUnit instanceof LengthUnit targetLengthUnit)) {
                    throw new ConversionException("Unsupported target length unit: " + targetUnit.getName());
                }
                return valueInBase.divide(targetLengthUnit.getFactorToMeter(), DEFAULT_MATH_CONTEXT);
            case WEIGHT:
                if (!(targetUnit instanceof WeightUnit targetWeightUnit)) {
                    throw new ConversionException("Unsupported target weight unit: " + targetUnit.getName());
                }
                return valueInBase.divide(targetWeightUnit.getFactorToKilogram(), DEFAULT_MATH_CONTEXT);
            case TEMPERATURE:
                if (!(targetUnit instanceof TemperatureUnit targetTempUnit)) {
                    throw new ConversionException("Unsupported target temperature unit: " + targetUnit.getName());
                }
                return switch (targetTempUnit) {
                    case CELSIUS -> valueInBase.subtract(KELVIN_OFFSET_FROM_CELSIUS);
                    case FAHRENHEIT -> valueInBase.subtract(KELVIN_OFFSET_FROM_CELSIUS)
                            .multiply(NINE)
                            .divide(FIVE, DEFAULT_MATH_CONTEXT)
                            .add(FAHRENHEIT_OFFSET);
                    case KELVIN -> valueInBase;
                };
            case CURRENCY:
                throw new ConversionException("Cannot convert Currency from a fixed base unit using this method.");
            default:
                throw new ConversionException("Unsupported unit type for conversion from base: " + targetType);
        }
    }
}
