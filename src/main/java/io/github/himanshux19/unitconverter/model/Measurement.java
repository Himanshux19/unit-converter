package io.github.himanshux19.unitconverter.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Measurement {
    private final BigDecimal value;
    private final Unit unit;

    public Measurement(BigDecimal value, Unit unit) {
        this.value = Objects.requireNonNull(value, "Value cannot be null");
        this.unit = Objects.requireNonNull(unit, "Unit cannot be null");
    }

    public BigDecimal getValue() {
        return value;
    }

    public Unit getUnit() {
        return unit;
    }

    @Override
    public String toString() {
        return value.toPlainString() + " " + unit.getSymbol();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Measurement that = (Measurement) o;
        return value.compareTo(that.value) == 0 && Objects.equals(unit, that.unit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value.stripTrailingZeros(), unit);
    }
}