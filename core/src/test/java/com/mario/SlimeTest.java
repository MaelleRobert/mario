package com.mario.model.entities;

import static com.mario.TestSupport.DT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mario.TestSupport;
import com.mario.model.CollisionGrid;

import org.junit.jupiter.api.Test;

class SlimeTest {

    // Slime : hitbox 14 x 12 ; posé sur le sol plat (dessus à y = 16), son centre est à y = 22.
    private static final float SLIME_Y = 22f;

    private final CollisionGrid grid = TestSupport.flatGround();

    private void simulate(Entity entity, float seconds) {
        for (int i = 0; i < Math.round(seconds / DT); i++) {
            entity.update(DT, grid);
        }
    }

    @Test
    void leSlimeVertResteDansSaZoneEtFaitDesAllersRetours() {
        SlimeGreen slime = new SlimeGreen(160f, SLIME_Y, 30f, 48f); // zone de 112 à 208
        float minX = slime.getX();
        float maxX = slime.getX();

        for (int i = 0; i < 20 * 60; i++) { // 20 secondes
            slime.update(DT, grid);
            minX = Math.min(minX, slime.getX());
            maxX = Math.max(maxX, slime.getX());
        }

        assertTrue(minX >= 112f - 1f, "ne dépasse pas la limite gauche, min = " + minX);
        assertTrue(maxX <= 208f + 1f, "ne dépasse pas la limite droite, max = " + maxX);
        assertTrue(minX < 120f && maxX > 200f, "va bien d'un bout à l'autre de sa zone");
    }

    @Test
    void leSlimeFaitDemiTourContreUnMur() {
        for (int row = 1; row <= 3; row++) {
            grid.mark(11, row, com.mario.model.TileCollision.SOLID); // mur : x de 176 à 192
        }
        SlimeGreen slime = new SlimeGreen(160f, SLIME_Y, 30f, 200f); // zone très large

        simulate(slime, 4f);                 // le temps d'atteindre le mur
        float xAtWall = slime.getX();
        simulate(slime, 1f);

        assertTrue(xAtWall <= 176f - 7f + 0.01f, "ne traverse pas le mur");
        assertTrue(slime.getX() < xAtWall, "repart dans l'autre sens");
    }

    @Test
    void lesSlimesSontPlusLentsQueLeJoueur() {
        Player player = new Player(40f, 24f);
        SlimeGreen slime = new SlimeGreen(40f, SLIME_Y, Slime.DEFAULT_SPEED, 500f);
        player.setMoveDirection(1);

        simulate(player, 1f);
        simulate(slime, 1f);

        float playerDistance = player.getX() - 40f;
        float slimeDistance = slime.getX() - 40f;
        assertTrue(slimeDistance > 0f && slimeDistance < playerDistance,
                "slime " + slimeDistance + " px, joueur " + playerDistance + " px");
    }

    @Test
    void lesSlimesSontDangereux() {
        assertTrue(new SlimeGreen(0f, 0f, 30f, 48f) instanceof Hazard);
        assertTrue(new SlimePurple(0f, 0f, 30f, 48f, 64f, 50f) instanceof Hazard);
    }

    @Test
    void leSlimeVioletPoursuitLeJoueurQuandIlLeVoit() {
        SlimePurple slime = new SlimePurple(160f, SLIME_Y, 30f, 48f, 64f, 50f);
        Player player = new Player(200f, 24f); // à 40 px : dans le rayon de vision
        slime.setTarget(player);

        slime.update(DT, grid);

        assertEquals(50f, slime.getVelocityX(), 0.001f); // vitesse de poursuite, vers la droite
        assertTrue(slime.getVelocityX() < 100f, "plus lent que le joueur");
    }

    @Test
    void leSlimeVioletPoursuitVersLaGaucheAussi() {
        SlimePurple slime = new SlimePurple(160f, SLIME_Y, 30f, 48f, 64f, 50f);
        slime.setTarget(new Player(120f, 24f));

        slime.update(DT, grid);

        assertEquals(-50f, slime.getVelocityX(), 0.001f);
    }

    @Test
    void leSlimeVioletPatrouilleQuandLeJoueurEstTropLoin() {
        SlimePurple slime = new SlimePurple(160f, SLIME_Y, 30f, 48f, 64f, 50f);
        slime.setTarget(new Player(300f, 24f)); // à 140 px : hors du rayon

        slime.update(DT, grid);

        assertEquals(30f, Math.abs(slime.getVelocityX()), 0.001f); // vitesse de patrouille
    }

    @Test
    void leSlimeVioletSansCibleSeContenteDePatrouiller() {
        SlimePurple slime = new SlimePurple(160f, SLIME_Y, 30f, 48f, 64f, 50f);

        slime.update(DT, grid);

        assertEquals(30f, Math.abs(slime.getVelocityX()), 0.001f);
    }

    @Test
    void leSlimeVioletRevientVersSaZoneQuandLeJoueurSEloigne() {
        SlimePurple slime = new SlimePurple(160f, SLIME_Y, 30f, 48f, 64f, 50f); // zone 112 à 208
        Player player = new Player(250f, 24f);
        slime.setTarget(player);
        slime.setPosition(230f, SLIME_Y); // sorti de sa zone par la droite, joueur hors de vue
        player.setPosition(500f, 24f);

        simulate(slime, 1f);

        assertTrue(slime.getX() < 230f, "retourne vers sa zone");
    }
}
