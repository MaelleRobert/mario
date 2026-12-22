package com.mario;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.mario.controller.GameController;
import com.mario.model.Level;
import com.mario.model.LevelInfo;
import com.mario.tiled.TiledMapLoader;
import com.mario.view.GameScreen;
import com.mario.view.TextScreen;

/**
 * Point d'entrée du jeu : enchaîne les niveaux. Rien n'est écrit ici sur le contenu des
 * niveaux : l'ordre (next_map), les textes et les musiques viennent des cartes Tiled.
 */
public class MarioGame extends Game {

    private static final String FIRST_LEVEL = "maps/niveau1.tmx";

    @Override
    public void create() {
        loadLevel(FIRST_LEVEL, true);
    }

    /**
     * Charge un niveau, montre son introduction s'il en a une (et si demandé), puis lance la partie.
     * Si le joueur échoue, le niveau est rechargé sans l'introduction : pièces remises en place.
     */
    private void loadLevel(String mapPath, boolean withIntro) {
        TiledMapLoader loader = new TiledMapLoader();
        TiledMap map = loader.loadMap(mapPath);
        Level level = loader.buildLevel(map);
        LevelInfo info = level.getInfo();

        Runnable play = () -> {
            GameController controller = new GameController(level,
                () -> onLevelCompleted(info),
                () -> loadLevel(mapPath, false));
            switchTo(new GameScreen(map, controller));
        };

        if (withIntro && info.getIntroText() != null) {
            switchTo(new TextScreen(info.getIntroText(), play));
        } else {
            play.run();
        }
    }

    /** Montre le texte de fin du niveau s'il y en a un, puis passe au niveau suivant. */
    private void onLevelCompleted(LevelInfo info) {
        String next = info.getNextMap();
        if (next != null && !Gdx.files.internal(next).exists()) {
            Gdx.app.error("MarioGame", "Niveau suivant introuvable : " + next);
            next = null;
        }
        // Dernier niveau (ou suivant introuvable) : on recommence la partie.
        String target = (next != null) ? next : FIRST_LEVEL;

        Runnable proceed = () -> loadLevel(target, true);
        if (info.getOutroText() != null) {
            switchTo(new TextScreen(info.getOutroText(), proceed));
        } else {
            proceed.run();
        }
    }

    /** Game.setScreen() ne libère pas l'ancien écran : on le fait ici. */
    private void switchTo(Screen next) {
        Screen old = getScreen();
        setScreen(next);
        if (old != null) {
            old.dispose();
        }
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
    }
}
