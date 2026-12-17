package com.mario.model.entities;

/**
 * Comportement commun des slimes : ils patrouillent dans une zone autour de leur point de
 * départ (allers-retours, demi-tour contre un mur), sont plus lents que le joueur et sont
 * dangereux au contact. Les sous-classes ajoutent leurs particularités.
 *
 * Réglable depuis Tiled, sur l'objet : "range" (demi-largeur de la zone, en pixels)
 * et "speed" (vitesse de patrouille, en pixels par seconde).
 * Astuce : choisir une zone qui reste au-dessus du sol, le slime ne regarde pas le vide.
 */
public abstract class Slime extends DynamicEntity implements Hazard {

    public static final float DEFAULT_SPEED = 30f;  // le joueur marche à 100
    public static final float DEFAULT_RANGE = 48f;  // 3 cases de chaque côté

    private final float speed;
    private final float leftLimit;
    private final float rightLimit;
    private int direction = 1; // +1 droite, -1 gauche

    protected Slime(String type, float x, float y, float speed, float range) {
        super(type, x, y, 14f, 12f);
        this.speed = speed;
        this.leftLimit = x - range;
        this.rightLimit = x + range;
    }

    @Override
    protected void decide(float delta) {
        patrol();
    }

    /** Allers-retours dans la zone ; hors de la zone, retour vers elle. */
    protected void patrol() {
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
