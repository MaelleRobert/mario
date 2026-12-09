package com.mario.model;

import java.util.Arrays;

/**
 * Grille des collisions du niveau, indexée par (colonne, ligne).
 * La ligne 0 est en BAS de la carte (axe Y vers le haut, comme le monde du jeu).
 *
 * Hors de la grille : les côtés gauche et droit sont des murs, le haut est libre,
 * le bas est le vide (on peut y tomber).
 */
public class CollisionGrid {

    private final int width;
    private final int height;
    private final int tileSize;
    private final TileCollision[][] cells;

    public CollisionGrid(int width, int height, int tileSize) {
        this.width = width;
        this.height = height;
        this.tileSize = tileSize;
        this.cells = new TileCollision[width][height];
        for (TileCollision[] column : cells) {
            Arrays.fill(column, TileCollision.NONE);
        }
    }

    /** Marque une case ; si elle l'est déjà, on garde la collision la plus forte. */
    public void mark(int col, int row, TileCollision collision) {
        if (isInside(col, row) && collision.compareTo(cells[col][row]) > 0) {
            cells[col][row] = collision;
        }
    }

    public TileCollision get(int col, int row) {
        if (col < 0 || col >= width) {
            return TileCollision.SOLID;
        }
        if (row < 0 || row >= height) {
            return TileCollision.NONE;
        }
        return cells[col][row];
    }

    public int getTileSize() {
        return tileSize;
    }

    private boolean isInside(int col, int row) {
        return col >= 0 && col < width && row >= 0 && row < height;
    }
}
