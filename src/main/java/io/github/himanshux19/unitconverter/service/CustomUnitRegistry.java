package io.github.himanshux19.unitconverter.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.github.himanshux19.unitconverter.model.CustomUnitDefinition;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.*;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CustomUnitRegistry {

    private final Map<UnitType, Set<CustomUnitDefinition>> customUnits;
    private final ObjectMapper objectMapper;
    private final String persistenceFilePath;

    public CustomUnitRegistry() {
        this.customUnits = new ConcurrentHashMap<>();
        for (UnitType type : UnitType.values()) {
            this.customUnits.put(type, Collections.synchronizedSet(new LinkedHashSet<>()));
        }

        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.persistenceFilePath = "custom_units.json";
    }

    public void addCustomUnit(CustomUnitDefinition definition) {
        Objects.requireNonNull(definition, "CustomUnitDefinition cannot be null.");
        if (definition.baseUnit() instanceof CustomUnitDefinition) {
            throw new IllegalArgumentException("Base unit cannot be another custom unit for persistence.");
        }

        Set<CustomUnitDefinition> unitsOfType = customUnits.computeIfAbsent(
                definition.getType(),
                k -> Collections.synchronizedSet(new LinkedHashSet<>()));

        boolean nameExists = unitsOfType.stream()
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(definition.getName()));

        if (nameExists) {
            throw new IllegalArgumentException(
                    "A custom unit named '" + definition.getName() +
                            "' already exists for type " + definition.getType());
        }

        if (unitsOfType.add(definition)) {
            System.out.println("Successfully added custom unit: " + definition);
            saveCustomUnitsToFile();
        } else {
            System.err.println(
                    "Warning: Custom unit might not have been added despite passing name check: " + definition);
        }
    }

    public boolean removeCustomUnit(String name, UnitType type) {
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(type, "Type cannot be null");

        Set<CustomUnitDefinition> unitsOfType = customUnits.get(type);
        if (unitsOfType == null)
            return false;

        Optional<CustomUnitDefinition> unitToRemove = unitsOfType.stream()
                .filter(def -> def.getName().equalsIgnoreCase(name) && def.getType() == type)
                .findFirst();

        if (unitToRemove.isPresent()) {
            boolean removed = unitsOfType.remove(unitToRemove.get());
            if (removed) {
                System.out.println("Removed custom unit: " + unitToRemove.get());
                saveCustomUnitsToFile();
                return true;
            } else {
                System.err.println("Error: Found unit " + name + " but failed to remove it from the set.");
                return false;
            }
        } else {
            return false;
        }
    }

    private void saveCustomUnitsToFile() {
        List<CustomUnitDefinition> allDefinitions = getAllCustomUnits();

        try {
            File file = new File(persistenceFilePath);
            System.out.println("Saving " + allDefinitions.size() + " custom units to: " + file.getAbsolutePath());
            objectMapper.writeValue(file, allDefinitions);
            System.out.println("Custom units saved successfully.");

        } catch (IOException e) {
            System.err.println("---------------------------------------------------------");
            System.err.println("Error: Could not save custom units to file: " + persistenceFilePath);
            System.err.println("Reason: " + e.getMessage());
            System.err.println("Custom units added/removed in this session might be lost on exit.");
            System.err.println("---------------------------------------------------------");
        }
    }

    public List<CustomUnitDefinition> getCustomUnits(UnitType type) {
        Set<CustomUnitDefinition> units = customUnits.getOrDefault(type, Collections.emptySet());
        return Collections.unmodifiableList(new ArrayList<>(units));
    }

    public List<CustomUnitDefinition> getAllCustomUnits() {
        return customUnits.values().stream()
                .flatMap(Set::stream)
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
                return Stream.of(LengthUnit.values());
            case WEIGHT:
                return Stream.of(WeightUnit.values());
            case TEMPERATURE:
                return Stream.of(TemperatureUnit.values());
            case CURRENCY:
                return Stream.of(CurrencyUnit.values()); // Or however you list standard currencies
            default:
                return Stream.empty();
        }
    }
}