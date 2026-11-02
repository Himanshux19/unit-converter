package io.github.himanshux19.unitconverter.exception;

public class RateNotFoundException extends ConversionException {

    private final String missingCurrencyCode;
    private final String baseCurrencyCode;

    public RateNotFoundException(String missingCurrencyCode, String baseCurrencyCode) {
        super(String.format(
                "Exchange rate not found for currency code '%s' (relative to base '%s'). Check API coverage or currency code validity.",
                missingCurrencyCode, baseCurrencyCode));
        this.missingCurrencyCode = missingCurrencyCode;
        this.baseCurrencyCode = baseCurrencyCode;
    }

    public RateNotFoundException(String message, String missingCurrencyCode, String baseCurrencyCode) {
        super(message);
        this.missingCurrencyCode = missingCurrencyCode;
        this.baseCurrencyCode = baseCurrencyCode;
    }

    public String getMissingCurrencyCode() {
        return missingCurrencyCode;
    }

    public String getBaseCurrencyCode() {
        return baseCurrencyCode;
    }
}