package com.mario.model.physics;

import com.mario.model.CollisionGrid;
import com.mario.model.TileCollision;
import com.mario.model.entities.DynamicEntity;

/**
 * Moteur physique minimal : gravité + déplacement avec collisions sur la grille.
 * Sans état, donc utilitaire statique. On déplace l'entité axe par axe (X puis Y),
 * ce qui rend la résolution des collisions simple et robuste.
 */
public final class PhysicsEngine {

    public static final float GRAVITY = -900f;        // pixels / seconde²
    public static final float MAX_FALL_SPEED = -400f; // pixels / seconde

    private static final float EPS = 0.01f; // évite de "toucher" les cases voisines

    private PhysicsEngine() { }

    public static void step(DynamicEntity body, float delta, CollisionGrid grid) {
        body.setVelocityY(Math.max(body.getVelocityY() + GRAVITY * delta, MAX_FALL_SPEED));
        moveHorizontally(body, body.getVelocityX() * delta, grid);
        moveVertically(body, body.getVelocityY() * delta, grid);
    }

    private static void moveHorizontally(DynamicEntity body, float dx, CollisionGrid grid) {
        float halfW = body.getWidth() / 2f;
        float halfH = body.getHeight() / 2f;
        int ts = grid.getTileSize();
        float newX = body.getX() + dx;
        boolean blocked = false;

        if (dx != 0f) {
            int rowMin = tile(body.getY() - halfH + EPS, ts);
            int rowMax = tile(body.getY() + halfH - EPS, ts);
            int colMin = tile(newX - halfW + EPS, ts);
            int colMax = tile(newX + halfW - EPS, ts);

            for (int col = colMin; col <= colMax; col++) {
                for (int row = rowMin; row <= rowMax; row++) {
                    if (grid.get(col, row) != TileCollision.SOLID) {
                        continue;
                    }
                    if (dx > 0f) {
                        newX = Math.min(newX, col * ts - halfW);
                    } else {
                        newX = Math.max(newX, (col + 1) * ts + halfW);
                    }
                    body.setVelocityX(0f);
                    blocked = true;
                }
            }
        }
        body.setPosition(newX, body.getY());
        body.setBlockedHorizontally(blocked);
    }

    private static void moveVertically(DynamicEntity body, float dy, CollisionGrid grid) {
        float halfW = body.getWidth() / 2f;
        float halfH = body.getHeight() / 2f;
        int ts = grid.getTileSize();
        float oldBottom = body.getY() - halfH;
        float oldTop = body.getY() + halfH;
        float newY = body.getY() + dy;
        boolean landed = false;

        int colMin = tile(body.getX() - halfW + EPS, ts);
        int colMax = tile(body.getX() + halfW - EPS, ts);

        if (dy < 0f) { // chute : on regarde les cases traversées par les pieds
            float newBottom = newY - halfH;
            for (int col = colMin; col <= colMax; col++) {
                for (int row = tile(newBottom, ts); row <= tile(oldBottom - EPS, ts); row++) {
                    TileCollision c = grid.get(col, row);
                    float tileTop = (row + 1) * ts;
                    boolean canLand = c == TileCollision.SOLID
                        || (c == TileCollision.ONE_WAY && oldBottom >= tileTop - EPS);
                    if (canLand && newBottom < tileTop) {
                        newY = Math.max(newY, tileTop + halfH);
                        landed = true;
                    }
                }
            }
        } else if (dy > 0f) { // montée : on regarde les cases traversées par la tête
            float newTop = newY + halfH;
            for (int col = colMin; col <= colMax; col++) {
                for (int row = tile(oldTop + EPS, ts); row <= tile(newTop, ts); row++) {
                    if (grid.get(col, row) == TileCollision.SOLID) {
                        newY = Math.min(newY, row * ts - halfH);
                        body.setVelocityY(0f);
                    }
                }
            }
        }

        body.setPosition(body.getX(), newY);
        body.setOnGround(landed);
        if (landed) {
            body.setVelocityY(0f);
        }
    }

    /** Index de la case contenant la coordonnée (en pixels). */
    private static int tile(float coordinate, int tileSize) {
        return (int) Math.floor(coordinate / tileSize);
    }
}
