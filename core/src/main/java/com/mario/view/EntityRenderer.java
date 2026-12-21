package com.mario.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.mario.model.entities.Entity;

import java.util.List;

/**
 * Dessine les entités. L'apparence de chaque type (feuille, animations par état) vient du
 * fichier config/entities.json, chargé par SpriteLibrary : ici, on ne fait que dessiner.
 * Un type sans apparence définie n'est simplement pas dessiné.
 */
public class EntityRenderer implements Disposable {

    private static final String SPRITES_CONFIG = "config/entities.json";

    private final SpriteBatch batch = new SpriteBatch();
    private final SpriteLibrary sprites = new SpriteLibrary(SPRITES_CONFIG);
    private float stateTime = 0f;

    public void render(OrthographicCamera camera, List<Entity> entities, float delta) {
        stateTime += delta;
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Entity entity : entities) {
            Animation<TextureRegion> animation = sprites.getAnimation(entity.getType(), entity.getState());
            if (animation == null) {
                continue; // aucune apparence définie pour ce type
            }
            drawFrame(entity, animation.getKeyFrame(stateTime, true));
        }
        batch.end();
    }

    private void drawFrame(Entity entity, TextureRegion frame) {
        float w = frame.getRegionWidth();
        float h = frame.getRegionHeight();
        // L'image est centrée sur l'entité en X, et posée sur le bas de sa hitbox en Y.
        float x = entity.getX() - w / 2f;
        float y = entity.getY() - entity.getHeight() / 2f - sprites.getFeetPadding(entity.getType());

        boolean spriteFacesRight = !sprites.isFacingLeft(entity.getType());
        if (entity.isFacingRight() == spriteFacesRight) {
            batch.draw(frame, x, y, w, h);
        } else {
            batch.draw(frame, x + w, y, -w, h); // largeur négative = image retournée
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        sprites.dispose();
    }
}
