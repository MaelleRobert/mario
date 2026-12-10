package com.mario.model.entities;

import com.badlogic.gdx.math.Vector2;
import com.mario.model.CollisionGrid;

/**
 * Tout ce qui existe dans un niveau (joueur, pièce, ennemi...).
 *
 * Convention : la position est celle du CENTRE de l'entité, en pixels du monde
 * (axe Y vers le haut). C'est aussi ce que représente le point posé dans Tiled.
 */
public abstract class Entity {

    private final String type;
    protected final Vector2 position;
    private final float width;
    private final float height;
    private boolean removed = false;

    protected Entity(String type, float x, float y, float width, float height) {
        this.type = type;
        this.position = new Vector2(x, y);
        this.width = width;
        this.height = height;
    }

    /** Met à jour l'état de l'entité ; la grille permet de tenir compte des obstacles. */
    public abstract void update(float delta, CollisionGrid grid);

    /** Identifiant du type, identique à celui écrit dans Tiled ("player", "coin"...). */
    public String getType() {
        return type;
    }

    /** État courant, utilisé par la vue pour choisir l'animation. Immobile par défaut. */
    public EntityState getState() {
        return EntityState.IDLE;
    }

    /** Vrai si l'entité regarde vers la droite (la vue retourne l'image sinon). */
    public boolean isFacingRight() {
        return true;
    }

    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    public void setPosition(float x, float y) {
        position.set(x, y);
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    /** Vrai si les rectangles (hitbox) des deux entités se chevauchent. */
    public boolean overlaps(Entity other) {
        return Math.abs(getX() - other.getX()) < (width + other.width) / 2f
            && Math.abs(getY() - other.getY()) < (height + other.height) / 2f;
    }

    /** Marque l'entité à retirer : le niveau la supprime une fois la mise à jour terminée. */
    public void remove() {
        removed = true;
    }

    public boolean isRemoved() {
        return removed;
    }
}
