package com.mario.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mario.model.entities.Player;

/**
 * Traduit le clavier en ordres donnés au joueur.
 * Déplacement : flèches ou Q/D. Saut : espace, flèche haut ou Z.
 */
public class PlayerController {

    private final Player player;

    public PlayerController(Player player) {
        this.player = player;
    }

    public void update() {
        int direction = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.Q)) {
            direction -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            direction += 1;
        }
        player.setMoveDirection(direction);

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
            || Gdx.input.isKeyJustPressed(Input.Keys.UP)
            || Gdx.input.isKeyJustPressed(Input.Keys.Z)) {
            player.requestJump();
        }
    }
}
