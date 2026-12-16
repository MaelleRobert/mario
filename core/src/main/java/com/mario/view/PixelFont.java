package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

/** Charge la police pixel du jeu (fonts/pixel8.fnt) avec un rendu net, sans lissage. */
public final class PixelFont {

    private PixelFont() { }

    /** L'appelant devient responsable de dispose(). */
    public static BitmapFont load() {
        BitmapFont font = new BitmapFont(Gdx.files.internal("fonts/pixel8.fnt"));
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return font;
    }
}
