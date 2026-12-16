package com.mario.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

/**
 * Affiche l'interface fixe à l'écran : un petit compteur de pièces. Utilise sa propre
 * caméra, immobile : le texte ne suit donc pas le défilement du monde.
 * (L'objectif détaillé est donné par l'écran d'introduction du niveau.)
 */
public class HudRenderer implements Disposable {

    private static final float MARGIN = 6f;

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = PixelFont.load();
    private final OrthographicCamera camera = new OrthographicCamera();
    private final float viewHeight;

    public HudRenderer(float viewWidth, float viewHeight) {
        this.viewHeight = viewHeight;
        camera.setToOrtho(false, viewWidth, viewHeight);
    }

    public void render(int coins, int coinsRequired) {
        String text = "Pi\u00e8ces : " + coins + "/" + coinsRequired; // \u00e8 = è

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.setColor(Color.BLACK);                       // ombre pour la lisibilité
        font.draw(batch, text, MARGIN + 1, viewHeight - MARGIN - 1);
        font.setColor(Color.WHITE);
        font.draw(batch, text, MARGIN, viewHeight - MARGIN);
        batch.end();
    }

    @Override
    public void dispose() {
        font.dispose();
        batch.dispose();
    }
}
