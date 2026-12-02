package io.github.himanshux19.unitconverter.service;

import io.github.himanshux19.unitconverter.model.CustomUnitDefinition;
import io.github.himanshux19.unitconverter.model.LengthUnit;
import io.github.himanshux19.unitconverter.model.TemperatureUnit;
import io.github.himanshux19.unitconverter.model.Unit;
import io.github.himanshux19.unitconverter.model.UnitType;
import io.github.himanshux19.unitconverter.model.WeightUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CustomUnitRegistry Persistence and Validation Tests")
class CustomUnitRegistryTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Added custom units persist to JSON and reload in a new registry instance")
    void testAddSaveAndReloadCustomUnits() {
        Path persistenceFile = tempDir.resolve("custom_units.json");
        CustomUnitRegistry registry = new CustomUnitRegistry(persistenceFile.toString());

        CustomUnitDefinition furlong = new CustomUnitDefinition(
                "Furlong", UnitType.LENGTH, LengthUnit.METER, new BigDecimal("201.168"));
        CustomUnitDefinition stone = new CustomUnitDefinition(
                "Stone", UnitType.WEIGHT, WeightUnit.POUND, new BigDecimal("14"));

        registry.addCustomUnit(furlong);
        registry.addCustomUnit(stone);

        CustomUnitRegistry reloaded = new CustomUnitRegistry(persistenceFile.toString());
        assertEquals(2, reloaded.getAllCustomUnits().size());

        CustomUnitDefinition loadedFurlong = reloaded.findCustomUnit("furlong", UnitType.LENGTH).orElseThrow();
        assertEquals("Furlong", loadedFurlong.getName());
        assertEquals(LengthUnit.METER, loadedFurlong.baseUnit());
        assertEquals(0, new BigDecimal("201.168").compareTo(loadedFurlong.factorToBase()));

        CustomUnitDefinition loadedStone = reloaded.findCustomUnit("Stone", UnitType.WEIGHT).orElseThrow();
        assertEquals(WeightUnit.POUND, loadedStone.baseUnit());
        assertEquals(0, new BigDecimal("14").compareTo(loadedStone.factorToBase()));
    }

    @Test
    @DisplayName("Removing a custom unit persists across reload")
    void testRemoveCustomUnitPersists() {
        Path persistenceFile = tempDir.resolve("custom_units_remove.json");
        CustomUnitRegistry registry = new CustomUnitRegistry(persistenceFile.toString());

        CustomUnitDefinition league = new CustomUnitDefinition(
                "League", UnitType.LENGTH, LengthUnit.KILOMETER, new BigDecimal("4.828032"));
        registry.addCustomUnit(league);
        assertTrue(registry.removeCustomUnit("League", UnitType.LENGTH));
        assertFalse(registry.removeCustomUnit("League", UnitType.LENGTH));

        CustomUnitRegistry reloaded = new CustomUnitRegistry(persistenceFile.toString());
        assertTrue(reloaded.getAllCustomUnits().isEmpty());
    }

    @Test
    @DisplayName("Duplicate names, standard unit conflicts, and temperature custom units are rejected")
    void testValidationRejectsInvalidCustomUnits() {
        Path persistenceFile = tempDir.resolve("custom_units_validation.json");
        CustomUnitRegistry registry = new CustomUnitRegistry(persistenceFile.toString());

        CustomUnitDefinition furlong = new CustomUnitDefinition(
                "Furlong", UnitType.LENGTH, LengthUnit.METER, new BigDecimal("201.168"));
        registry.addCustomUnit(furlong);

        assertThrows(IllegalArgumentException.class, () -> registry.addCustomUnit(
                new CustomUnitDefinition("furlong", UnitType.LENGTH, LengthUnit.METER, new BigDecimal("200"))));

        assertThrows(IllegalArgumentException.class, () -> registry.addCustomUnit(
                new CustomUnitDefinition("Meter", UnitType.LENGTH, LengthUnit.METER, BigDecimal.ONE)));

        assertThrows(IllegalArgumentException.class, () -> registry.addCustomUnit(
                new CustomUnitDefinition("CustomTemp", UnitType.TEMPERATURE, TemperatureUnit.CELSIUS, BigDecimal.ONE)));
    }

    @Test
    @DisplayName("getAllUnitsByType combines standard and custom units")
    void testGetAllUnitsByType() {
        Path persistenceFile = tempDir.resolve("custom_units_list.json");
        CustomUnitRegistry registry = new CustomUnitRegistry(persistenceFile.toString());

        CustomUnitDefinition cubit = new CustomUnitDefinition(
                "Cubit", UnitType.LENGTH, LengthUnit.CENTIMETER, new BigDecimal("45.72"));
        registry.addCustomUnit(cubit);

        List<Unit> lengthUnits = registry.getAllUnitsByType(UnitType.LENGTH);
        assertEquals(LengthUnit.values().length + 1, lengthUnits.size());
        assertTrue(lengthUnits.contains(cubit));
    }
}
