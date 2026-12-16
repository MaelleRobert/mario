package com.mario.model.entities;

import com.badlogic.gdx.math.Vector2;
import com.mario.model.CollisionGrid;
import com.mario.model.physics.PhysicsEngine;

/**
 * Entité soumise à la physique : vitesse, gravité, collisions avec les tuiles.
 * Les sous-classes décident seulement de ce qu'elles veulent faire (decide) ;
 * le moteur physique s'occupe ensuite du mouvement réel.
 */
public abstract class DynamicEntity extends Entity {

    private final Vector2 velocity = new Vector2();
    private boolean onGround = false;
    private boolean facingRight = true;
    private boolean blockedHorizontally = false;

    protected DynamicEntity(String type, float x, float y, float width, float height) {
        super(type, x, y, width, height);
    }

    @Override
    public final void update(float delta, CollisionGrid grid) {
        decide(delta);
        if (velocity.x > 0f) {
            facingRight = true;
        } else if (velocity.x < 0f) {
            facingRight = false;
        }
        PhysicsEngine.step(this, delta, grid);
    }

    /** Fixe la vitesse voulue (marche, saut...) avant l'application de la physique. */
    protected abstract void decide(float delta);

    /** En l'air : saut ; au sol : course si l'entité avance, sinon immobile. */
    @Override
    public EntityState getState() {
        if (!onGround) {
            return EntityState.JUMP;
        }
        return velocity.x != 0f ? EntityState.RUN : EntityState.IDLE;
    }

    @Override
    public boolean isFacingRight() {
        return facingRight;
    }

    public float getVelocityX() {
        return velocity.x;
    }

    public float getVelocityY() {
        return velocity.y;
    }

    public void setVelocityX(float vx) {
        velocity.x = vx;
    }

    public void setVelocityY(float vy) {
        velocity.y = vy;
    }

    /** Vrai si, au dernier déplacement, l'entité a heurté un mur. */
    public boolean isBlockedHorizontally() {
        return blockedHorizontally;
    }

    public void setBlockedHorizontally(boolean blocked) {
        this.blockedHorizontally = blocked;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}
