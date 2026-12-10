package com.mario.model.entities;

import com.mario.model.CollisionGrid;

/** Une pièce à ramasser. */
public class Coin extends Entity implements Collectible {

    public static final String TYPE = "coin";

    public Coin(float x, float y) {
        super(TYPE, x, y, 16f, 16f);
    }

    @Override
    public void update(float delta, CollisionGrid grid) {
        // Une pièce ne bouge pas.
    }

    @Override
    public void collect(Player player) {
        player.addCoin();
        remove();
    }
}
