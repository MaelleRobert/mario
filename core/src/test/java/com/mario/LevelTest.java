package com.mario.model;

import static com.mario.TestSupport.DT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mario.TestSupport;
import com.mario.model.entities.Coin;
import com.mario.model.entities.Entity;
import com.mario.model.entities.Player;
import com.mario.model.entities.SlimeGreen;
import com.mario.model.entities.SlimePurple;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class LevelTest {

    private static final LevelInfo NO_INFO = new LevelInfo(null, null, null, null);

    /** Enregistre ce que le niveau signale. */
    private static class Recorder implements LevelListener {
        final List<Entity> collected = new ArrayList<>();
        int hurtCount = 0;

        @Override
        public void onEntityCollected(Entity entity) {
            collected.add(entity);
        }

        @Override
        public void onPlayerHurt() {
            hurtCount++;
        }
    }

    private static Level levelWith(int coinsRequired, Entity... entities) {
        return new Level(20, 10, 16, TestSupport.flatGround(), coinsRequired, NO_INFO, Arrays.asList(entities));
    }

    @Test
    void leNiveauConnaitSesDimensionsEnPixels() {
        Level level = levelWith(0);
        assertEquals(320f, level.getWidthInPixels(), 0.001f);
        assertEquals(160f, level.getHeightInPixels(), 0.001f);
    }

    @Test
    void getPlayerRenvoieLeJoueurOuNull() {
        Player player = new Player(50f, 24f);
        assertSame(player, levelWith(0, new Coin(10f, 10f), player).getPlayer());
        assertNull(levelWith(0, new Coin(10f, 10f)).getPlayer());
    }

    @Test
    void ramasserUnePieceLaRetireEtComptePourLeJoueur() {
        Player player = new Player(50f, 24f);
        Coin coin = new Coin(50f, 24f);
        Recorder recorder = new Recorder();
        Level level = levelWith(5, player, coin);
        level.addListener(recorder);

        level.update(DT);

        assertEquals(1, player.getCoins());
        assertFalse(level.getEntities().contains(coin), "la pièce ramassée disparaît");
        assertEquals(1, recorder.collected.size());
        assertSame(coin, recorder.collected.get(0));
    }

    @Test
    void uneAutrePieceLoinDuJoueurResteEnPlace() {
        Player player = new Player(50f, 24f);
        Coin far = new Coin(250f, 24f);
        Level level = levelWith(5, player, far);

        level.update(DT);

        assertEquals(0, player.getCoins());
        assertTrue(level.getEntities().contains(far));
    }

    @Test
    void leNiveauEstReussiQuandToutesLesPiecesDemandeesSontRamassees() {
        Player player = new Player(50f, 24f);
        Level level = levelWith(2, player, new Coin(50f, 24f), new Coin(52f, 24f));

        assertFalse(level.isCompleted());
        level.update(DT);

        assertEquals(2, player.getCoins());
        assertTrue(level.isCompleted());
        assertFalse(level.isFailed());
    }

    @Test
    void sansPieceDemandeeLeNiveauNEstJamaisReussi() {
        Level level = levelWith(0, new Player(50f, 24f));
        level.update(DT);
        assertFalse(level.isCompleted());
    }

    @Test
    void toucherUnSlimeFaitPerdreLeNiveau() {
        Player player = new Player(50f, 24f);
        Recorder recorder = new Recorder();
        Level level = levelWith(5, player, new SlimeGreen(52f, 22f, 30f, 48f));
        level.addListener(recorder);

        level.update(DT);

        assertTrue(level.isFailed());
        assertEquals(1, recorder.hurtCount);
    }

    @Test
    void toucherUnSlimeVioletFaitAussiPerdreLeNiveau() {
        Level level = levelWith(5, new Player(50f, 24f),
                new SlimePurple(52f, 22f, 30f, 48f, 64f, 50f));
        level.update(DT);
        assertTrue(level.isFailed());
    }

    @Test
    void unSlimeLoinNeFaitRienAuJoueur() {
        Level level = levelWith(5, new Player(50f, 24f), new SlimeGreen(250f, 22f, 30f, 48f));
        level.update(DT);
        assertFalse(level.isFailed());
    }

    @Test
    void tomberDansLeVideFaitPerdreLeNiveau() {
        Player player = new Player(50f, -100f); // bien sous le bas de la carte
        Recorder recorder = new Recorder();
        Level level = levelWith(5, player);
        level.addListener(recorder);

        level.update(DT);

        assertTrue(level.isFailed());
        assertEquals(1, recorder.hurtCount);
    }

    @Test
    void unNiveauPerduEstFigeEtNeSignaleQuUneFois() {
        Player player = new Player(50f, 24f);
        Recorder recorder = new Recorder();
        Level level = levelWith(5, player, new SlimeGreen(52f, 22f, 30f, 48f));
        level.addListener(recorder);

        level.update(DT);
        float yAfterFailure = player.getY();
        for (int i = 0; i < 30; i++) {
            level.update(DT);
        }

        assertEquals(yAfterFailure, player.getY(), 0.0001f);
        assertEquals(1, recorder.hurtCount);
    }

    @Test
    void lesSlimesVioletsRecoiventLeJoueurCommeCible() {
        Player player = new Player(200f, 24f);
        SlimePurple purple = new SlimePurple(160f, 22f, 30f, 48f, 64f, 50f);
        Level level = levelWith(5, purple, player);

        level.update(DT);

        assertEquals(50f, purple.getVelocityX(), 0.001f, "le slime violet poursuit le joueur");
    }
}
