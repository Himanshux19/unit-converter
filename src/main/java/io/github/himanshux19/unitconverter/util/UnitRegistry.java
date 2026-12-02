package io.github.himanshux19.unitconverter.util;

import io.github.himanshux19.unitconverter.model.*;
import java.util.*;

public final class UnitRegistry {

    private static final Map<UnitType, List<Unit>> UNITS_BY_TYPE;

    static {
        Map<UnitType, List<Unit>> modifiableMap = new EnumMap<>(UnitType.class);
        modifiableMap.put(UnitType.LENGTH, List.of(LengthUnit.values()));
        modifiableMap.put(UnitType.WEIGHT, List.of(WeightUnit.values()));
        modifiableMap.put(UnitType.TEMPERATURE, List.of(TemperatureUnit.values()));
        modifiableMap.put(UnitType.CURRENCY, List.of(CurrencyUnit.values()));
        UNITS_BY_TYPE = Collections.unmodifiableMap(modifiableMap);
    }

    private UnitRegistry() {
    }

    public static List<Unit> getUnitsByType(UnitType type) {
        return UNITS_BY_TYPE.getOrDefault(type, Collections.emptyList());
    }

    public static Set<UnitType> getAvailableTypes() {
        return UNITS_BY_TYPE.keySet();
    }
}