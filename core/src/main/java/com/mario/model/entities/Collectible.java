package com.mario.model.entities;

/**
 * Une entité que le joueur ramasse en la touchant (pièce, fruit...).
 * C'est l'objet ramassé qui sait ce que son ramassage provoque : le Level n'a
 * pas besoin de connaître chaque type, il appelle simplement collect().
 */
public interface Collectible {

    /** Applique l'effet du ramassage sur le joueur. */
    void collect(Player player);
}
