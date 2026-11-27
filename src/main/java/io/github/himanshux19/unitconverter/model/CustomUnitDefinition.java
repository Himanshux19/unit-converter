package io.github.himanshux19.unitconverter.model;

import java.math.BigDecimal;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CustomUnitDefinition(
        @JsonProperty("name") String name,
        @JsonProperty("type") UnitType type,
        @JsonProperty("baseUnit") Unit baseUnit,
        @JsonProperty("factorToBase") BigDecimal factorToBase) implements Unit {

    public CustomUnitDefinition {
        Objects.requireNonNull(name, "Custom unit name cannot be null");
        Objects.requireNonNull(type, "Custom unit type cannot be null");
        Objects.requireNonNull(baseUnit, "Custom unit baseUnit cannot be null");
        Objects.requireNonNull(factorToBase, "Custom unit factorToBase cannot be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Custom unit name cannot be blank.");
        }
        if (factorToBase.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Conversion factor must be positive.");
        }
        if (baseUnit.getType() != type) {
            throw new IllegalArgumentException("Base unit type (" + baseUnit.getType()
                    + ") must match the custom unit type (" + type + ").");
        }
        if (baseUnit instanceof CustomUnitDefinition) {
            throw new IllegalArgumentException("Base unit cannot be another custom unit for persistence.");
        }
    }

    public CustomUnitDefinition(String name2, UnitType type2, BigDecimal factorToBase2, Unit baseUnit2) {
        this(name2, type2, baseUnit2, factorToBase2);
    }

    @Override
    public String getSymbol() {
        return name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UnitType getType() {
        return type;
    }

    @Override
    public String toString() {
        return String.format("%s [Custom %s, 1 = %s %s]",
                name,
                type,
                factorToBase.stripTrailingZeros().toPlainString(),
                baseUnit.getSymbol());
    }

    @Override
    public UnitType getUnitType() {
        throw new UnsupportedOperationException("Unimplemented method 'getUnitType'");
    }
}