package com.mario.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

/**
 * Affiche l'interface fixe à l'écran (score). Utilise sa propre caméra, immobile :
 * le texte ne suit donc pas le défilement du monde.
 */
public class HudRenderer implements Disposable {

    private static final float MARGIN = 6f;

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont(); // police par défaut de LibGDX
    private final OrthographicCamera camera = new OrthographicCamera();
    private final float viewHeight;

    public HudRenderer(float viewWidth, float viewHeight) {
        this.viewHeight = viewHeight;
        camera.setToOrtho(false, viewWidth, viewHeight);
        font.getData().setScale(0.6f);
    }

    public void render(int score) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.draw(batch, "Score : " + score, MARGIN, viewHeight - MARGIN);
        batch.end();
    }

    @Override
    public void dispose() {
        font.dispose();
        batch.dispose();
    }
}
