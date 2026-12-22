package com.mario.tiled;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.mario.TestSupport;
import com.mario.model.SpawnPoint;
import com.mario.model.entities.Coin;
import com.mario.model.entities.Entity;
import com.mario.model.entities.Player;
import com.mario.model.entities.SlimeGreen;
import com.mario.model.entities.SlimePurple;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

class TiledEntityFactoryTest {

    private final TiledEntityFactory factory = new TiledEntityFactory();

    @BeforeAll
    static void silenceLogs() {
        TestSupport.silenceGdxLogging();
    }

    private static SpawnPoint spawn(String type, float x, float y) {
        return new SpawnPoint(type, x, y, Collections.<String, Object>emptyMap());
    }

    @Test
    void chaqueTypeConnuDonneLaBonneClasseALaBonnePosition() {
        Entity player = factory.create(spawn("player", 10f, 20f));
        assertInstanceOf(Player.class, player);
        assertEquals(10f, player.getX(), 0.001f);
        assertEquals(20f, player.getY(), 0.001f);

        assertInstanceOf(Coin.class, factory.create(spawn("coin", 0f, 0f)));
        assertInstanceOf(SlimeGreen.class, factory.create(spawn("slime_green", 0f, 0f)));
        assertInstanceOf(SlimePurple.class, factory.create(spawn("slime_purple", 0f, 0f)));
    }

    @Test
    void leTypeDeLEntiteCreeeCorrespondAuNomEcritDansTiled() {
        assertEquals("slime_purple", factory.create(spawn("slime_purple", 0f, 0f)).getType());
    }

    @Test
    void unTypeInconnuDonneNullSansFairePlanter() {
        assertNull(factory.create(spawn("dragon", 0f, 0f)));
    }

    @Test
    void lesProprietesDeTiledSontTransmisesAuxEntites() {
        Map<String, Object> props = new HashMap<>();
        props.put("range", 16f);
        props.put("speed", 20f);
        SlimeGreen slime = (SlimeGreen) factory.create(new SpawnPoint("slime_green", 100f, 22f, props));
        // zone de 84 à 116 : l'écart maximal avec le point de départ reste de 16 px
        for (int i = 0; i < 600; i++) {
            slime.update(1f / 60f, TestSupport.flatGround());
        }
        assertEquals(true, Math.abs(slime.getX() - 100f) <= 16f + 1f);
    }

    @Test
    void onPeutEnregistrerUnNouveauTypeSansToucherALaFactory() {
        factory.register("bonus", s -> new Coin(s.getX(), s.getY()));

        Entity bonus = factory.create(spawn("bonus", 5f, 6f));

        assertNotNull(bonus);
        assertInstanceOf(Coin.class, bonus);
    }
}
