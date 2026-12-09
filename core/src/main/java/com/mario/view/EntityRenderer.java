package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.mario.model.entities.Coin;
import com.mario.model.entities.Entity;
import com.mario.model.entities.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dessine les entités. L'apparence est décidée ici (vue), jamais dans Tiled :
 * un registre associe chaque type d'entité à une animation.
 * Un type sans animation enregistrée est simplement ignoré.
 *
 * L'image est ancrée sur le BAS de la hitbox de l'entité, décalée de la marge
 * transparente située sous les pieds du sprite : les pieds touchent donc le sol.
 */
public class EntityRenderer implements Disposable {

    private final SpriteBatch batch = new SpriteBatch();
    private final List<Texture> textures = new ArrayList<>();
    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();
    private final Map<String, Float> feetPadding = new HashMap<>();
    private float stateTime = 0f;

    public EntityRenderer() {
        // type, fichier, largeur/hauteur d'une image, ligne de la feuille, nb d'images,
        // durée d'une image, pixels transparents sous les pieds dans l'image
        registerAnimation(Player.TYPE, "sprites/knight.png", 32, 32, 0, 4, 0.2f, 4f); // animation "idle"
        registerAnimation(Coin.TYPE, "sprites/coin.png", 16, 16, 0, 12, 0.08f, 0f);
    }

    private void registerAnimation(String type, String file, int frameWidth, int frameHeight,
                                   int row, int frameCount, float frameDuration, float paddingBottom) {
        Texture texture = new Texture(Gdx.files.internal(file));
        textures.add(texture);
        TextureRegion[][] grid = TextureRegion.split(texture, frameWidth, frameHeight);
        TextureRegion[] frames = Arrays.copyOfRange(grid[row], 0, frameCount);
        animations.put(type, new Animation<>(frameDuration, frames));
        feetPadding.put(type, paddingBottom);
    }

    public void render(OrthographicCamera camera, List<Entity> entities, float delta) {
        stateTime += delta;
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Entity entity : entities) {
            Animation<TextureRegion> animation = animations.get(entity.getType());
            if (animation == null) {
                continue; // aucun rendu défini pour ce type
            }
            TextureRegion frame = animation.getKeyFrame(stateTime, true);
            // Centré horizontalement sur l'entité, posé sur le bas de sa hitbox.
            float x = entity.getX() - frame.getRegionWidth() / 2f;
            float y = entity.getY() - entity.getHeight() / 2f - feetPadding.get(entity.getType());
            batch.draw(frame, x, y);
        }
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        for (Texture texture : textures) {
            texture.dispose();
        }
    }
}
