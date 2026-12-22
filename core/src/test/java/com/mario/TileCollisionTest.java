package com.mario.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TileCollisionTest {

    @Test
    void lesValeursEcritesDansTiledSontReconnues() {
        assertEquals(TileCollision.SOLID, TileCollision.fromTiledName("solid"));
        assertEquals(TileCollision.ONE_WAY, TileCollision.fromTiledName("one_way"));
        assertEquals(TileCollision.NONE, TileCollision.fromTiledName("none"));
    }

    @Test
    void uneValeurInconnueOuAbsenteDonneNull() {
        assertNull(TileCollision.fromTiledName("lave"));
        assertNull(TileCollision.fromTiledName(null));
    }

    @Test
    void lOrdreDesCollisionsVautDuPlusFaibleAuPlusFort() {
        assertTrue(TileCollision.SOLID.compareTo(TileCollision.ONE_WAY) > 0);
        assertTrue(TileCollision.ONE_WAY.compareTo(TileCollision.NONE) > 0);
    }
}
