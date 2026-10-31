package io.github.himanshux19.unitconverter.model;

import java.math.BigDecimal;

public enum LengthUnit implements Unit {
    METER("Meter", "m", "1.0"),
    KILOMETER("Kilometer", "km", "1000.0"),
    CENTIMETER("Centimeter", "cm", "0.01"),
    MILLIMETER("Millimeter", "mm", "0.001"),
    MILE("Mile", "mi", "1609.344"),
    YARD("Yard", "yd", ".9144"),
    FOOT("Foot", "ft", ".3048"),
    INCH("Inch", "in", "0.0254");

    private final String fullName;
    private final String symbol;
    private final BigDecimal factorToMeter;

    private LengthUnit(String fullName, String symbol, String factorString) {
        this.fullName = fullName;
        this.symbol = symbol;
        this.factorToMeter = new BigDecimal(factorString);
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
        return UnitType.LENGTH;
    }

    public BigDecimal getFactorToMeter() {
        return this.factorToMeter;
    }

    @Override
    public UnitType getType() {
        return UnitType.LENGTH;
    }
}
