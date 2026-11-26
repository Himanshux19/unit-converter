package io.github.himanshux19.unitconverter.persistence;

import io.github.himanshux19.unitconverter.model.UnitType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Objects;

public record CustomUnitData(
        String name,
        UnitType type,
        BigDecimal factorToBase,
        String baseUnitSymbol,
        UnitType baseUnitType) {
    public CustomUnitData {
        Objects.requireNonNull(name, "Loaded name cannot be null");
        Objects.requireNonNull(type, "Loaded type cannot be null");
        Objects.requireNonNull(factorToBase, "Loaded factorToBase cannot be null");
        Objects.requireNonNull(baseUnitSymbol, "Loaded baseUnitSymbol cannot be null");
        Objects.requireNonNull(baseUnitType, "Loaded baseUnitType cannot be null");
    }
}