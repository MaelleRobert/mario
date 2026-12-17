package com.mario.model.entities;

/**
 * Un slime vert : il se contente de patrouiller dans sa zone (voir Slime).
 * Apparaît dans Tiled avec le type "slime_green".
 */
public class SlimeGreen extends Slime {

    public static final String TYPE = "slime_green";

    public SlimeGreen(float x, float y, float speed, float range) {
        super(TYPE, x, y, speed, range);
    }
}
