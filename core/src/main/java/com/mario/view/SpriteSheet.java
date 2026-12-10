package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import java.util.Arrays;

/**
 * Une image découpée en grille de cases de taille fixe, dans laquelle on prélève
 * des animations (une ligne, à partir d'une colonne, sur un certain nombre d'images).
 */
public class SpriteSheet implements Disposable {

    private final Texture texture;
    private final TextureRegion[][] grid;

    public SpriteSheet(String file, int frameWidth, int frameHeight) {
        this.texture = new Texture(Gdx.files.internal(file));
        this.grid = TextureRegion.split(texture, frameWidth, frameHeight);
    }

    /** Animation en boucle formée de {@code count} images consécutives d'une ligne. */
    public Animation<TextureRegion> animation(int row, int firstColumn, int count, float frameDuration) {
        TextureRegion[] frames = Arrays.copyOfRange(grid[row], firstColumn, firstColumn + count);
        return new Animation<>(frameDuration, frames);
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
