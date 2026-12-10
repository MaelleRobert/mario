package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

/**
 * Affiche l'interface fixe à l'écran (objectif de pièces). Utilise sa propre caméra,
 * immobile : le texte ne suit donc pas le défilement du monde.
 */
public class HudRenderer implements Disposable {

    private static final float MARGIN = 6f;

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final float viewHeight;

    public HudRenderer(float viewWidth, float viewHeight) {
        this.viewHeight = viewHeight;
        camera.setToOrtho(false, viewWidth, viewHeight);

        // Police pixel générée à partir de PixelOperator8.ttf (accents compris).
        font = new BitmapFont(Gdx.files.internal("fonts/pixel8.fnt"));
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    }

    public void render(int coins, int coinsRequired) {
        // \u00e9 = é et \u00e8 = è : évite tout souci d'encodage du fichier source.
        String text = "Objectif : r\u00e9cup\u00e9rer " + coinsRequired + " pi\u00e8ces ("
            + coins + "/" + coinsRequired + ")";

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
