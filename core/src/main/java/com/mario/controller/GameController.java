package com.mario.controller;

import com.mario.model.Level;
import com.mario.model.entities.Player;

/**
 * Contrôleur de la partie (le "C" du MVC) : à chaque image, il lit les commandes du joueur,
 * fait avancer le modèle (Level) et décide de la suite : niveau réussi, niveau perdu.
 * Il ne dessine rien et ne connaît aucune classe de la vue : il prévient l'extérieur
 * par deux actions (Runnable) données à sa création.
 */
public class GameController {

    // Un trop grand pas de temps (fenêtre déplacée, lenteur) ferait traverser les murs.
    private static final float MAX_DELTA = 1f / 30f;
    private static final float COMPLETION_DELAY = 0.8f; // pause (s) après la dernière pièce
    private static final float FAIL_DELAY = 0.7f;       // pause (s) après un échec

    private final Level level;
    private final Player player;                      // null si la carte n'a pas de joueur
    private final PlayerController playerController; // null si la carte n'a pas de joueur
    private final Runnable onLevelCompleted;
    private final Runnable onLevelFailed;

    private float endElapsed = 0f; // temps écoulé depuis la fin (réussite ou échec) du niveau
    private boolean finished = false;

    public GameController(Level level, Runnable onLevelCompleted, Runnable onLevelFailed) {
        this.level = level;
        this.onLevelCompleted = onLevelCompleted;
        this.onLevelFailed = onLevelFailed;
        this.player = level.getPlayer();
        this.playerController = (player != null) ? new PlayerController(player) : null;
    }

    public Level getLevel() {
        return level;
    }

    /**
     * Fait avancer la partie d'une image.
     *
     * @return false si le niveau vient de se terminer : l'action de fin a alors remplacé
     *         l'écran courant, qui ne doit plus rien faire ; true sinon.
     */
    public boolean update(float delta) {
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
            float pause = level.isCompleted() ? COMPLETION_DELAY : FAIL_DELAY;
            if (endElapsed >= pause) {
                finished = true;
                (level.isCompleted() ? onLevelCompleted : onLevelFailed).run();
                return false;
            }
        }
        return true;
    }
}
