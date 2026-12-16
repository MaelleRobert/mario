package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Écran noir avec un texte centré (introduction d'un niveau, fin de partie...).
 * Un appui sur ESPACE, ENTRÉE ou un clic appelle l'action donnée.
 */
public class TextScreen implements Screen {

    private static final float VIEW_WIDTH = 320f;
    private static final float VIEW_HEIGHT = 240f;
    private static final float TEXT_WIDTH = 280f;
    private static final String PROMPT = "Appuie sur ESPACE";

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = PixelFont.load();
    private final GlyphLayout layout = new GlyphLayout();
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);

    private final String text;
    private final Runnable onContinue;
    private float time = 0f;
    private boolean done = false;

    public TextScreen(String text, Runnable onContinue) {
        this.text = text;
        this.onContinue = onContinue;
    }

    @Override
    public void render(float delta) {
        time += delta;
        if (!done && continuePressed()) {
            done = true;
            onContinue.run(); // remplace (et libère) cet écran : on ne touche plus à rien ensuite
            return;
        }

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);

        float left = (VIEW_WIDTH - TEXT_WIDTH) / 2f;
        batch.begin();
        layout.setText(font, text, Color.WHITE, TEXT_WIDTH, Align.center, true);
        font.draw(batch, layout, left, (VIEW_HEIGHT + layout.height) / 2f + 10f);

        if (((int) (time * 2f)) % 2 == 0) { // clignote deux fois par seconde
            layout.setText(font, PROMPT, Color.GRAY, TEXT_WIDTH, Align.center, true);
            font.draw(batch, layout, left, 24f);
        }
        batch.end();
    }

    private boolean continuePressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.justTouched();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        font.dispose();
        batch.dispose();
    }

    @Override public void show() { }
    @Override public void hide() { }
    @Override public void pause() { }
    @Override public void resume() { }
}
