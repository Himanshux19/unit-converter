package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.exception.ApiException;
import io.github.himanshux19.unitconverter.exception.ConversionException;
import io.github.himanshux19.unitconverter.exception.IncompatibleUnitsException;
import io.github.himanshux19.unitconverter.exception.RateNotFoundException;
import io.github.himanshux19.unitconverter.model.CurrencyUnit;
import io.github.himanshux19.unitconverter.model.CustomUnitDefinition;
import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.Measurement;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ConverterService General, Custom Unit, and Currency Tests")
class ConverterServiceTest {

    private static class StubCurrencyApiService extends CurrencyApiService {
        private final Map<String, BigDecimal> stubRates;
        private final RuntimeException exceptionToThrow;

        StubCurrencyApiService(Map<String, BigDecimal> stubRates) {
            super(null, "test-key");
            this.stubRates = stubRates;
            this.exceptionToThrow = null;
        }

        StubCurrencyApiService(RuntimeException exceptionToThrow) {
            super(null, "test-key");
            this.stubRates = null;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public Map<String, BigDecimal> fetchExchangeRates(String baseCurrency) throws ApiException {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return stubRates;
        }
    }

    @Test
    @DisplayName("Converting between incompatible unit types throws IncompatibleUnitsException")
    void testIncompatibleUnitsThrowsException() {
        ConverterService service = new ConverterService(new StubCurrencyApiService(Map.of()));
        Measurement input = new Measurement(BigDecimal.TEN, LengthUnit.METER);

        IncompatibleUnitsException ex = assertThrows(IncompatibleUnitsException.class,
                () -> service.convert(input, WeightUnit.KILOGRAM));
        assertEquals(UnitType.LENGTH, ex.getSourceType());
        assertEquals(UnitType.WEIGHT, ex.getTargetType());
    }

    @Test
    @DisplayName("Null input or null target unit throws ConversionException")
    void testNullArgumentsThrowConversionException() {
        ConverterService service = new ConverterService(new StubCurrencyApiService(Map.of()));
        Measurement input = new Measurement(BigDecimal.ONE, LengthUnit.METER);

        assertThrows(ConversionException.class, () -> service.convert(null, LengthUnit.FOOT));
        assertThrows(ConversionException.class, () -> service.convert(input, null));
    }

    @Test
    @DisplayName("Custom length unit converts accurately to and from standard units and other custom units")
    void testCustomLengthUnitConversion() throws ConversionException {
        ConverterService service = new ConverterService(new StubCurrencyApiService(Map.of()));
        CustomUnitDefinition furlong = new CustomUnitDefinition(
                "Furlong", UnitType.LENGTH, LengthUnit.METER, new BigDecimal("201.168"));
        CustomUnitDefinition chain = new CustomUnitDefinition(
                "Chain", UnitType.LENGTH, LengthUnit.METER, new BigDecimal("20.1168"));

        // 8 Furlongs = 1 Mile (1609.344 m)
        Measurement furlongsToMiles = service.convert(new Measurement(new BigDecimal("8"), furlong), LengthUnit.MILE);
        assertEquals(0, BigDecimal.ONE.compareTo(furlongsToMiles.getValue()));

        // 1 Mile = 8 Furlongs
        Measurement milesToFurlongs = service.convert(new Measurement(BigDecimal.ONE, LengthUnit.MILE), furlong);
        assertEquals(0, new BigDecimal("8").compareTo(milesToFurlongs.getValue()));

        // 1 Furlong = 10 Chains
        Measurement furlongToChains = service.convert(new Measurement(BigDecimal.ONE, furlong), chain);
        assertEquals(0, BigDecimal.TEN.compareTo(furlongToChains.getValue()));
    }

    @Test
    @DisplayName("Custom weight unit with non-kilogram base converts accurately")
    void testCustomWeightUnitWithPoundBase() throws ConversionException {
        ConverterService service = new ConverterService(new StubCurrencyApiService(Map.of()));
        CustomUnitDefinition stone = new CustomUnitDefinition(
                "Stone", UnitType.WEIGHT, WeightUnit.POUND, new BigDecimal("14"));

        Measurement result = service.convert(new Measurement(new BigDecimal("2"), stone), WeightUnit.KILOGRAM);
        BigDecimal expected = new BigDecimal("28").multiply(new BigDecimal("0.45359237"));
        assertEquals(0, expected.setScale(8, RoundingMode.HALF_UP)
                .compareTo(result.getValue().setScale(8, RoundingMode.HALF_UP)));
    }

    @Test
    @DisplayName("Currency conversion computes cross rates via USD base")
    void testCurrencyCrossRateConversion() throws ConversionException {
        ConverterService service = new ConverterService(new StubCurrencyApiService(Map.of(
                "USD", BigDecimal.ONE,
                "EUR", new BigDecimal("0.90"),
                "JPY", new BigDecimal("150.0")
        )));

        // 90 EUR -> 15000 JPY
        Measurement result = service.convert(new Measurement(new BigDecimal("90"), CurrencyUnit.EUR), CurrencyUnit.JPY);
        assertEquals(CurrencyUnit.JPY, result.getUnit());
        assertEquals(0, new BigDecimal("15000").compareTo(result.getValue()));
    }

    @Test
    @DisplayName("Custom currency unit converts via its base CurrencyUnit")
    void testCustomCurrencyUnitConversion() throws ConversionException {
        ConverterService service = new ConverterService(new StubCurrencyApiService(Map.of(
                "USD", BigDecimal.ONE,
                "EUR", new BigDecimal("0.80")
        )));
        CustomUnitDefinition halfDollar = new CustomUnitDefinition(
                "HalfDollar", UnitType.CURRENCY, CurrencyUnit.USD, new BigDecimal("0.5"));

        Measurement result = service.convert(new Measurement(new BigDecimal("10"), halfDollar), CurrencyUnit.EUR);
        assertEquals(0, new BigDecimal("4").compareTo(result.getValue()));
    }

    @Test
    @DisplayName("Missing currency rate throws RateNotFoundException")
    void testMissingCurrencyRateThrowsRateNotFoundException() {
        ConverterService service = new ConverterService(new StubCurrencyApiService(Map.of(
                "USD", BigDecimal.ONE
        )));

        RateNotFoundException ex = assertThrows(RateNotFoundException.class,
                () -> service.convert(new Measurement(BigDecimal.TEN, CurrencyUnit.USD), CurrencyUnit.EUR));
        assertEquals("EUR", ex.getMissingCurrencyCode());
        assertEquals("USD", ex.getBaseCurrencyCode());
    }

    @Test
    @DisplayName("API failure wraps ApiException in ConversionException")
    void testApiFailureThrowsConversionException() {
        ConverterService service = new ConverterService(
                new StubCurrencyApiService(new ApiException("Service unavailable")));

        ConversionException ex = assertThrows(ConversionException.class,
                () -> service.convert(new Measurement(BigDecimal.TEN, CurrencyUnit.USD), CurrencyUnit.EUR));
        assertTrue(ex.getMessage().contains("Service unavailable"));
    }

    @Test
    @DisplayName("Temperature conversion rejects custom temperature unit")
    void testCustomTemperatureUnitRejected() {
        ConverterService service = new ConverterService(new StubCurrencyApiService(Map.of()));
        Unit customTemp = new CustomUnitDefinition(
                "DoubleC", UnitType.TEMPERATURE, TemperatureUnit.CELSIUS, new BigDecimal("2"));

        assertThrows(ConversionException.class,
                () -> service.convert(new Measurement(BigDecimal.TEN, customTemp), TemperatureUnit.KELVIN));
    }
}
