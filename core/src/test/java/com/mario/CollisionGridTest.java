package com.mario.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CollisionGridTest {

    private final CollisionGrid grid = new CollisionGrid(10, 5, 16);

    @Test
    void uneCaseNonMarqueeEstLibre() {
        assertEquals(TileCollision.NONE, grid.get(3, 2));
    }

    @Test
    void uneCaseMarqueeEstRetrouvee() {
        grid.mark(3, 2, TileCollision.ONE_WAY);
        assertEquals(TileCollision.ONE_WAY, grid.get(3, 2));
    }

    @Test
    void laCollisionLaPlusForteGagneQuandDeuxCalquesSeSuperposent() {
        grid.mark(1, 1, TileCollision.SOLID);
        grid.mark(1, 1, TileCollision.ONE_WAY);
        assertEquals(TileCollision.SOLID, grid.get(1, 1));

        grid.mark(2, 2, TileCollision.ONE_WAY);
        grid.mark(2, 2, TileCollision.SOLID);
        assertEquals(TileCollision.SOLID, grid.get(2, 2));
    }

    @Test
    void lesCotesGaucheEtDroitDeLaCarteSontDesMurs() {
        assertEquals(TileCollision.SOLID, grid.get(-1, 2));
        assertEquals(TileCollision.SOLID, grid.get(10, 2));
    }

    @Test
    void leHautEtLeBasDeLaCarteSontLibres() {
        assertEquals(TileCollision.NONE, grid.get(3, 5));  // au-dessus : on peut sauter
        assertEquals(TileCollision.NONE, grid.get(3, -1)); // en dessous : le vide
    }

    @Test
    void marquerHorsDeLaCarteNeCasseRien() {
        assertDoesNotThrow(() -> grid.mark(50, 50, TileCollision.SOLID));
        assertDoesNotThrow(() -> grid.mark(-3, 0, TileCollision.SOLID));
    }

    @Test
    void laTailleDesCasesEstConservee() {
        assertEquals(16, grid.getTileSize());
    }
}
