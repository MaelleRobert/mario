package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mario.controller.GameController;
import com.mario.model.Level;
import com.mario.model.entities.Player;

/**
 * Vue d'un niveau (le "V" du MVC) : dessine le monde et l'interface, joue la musique et
 * les sons, et fait suivre le joueur par la caméra. Toute la logique de jeu est dans le
 * GameController. Possède la carte (la libère à la fin).
 */
public class GameScreen implements Screen {

    // Zone visible en pixels du monde.
    private static final float VIEW_WIDTH = 320f;
    private static final float VIEW_HEIGHT = 240f;
    private static final float MUSIC_VOLUME = 0.4f;

    private final GameController controller;
    private final Level level;
    private final Player player;                      // null si la carte n'a pas de joueur
    private final WorldRenderer worldRenderer;
    private final HudRenderer hudRenderer = new HudRenderer(VIEW_WIDTH, VIEW_HEIGHT);
    private final SoundEffects soundEffects = new SoundEffects();
    private final Music music;                        // null si le niveau n'a pas de musique
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);

    public GameScreen(TiledMap map, GameController controller) {
        this.controller = controller;
        this.level = controller.getLevel();
        this.player = level.getPlayer();
        this.worldRenderer = new WorldRenderer(map);
        this.level.addListener(soundEffects);
        this.music = loadMusic(level.getInfo().getMusicPath());

        if (player != null) {
            camera.position.set(player.getX(), player.getY(), 0);
        } else {
            camera.position.set(level.getWidthInPixels() / 2, level.getHeightInPixels() / 2, 0);
        }
    }

    private Music loadMusic(String path) {
        if (path == null) {
            return null;
        }
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error("GameScreen", "Musique introuvable : " + path);
            return null;
        }
        Music loaded = Gdx.audio.newMusic(Gdx.files.internal(path));
        loaded.setLooping(true);
        loaded.setVolume(MUSIC_VOLUME);
        return loaded;
    }

    @Override
    public void show() {
        if (music != null) {
            music.play();
        }
    }

    @Override
    public void hide() {
        if (music != null) {
            music.stop();
        }
    }

    @Override
    public void render(float delta) {
        if (!controller.update(delta)) {
            return; // le niveau est fini : l'écran vient d'être remplacé, on n'y touche plus
        }

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        followPlayer();
        clampCamera();
        camera.update();

        worldRenderer.render(camera, level.getEntities(), delta);
        if (player != null) {
            hudRenderer.render(player.getCoins(), level.getCoinsRequired());
        }
    }

    private void followPlayer() {
        if (player != null) {
            camera.position.x = player.getX();
            camera.position.y = player.getY();
        }
    }

    /** Empêche la caméra de montrer ce qui est hors de la carte. */
    private void clampCamera() {
        camera.position.x = clampAxis(camera.position.x, viewport.getWorldWidth(), level.getWidthInPixels());
        camera.position.y = clampAxis(camera.position.y, viewport.getWorldHeight(), level.getHeightInPixels());
    }

    private float clampAxis(float position, float viewSize, float mapSize) {
        if (mapSize <= viewSize) {
            return mapSize / 2; // la carte tient dans la vue : on la centre
        }
        return MathUtils.clamp(position, viewSize / 2, mapSize - viewSize / 2);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
    }

    @Override
    public void dispose() {
        if (music != null) {
            music.dispose();
        }
        worldRenderer.dispose();
        hudRenderer.dispose();
        soundEffects.dispose();
    }

    @Override public void pause() { }
    @Override public void resume() { }
}
