package com.mario.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

class SpawnPointTest {

    @Test
    void getFloatLitLesNombresDeTousTypes() {
        Map<String, Object> props = new HashMap<>();
        props.put("a", 5);       // entier de Tiled
        props.put("b", 2.5f);    // flottant de Tiled
        SpawnPoint sp = new SpawnPoint("slime_green", 1f, 2f, props);

        assertEquals(5f, sp.getFloat("a", 0f), 0.001f);
        assertEquals(2.5f, sp.getFloat("b", 0f), 0.001f);
    }

    @Test
    void getFloatDonneLaValeurParDefautSiAbsentOuNonNumerique() {
        Map<String, Object> props = new HashMap<>();
        props.put("texte", "beaucoup");
        SpawnPoint sp = new SpawnPoint("coin", 0f, 0f, props);

        assertEquals(7f, sp.getFloat("absent", 7f), 0.001f);
        assertEquals(7f, sp.getFloat("texte", 7f), 0.001f);
    }

    @Test
    void laPositionEtLeTypeSontConserves() {
        SpawnPoint sp = new SpawnPoint("player", 12f, 34f, new HashMap<String, Object>());
        assertEquals("player", sp.getType());
        assertEquals(12f, sp.getX(), 0.001f);
        assertEquals(34f, sp.getY(), 0.001f);
    }
}
