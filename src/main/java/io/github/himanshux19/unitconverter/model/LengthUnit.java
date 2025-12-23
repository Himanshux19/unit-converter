package io.github.himanshux19.unitconverter.model;

public enum LengthUnit implements Unit {
    METER("Meter", "m"),
    KILOMETER("Kilometer", "km"),
    CENTIMETER("Centimeter", "cm"),
    MILLIMETER("Millimeter", "mm"),
    MILE("Mile", "mi"),
    YARD("Yard", "yd"),
    FOOT("Foot", "ft"),
    INCH("Inch", "in");

    private final String fullName;
    private final String symbol;

    private LengthUnit(String fullName, String symbol) {
        this.fullName = fullName;
        this.symbol = symbol;
    }

    @Override
    public String getName() {
        return this.fullName;
    }

    @Override
    public String getSymbol() {
        return this.getSymbol();
    }

    @Override
    public UnitType getUnitType() {
        return UnitType.LENGTH;
    }
}
