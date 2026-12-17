package com.mario.model;

import com.mario.model.entities.Collectible;
import com.mario.model.entities.Chaser;
import com.mario.model.entities.Entity;
import com.mario.model.entities.Hazard;
import com.mario.model.entities.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Données logiques d'un niveau : dimensions, collisions et entités.
 * Aucune dépendance au dessin.
 */
public class Level {

    private static final float VOID_DEPTH = 64f; // sous le bas de la carte : c'est le vide

    private final int widthInTiles;
    private final int heightInTiles;
    private final int tileSize;
    private final CollisionGrid collisions;
    private final int coinsRequired;
    private final LevelInfo info;
    private final List<Entity> entities;
    private final List<LevelListener> listeners = new ArrayList<>();
    private boolean failed = false;

    public Level(int widthInTiles, int heightInTiles, int tileSize,
                 CollisionGrid collisions, int coinsRequired, LevelInfo info,
                 List<Entity> entities) {
        this.widthInTiles = widthInTiles;
        this.heightInTiles = heightInTiles;
        this.tileSize = tileSize;
        this.collisions = collisions;
        this.coinsRequired = coinsRequired;
        this.info = info;
        this.entities = new ArrayList<>(entities);
        giveTargetToChasers();
    }

    /** Les poursuivants (slimes violets...) ont le joueur pour cible. */
    private void giveTargetToChasers() {
        Player player = getPlayer();
        if (player == null) {
            return;
        }
        for (Entity entity : this.entities) {
            if (entity instanceof Chaser) {
                ((Chaser) entity).setTarget(player);
            }
        }
    }

    public void addListener(LevelListener listener) {
        listeners.add(listener);
    }

    public void update(float delta) {
        if (failed) {
            return; // niveau perdu : tout est figé en attendant le redémarrage
        }
        for (Entity entity : entities) {
            entity.update(delta, collisions);
        }
        collectItems();
        checkHazards();
        // Retrait après les boucles : supprimer pendant un parcours casserait l'itération.
        entities.removeIf(Entity::isRemoved);
    }

    /** Fait ramasser au joueur tout objet ramassable qu'il touche. */
    private void collectItems() {
        Player player = getPlayer();
        if (player == null) {
            return;
        }
        for (Entity entity : entities) {
            if (entity instanceof Collectible && !entity.isRemoved() && entity.overlaps(player)) {
                ((Collectible) entity).collect(player);
                for (LevelListener listener : listeners) {
                    listener.onEntityCollected(entity);
                }
            }
        }
    }

    /** Le niveau est perdu si le joueur tombe dans le vide ou touche un danger (slime...). */
    private void checkHazards() {
        Player player = getPlayer();
        if (player == null) {
            return;
        }
        if (player.getY() < -VOID_DEPTH) {
            fail();
            return;
        }
        for (Entity entity : entities) {
            if (entity instanceof Hazard && entity.overlaps(player)) {
                fail();
                return;
            }
        }
    }

    private void fail() {
        failed = true;
        for (LevelListener listener : listeners) {
            listener.onPlayerHurt();
        }
    }

    /** Vrai si le joueur est tombé dans le vide ou a été touché : il perd ses pièces et le niveau recommence. */
    public boolean isFailed() {
        return failed;
    }

    public float getWidthInPixels() {
        return widthInTiles * tileSize;
    }

    public float getHeightInPixels() {
        return heightInTiles * tileSize;
    }

    public int getTileSize() {
        return tileSize;
    }

    /** Nombre de pièces à récupérer pour réussir le niveau. */
    public int getCoinsRequired() {
        return coinsRequired;
    }

    public LevelInfo getInfo() {
        return info;
    }

    /** Vrai quand le joueur a récupéré toutes les pièces demandées. */
    public boolean isCompleted() {
        Player player = getPlayer();
        return player != null && coinsRequired > 0 && player.getCoins() >= coinsRequired;
    }

    public CollisionGrid getCollisions() {
        return collisions;
    }

    public List<Entity> getEntities() {
        return Collections.unmodifiableList(entities);
    }

    /** Le joueur du niveau, ou null si la carte n'en contient pas. */
    public Player getPlayer() {
        for (Entity entity : entities) {
            if (entity instanceof Player) {
                return (Player) entity;
            }
        }
        return null;
    }
}
