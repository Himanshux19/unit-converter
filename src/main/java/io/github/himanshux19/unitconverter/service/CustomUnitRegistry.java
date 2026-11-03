package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.model.CustomUnitDefinition;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CustomUnitRegistry {

    private final Map<UnitType, Set<CustomUnitDefinition>> customUnits;

    public CustomUnitRegistry() {
        this.customUnits = new ConcurrentHashMap<>();
        for (UnitType type : UnitType.values()) {
            this.customUnits.put(type, Collections.synchronizedSet(new LinkedHashSet<>())); // Preserve insertion order
        }
    }

    public void addCustomUnit(CustomUnitDefinition definition) {
        Objects.requireNonNull(definition, "CustomUnitDefinition cannot be null.");
        Set<CustomUnitDefinition> unitsOfType = customUnits.get(definition.getType());
        if (unitsOfType == null) {
            unitsOfType = Collections.synchronizedSet(new LinkedHashSet<>());
            customUnits.put(definition.getType(), unitsOfType);
            System.err.println("Warning: Initialized custom unit set lazily for type: " + definition.getType());
        }

        boolean added = unitsOfType.add(definition);
        if (!added) {
            boolean nameExists = unitsOfType.stream()
                    .anyMatch(existing -> existing.getName().equalsIgnoreCase(definition.getName())
                            && existing.getType() == definition.getType());
            if (nameExists) {
                throw new IllegalArgumentException(
                        "A custom unit named '" + definition.getName() +
                                "' already exists for type " + definition.getType());
            }
        }
        System.out.println("Successfully added custom unit: " + definition);
    }

    public List<CustomUnitDefinition> getCustomUnits(UnitType type) {
        // Return an immutable view to prevent external modification
        Set<CustomUnitDefinition> units = customUnits.getOrDefault(type, Collections.emptySet());
        return Collections.unmodifiableList(new ArrayList<>(units)); // Return List interface
    }

    public List<CustomUnitDefinition> getAllCustomUnits() {
        return customUnits.values().stream()
                .flatMap(Set::stream) // Flatten the stream of sets into a stream of definitions
                .collect(Collectors.toUnmodifiableList());
    }

    public Optional<CustomUnitDefinition> findCustomUnit(String name, UnitType type) {
        return customUnits.getOrDefault(type, Collections.emptySet())
                .stream()
                .filter(def -> def.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Unit> getAllUnitsByType(UnitType type) {
        Stream<Unit> standardUnitsStream = getStandardUnitsStream(type);
        Stream<CustomUnitDefinition> customUnitsStream = getCustomUnits(type).stream();
        return Stream.concat(standardUnitsStream, customUnitsStream)
                .collect(Collectors.toUnmodifiableList());
    }

    private Stream<Unit> getStandardUnitsStream(UnitType type) {
        switch (type) {
            case LENGTH:
                return Stream.of(io.github.himanshux19.unitconverter.model.LengthUnit.values()); // Assuming LengthUnit
                                                                                                 // exists
            case WEIGHT:
                return Stream.of(io.github.himanshux19.unitconverter.model.WeightUnit.values()); // Assuming WeightUnit
                                                                                                 // exists
            case TEMPERATURE:
                return Stream.of(io.github.himanshux19.unitconverter.model.TemperatureUnit.values()); // Assuming
                                                                                                      // TemperatureUnit
                                                                                                      // exists
            case CURRENCY:
                return Stream.of(io.github.himanshux19.unitconverter.model.CurrencyUnit.values()); // Assuming
                                                                                                   // CurrencyUnit
                                                                                                   // exists
            default:
                return Stream.empty();
        }
    }
}