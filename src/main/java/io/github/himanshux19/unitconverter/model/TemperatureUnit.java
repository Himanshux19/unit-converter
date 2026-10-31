package io.github.himanshux19.unitconverter.model;

public enum TemperatureUnit implements Unit {

    CELSIUS("Celsius", "°C"),
    FAHRENHEIT("Fahrenheit", "°F"),
    KELVIN("Kelvin", "K");

    private final String fullName;
    private final String symbol;

    private TemperatureUnit(String fullName, String symbol) {
        this.fullName = fullName;
        this.symbol = symbol;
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
        return UnitType.TEMPERATURE;
    }

    @Override
    public String toString() {
        return fullName + " (" + symbol + ")";
    }

    @Override
    public UnitType getType() {
        return UnitType.TEMPERATURE;
    }
}