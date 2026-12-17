package com.mario.model.entities;

/**
 * Une entité qui a besoin de connaître une cible (le joueur) pour la suivre.
 * Le niveau lui donne sa cible une fois toutes les entités créées.
 */
public interface Chaser {

    void setTarget(Entity target);
}
