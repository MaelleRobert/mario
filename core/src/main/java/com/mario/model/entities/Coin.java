package com.mario.model.entities;

import com.mario.model.CollisionGrid;

/** Une pièce à ramasser. Sa valeur est configurable depuis Tiled (propriété "value"). */
public class Coin extends Entity implements Collectible {

    public static final String TYPE = "coin";
    public static final int DEFAULT_VALUE = 1;

    private final int value;

    public Coin(float x, float y, int value) {
        super(TYPE, x, y, 16f, 16f);
        this.value = value;
    }

    @Override
    public void update(float delta, CollisionGrid grid) {
        // Une pièce ne bouge pas.
    }

    @Override
    public void collect(Player player) {
        player.addScore(value);
        remove();
    }
}
