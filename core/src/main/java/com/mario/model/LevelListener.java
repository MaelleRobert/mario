package com.mario.model;

import com.mario.model.entities.Entity;

/**
 * Observateur des événements du niveau (patron Observer).
 * Le modèle prévient ses écouteurs sans connaître la vue : c'est l'écouteur
 * (son, effets, interface...) qui décide quoi faire.
 */
public interface LevelListener {

    /** Appelé quand le joueur vient de ramasser une entité. */
    void onEntityCollected(Entity entity);

    /** Appelé quand le joueur touche un danger : le niveau est perdu. */
    void onPlayerHurt();
}
