package io.github.himanshux19.unitconverter.model;

public enum CurrencyUnit implements Unit {

    USD("USD", "US Dollar"),
    EUR("EUR", "Euro"),
    GBP("GBP", "British Pound Sterling"),
    JPY("JPY", "Japanese Yen"),
    INR("INR", "Indian Rupee"),
    CAD("CAD", "Canadian Dollar"),
    AUD("AUD", "Australian Dollar"),
    CHF("CHF", "Swiss Franc"),
    CNY("CNY", "Chinese Yuan Renminbi");

    private final String isoCode;
    private final String displayName;

    CurrencyUnit(String isoCode, String displayName) {
        this.isoCode = isoCode;
        this.displayName = displayName;
    }

    @Override
    public String getSymbol() {
        return this.isoCode;
    }

    @Override
    public String getName() {
        return this.displayName;
    }

    @Override
    public UnitType getType() {
        return UnitType.CURRENCY;
    }

    @Override
    public String toString() {
        return this.displayName + " (" + this.isoCode + ")";
    }

    @Override
    public UnitType getUnitType() {
        return UnitType.CURRENCY;
    }
}