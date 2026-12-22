package com.mario.model.physics;

import static com.mario.TestSupport.DT;
import static com.mario.TestSupport.TILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mario.TestSupport;
import com.mario.model.CollisionGrid;
import com.mario.model.TileCollision;
import com.mario.model.entities.Player;

import org.junit.jupiter.api.Test;

class PhysicsEngineTest {

    // Joueur : hitbox 14 x 16 ; sol dont le dessus est à y = 16, donc centre posé à y = 24.
    private static final float STANDING_Y = 24f;

    private static void simulate(Player player, CollisionGrid grid, float seconds) {
        int steps = Math.round(seconds / DT);
        for (int i = 0; i < steps; i++) {
            player.update(DT, grid);
        }
    }

    /** Joueur posé sur le sol plat, immobile. */
    private static Player standingPlayer(CollisionGrid grid, float x) {
        Player player = new Player(x, 40f);
        simulate(player, grid, 1f);
        return player;
    }

    @Test
    void leJoueurTombePuisSePoseSurLeSol() {
        CollisionGrid grid = TestSupport.flatGround();
        Player player = new Player(50f, 100f);

        simulate(player, grid, 2f);

        assertTrue(player.isOnGround());
        assertEquals(STANDING_Y, player.getY(), 0.01f);
    }

    @Test
    void leJoueurImmobileResteSurLeSol() {
        CollisionGrid grid = TestSupport.flatGround();
        Player player = standingPlayer(grid, 50f);

        simulate(player, grid, 1f);

        assertTrue(player.isOnGround());
        assertEquals(STANDING_Y, player.getY(), 0.01f);
    }

    @Test
    void leSautMonteAuDessusDUnBlocMaisPasDeDeux() {
        CollisionGrid grid = TestSupport.flatGround();
        Player player = standingPlayer(grid, 50f);

        player.requestJump();
        float maxY = player.getY();
        for (int i = 0; i < 120; i++) {
            player.update(DT, grid);
            maxY = Math.max(maxY, player.getY());
        }

        float rise = maxY - STANDING_Y;
        assertTrue(rise > TILE, "le saut doit passer un bloc, hauteur = " + rise);
        assertTrue(rise < 2 * TILE, "le saut ne doit pas passer deux blocs, hauteur = " + rise);
        assertTrue(player.isOnGround(), "le joueur doit retomber au sol");
    }

    @Test
    void onNePeutPasSauterEnEtantEnLAir() {
        CollisionGrid grid = TestSupport.flatGround();
        Player player = new Player(50f, 120f); // en chute libre
        player.requestJump();

        player.update(DT, grid);

        assertTrue(player.getVelocityY() <= 0f, "pas de saut sans appui au sol");
    }

    @Test
    void leJoueurAvanceALaVitesseDeMarche() {
        CollisionGrid grid = TestSupport.flatGround();
        Player player = standingPlayer(grid, 50f);

        player.setMoveDirection(1);
        simulate(player, grid, 1f);

        assertEquals(150f, player.getX(), 0.5f); // 100 pixels par seconde
    }

    @Test
    void unMurSolideArreteLeJoueur() {
        CollisionGrid grid = TestSupport.flatGround();
        for (int row = 1; row <= 5; row++) {
            grid.mark(10, row, TileCollision.SOLID); // mur : x de 160 à 176
        }
        Player player = standingPlayer(grid, 100f);

        player.setMoveDirection(1);
        simulate(player, grid, 3f);

        assertEquals(160f - 7f, player.getX(), 0.01f); // bord du mur - demi-largeur
        assertTrue(player.isBlockedHorizontally());
    }

    @Test
    void lesBordsGaucheEtDroitDeLaCarteSontInfranchissables() {
        CollisionGrid grid = TestSupport.flatGround();
        Player player = standingPlayer(grid, 30f);

        player.setMoveDirection(-1);
        simulate(player, grid, 2f);

        assertEquals(7f, player.getX(), 0.01f); // demi-largeur : le joueur ne sort pas
    }

    @Test
    void unPlafondSolideArreteLaMonteeEtLeJoueurRetombe() {
        CollisionGrid grid = TestSupport.flatGround();
        for (int col = 0; col < 20; col++) {
            grid.mark(col, 2, TileCollision.SOLID); // plafond : le dessous est à y = 32
        }
        Player player = standingPlayer(grid, 50f);

        player.requestJump();
        float maxY = player.getY();
        for (int i = 0; i < 90; i++) {
            player.update(DT, grid);
            maxY = Math.max(maxY, player.getY());
        }

        assertTrue(maxY + 8f <= 32f + 0.01f, "la tête ne doit pas traverser le plafond");
        assertTrue(player.isOnGround());
    }

    @Test
    void uneSolePlateformeSeTraverseParEnDessous() {
        CollisionGrid grid = TestSupport.flatGround();
        for (int col = 0; col < 20; col++) {
            grid.mark(col, 2, TileCollision.ONE_WAY); // plateforme : de y = 32 à 48
        }
        Player player = standingPlayer(grid, 50f);

        player.setVelocityY(200f); // élan vers le haut
        float maxY = player.getY();
        for (int i = 0; i < 60; i++) {
            player.update(DT, grid);
            maxY = Math.max(maxY, player.getY());
        }

        assertTrue(maxY - STANDING_Y > 10f, "la plateforme doit se traverser par en dessous");
    }

    @Test
    void uneSolePlateformeSupporteLeJoueurQuiArriveDHaut() {
        CollisionGrid grid = TestSupport.flatGround();
        for (int col = 0; col < 20; col++) {
            grid.mark(col, 2, TileCollision.ONE_WAY); // dessus de la plateforme : y = 48
        }
        Player player = new Player(50f, 120f);

        simulate(player, grid, 2f);

        assertTrue(player.isOnGround());
        assertEquals(48f + 8f, player.getY(), 0.01f);
    }

    @Test
    void laVitesseDeChuteEstLimitee() {
        CollisionGrid grid = new CollisionGrid(20, 10, TILE); // aucun sol
        Player player = new Player(50f, 100f);

        simulate(player, grid, 3f);

        assertFalse(player.isOnGround());
        assertEquals(PhysicsEngine.MAX_FALL_SPEED, player.getVelocityY(), 0.001f);
    }
}
