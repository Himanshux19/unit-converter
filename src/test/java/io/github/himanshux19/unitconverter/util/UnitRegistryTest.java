package io.github.himanshux19.unitconverter.util;

import io.github.himanshux19.unitconverter.model.UnitType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UnitRegistry Tests")
class UnitRegistryTest {

    @Test
    @DisplayName("All UnitType categories are registered with units")
    void testAllUnitTypesAreRegistered() {
        assertEquals(UnitType.values().length, UnitRegistry.getAvailableTypes().size());
        for (UnitType type : UnitType.values()) {
            assertFalse(UnitRegistry.getUnitsByType(type).isEmpty(),
                    "Units list should not be empty for " + type);
        }
    }
}
