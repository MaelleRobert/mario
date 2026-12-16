package com.mario.model.entities;

/**
 * Un slime vert : il fait des allers-retours dans une zone autour de son point de départ,
 * et fait aussi demi-tour contre un mur. Plus lent que le joueur. Dangereux au contact.
 *
 * Réglable depuis Tiled, sur l'objet : "range" (demi-largeur de la zone, en pixels)
 * et "speed" (vitesse, en pixels par seconde).
 * Astuce : choisir une zone qui reste au-dessus du sol, le slime ne regarde pas le vide.
 */
public class SlimeGreen extends DynamicEntity implements Hazard {

    public static final String TYPE = "slime_green";
    public static final float DEFAULT_SPEED = 30f;  // le joueur marche à 100
    public static final float DEFAULT_RANGE = 48f;  // 3 cases de chaque côté

    private final float speed;
    private final float leftLimit;
    private final float rightLimit;
    private int direction = 1; // +1 droite, -1 gauche

    public SlimeGreen(float x, float y, float speed, float range) {
        super(TYPE, x, y, 14f, 12f);
        this.speed = speed;
        this.leftLimit = x - range;
        this.rightLimit = x + range;
    }

    @Override
    protected void decide(float delta) {
        if (getX() >= rightLimit) {
            direction = -1;
        } else if (getX() <= leftLimit) {
            direction = 1;
        } else if (isBlockedHorizontally()) {
            direction = -direction; // un mur : demi-tour
        }
        setVelocityX(direction * speed);
    }
}
