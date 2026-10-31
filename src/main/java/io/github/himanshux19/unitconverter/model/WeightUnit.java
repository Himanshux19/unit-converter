package io.github.himanshux19.unitconverter.model;

import java.math.BigDecimal;

public enum WeightUnit implements Unit {

    KILOGRAM("Kilogram", "kg", "1.0"),
    GRAM("Gram", "g", "0.001"),
    MILLIGRAM("Milligram", "mg", "0.000001"),
    POUND("Pound", "lb", "0.45359237"),
    OUNCE("Ounce", "oz", "0.028349523125");

    private final String fullName;
    private final String symbol;
    private final BigDecimal factorToKilogram;

    private WeightUnit(String fullName, String symbol, String factorString) {
        this.fullName = fullName;
        this.symbol = symbol;
        this.factorToKilogram = new BigDecimal(factorString);
    }

    @Override
    public String getName() {
        return this.fullName;
    }

    @Override
    public String getSymbol() {
        return this.symbol;
    }

    @Override
    public UnitType getUnitType() {
        return UnitType.WEIGHT;
    }

    public BigDecimal getFactorToKilogram() {
        return this.factorToKilogram;
    }

    @Override
    public UnitType getType() {
        return UnitType.WEIGHT;
    }

}