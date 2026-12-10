package com.mario.model.entities;

/**
 * Le joueur. Il ne lit pas le clavier : le contrôleur lui indique une direction
 * et lui demande de sauter, et il applique ces ordres.
 */
public class Player extends DynamicEntity {

    public static final String TYPE = "player";

    private static final float WALK_SPEED = 100f;  // pixels / seconde
    private static final float JUMP_SPEED = 200f;  // pixels / seconde
    private static final float VOID_Y = -64f;      // en dessous : on est tombé dans le vide

    private final float spawnX;
    private final float spawnY;

    private int moveDirection = 0; // -1 gauche, 0 immobile, +1 droite
    private boolean jumpRequested = false;
    private int score = 0;

    public Player(float x, float y) {
        super(TYPE, x, y, 14f, 16f);
        this.spawnX = x;
        this.spawnY = y;
    }

    public void setMoveDirection(int direction) {
        this.moveDirection = Integer.signum(direction);
    }

    public void requestJump() {
        this.jumpRequested = true;
    }

    public void addScore(int points) {
        score += points;
    }

    public int getScore() {
        return score;
    }

    @Override
    protected void decide(float delta) {
        if (getY() < VOID_Y) {
            respawn();
        }
        setVelocityX(moveDirection * WALK_SPEED);
        if (jumpRequested && isOnGround()) {
            setVelocityY(JUMP_SPEED);
        }
        jumpRequested = false;
    }

    private void respawn() {
        setPosition(spawnX, spawnY);
        setVelocityX(0f);
        setVelocityY(0f);
    }
}
