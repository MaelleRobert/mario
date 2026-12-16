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
import com.mario.controller.PlayerController;
import com.mario.model.Level;
import com.mario.model.entities.Player;

/**
 * Écran de jeu d'un niveau : assemble le niveau, les rendus (monde, interface), le son,
 * la musique et le contrôleur du joueur. La caméra suit le joueur sans sortir de la carte.
 * Possède la carte (la libère à la fin). Quand l'objectif est atteint (ou le niveau perdu),
 * appelle l'action correspondante après une courte pause.
 */
public class GameScreen implements Screen {

    // Zone visible en pixels du monde.
    private static final float VIEW_WIDTH = 320f;
    private static final float VIEW_HEIGHT = 240f;
    // Un trop grand pas de temps (fenêtre déplacée, lenteur) ferait traverser les murs.
    private static final float MAX_DELTA = 1f / 30f;
    private static final float COMPLETION_DELAY = 0.8f; // pause (s) après la dernière pièce
    private static final float FAIL_DELAY = 0.7f;       // pause (s) après avoir touché un slime
    private static final float MUSIC_VOLUME = 0.4f;

    private final Level level;
    private final Player player;                      // null si la carte n'a pas de joueur
    private final WorldRenderer worldRenderer;
    private final HudRenderer hudRenderer = new HudRenderer(VIEW_WIDTH, VIEW_HEIGHT);
    private final SoundEffects soundEffects = new SoundEffects();
    private final PlayerController playerController; // null si la carte n'a pas de joueur
    private final Music music;                        // null si le niveau n'a pas de musique
    private final Runnable onLevelCompleted;
    private final Runnable onLevelFailed;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Viewport viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);

    private float endElapsed = 0f; // temps écoulé depuis la fin (réussite ou échec) du niveau
    private boolean finished = false;

    public GameScreen(TiledMap map, Level level, Runnable onLevelCompleted, Runnable onLevelFailed) {
        this.level = level;
        this.onLevelCompleted = onLevelCompleted;
        this.onLevelFailed = onLevelFailed;
        this.worldRenderer = new WorldRenderer(map);
        this.level.addListener(soundEffects);
        this.music = loadMusic(level.getInfo().getMusicPath());

        this.player = level.getPlayer();
        if (player != null) {
            this.playerController = new PlayerController(player);
            camera.position.set(player.getX(), player.getY(), 0);
        } else {
            this.playerController = null;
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
        float dt = Math.min(delta, MAX_DELTA);

        if (level.isCompleted()) {
            if (player != null) {
                player.setMoveDirection(0); // le joueur s'arrête pendant la pause
            }
        } else if (playerController != null) {
            playerController.update();
        }
        level.update(dt);

        if (!finished && (level.isCompleted() || level.isFailed())) {
            endElapsed += dt;
            float delay = level.isCompleted() ? COMPLETION_DELAY : FAIL_DELAY;
            if (endElapsed >= delay) {
                finished = true;
                // Remplace (et libère) cet écran : on ne touche plus à rien ensuite.
                (level.isCompleted() ? onLevelCompleted : onLevelFailed).run();
                return;
            }
        }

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
