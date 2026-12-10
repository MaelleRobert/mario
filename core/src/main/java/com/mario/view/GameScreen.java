package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.mario.controller.PlayerController;
import com.mario.model.Level;
import com.mario.model.entities.Player;
import com.mario.tiled.TiledMapLoader;

/**
 * Écran de jeu : assemble le niveau, les rendus (monde, interface), le son
 * et le contrôleur du joueur. La caméra suit le joueur sans sortir de la carte.
 */
public class GameScreen implements Screen {

    // Zone visible en pixels du monde (la carte fait 640 x 320 : on en voit la moitié).
    private static final float VIEW_WIDTH = 320f;
    private static final float VIEW_HEIGHT = 240f;
    // Un trop grand pas de temps (fenêtre déplacée, lenteur) ferait traverser les murs.
    private static final float MAX_DELTA = 1f / 30f;

    private final Level level;
    private final Player player;                      // null si la carte n'a pas de joueur
    private final WorldRenderer worldRenderer;
    private final HudRenderer hudRenderer = new HudRenderer(VIEW_WIDTH, VIEW_HEIGHT);
    private final SoundEffects soundEffects = new SoundEffects();
    private final PlayerController playerController; // null si la carte n'a pas de joueur
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);

    public GameScreen(String mapPath) {
        TiledMapLoader loader = new TiledMapLoader();
        TiledMap map = loader.loadMap(mapPath);
        this.level = loader.buildLevel(map);
        this.worldRenderer = new WorldRenderer(map);
        this.level.addListener(soundEffects);

        this.player = level.getPlayer();
        if (player != null) {
            this.playerController = new PlayerController(player);
            camera.position.set(player.getX(), player.getY(), 0);
        } else {
            this.playerController = null;
            camera.position.set(level.getWidthInPixels() / 2, level.getHeightInPixels() / 2, 0);
        }
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, MAX_DELTA);

        if (playerController != null) {
            playerController.update();
        }
        level.update(dt);

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        followPlayer();
        clampCamera();
        camera.update();

        worldRenderer.render(camera, level.getEntities(), dt);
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
        worldRenderer.dispose();
        hudRenderer.dispose();
        soundEffects.dispose();
    }

    @Override public void show() { }
    @Override public void hide() { }
    @Override public void pause() { }
    @Override public void resume() { }
}
