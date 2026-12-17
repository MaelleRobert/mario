package com.mario.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.mario.model.entities.Coin;
import com.mario.model.entities.Entity;
import com.mario.model.entities.EntityState;
import com.mario.model.entities.Player;
import com.mario.model.entities.SlimeGreen;
import com.mario.model.entities.SlimePurple;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Dessine les entités. L'apparence est décidée ici (vue), jamais dans Tiled :
 * un registre associe chaque (type d'entité, état) à une animation.
 * Si un état n'a pas d'animation, on retombe sur IDLE ; sans animation du tout,
 * l'entité n'est pas dessinée.
 */
public class EntityRenderer implements Disposable {

    private final SpriteBatch batch = new SpriteBatch();
    private final List<SpriteSheet> sheets = new ArrayList<>();
    private final Map<String, Map<EntityState, Animation<TextureRegion>>> animations = new HashMap<>();
    private final Map<String, Float> feetPadding = new HashMap<>();
    private final Set<String> spritesFacingLeft = new HashSet<>(); // images dessinées vers la gauche
    private float stateTime = 0f;

    public EntityRenderer() {
        // Chevalier : images de 32x32 ; 4 px transparents sous ses pieds dans l'image.
        SpriteSheet knight = addSheet("sprites/knight.png", 32, 32);
        setFeetPadding(Player.TYPE, 4f);
        register(Player.TYPE, EntityState.IDLE, knight.animation(0, 0, 4, 0.2f));
        register(Player.TYPE, EntityState.RUN, knight.animation(2, 0, 8, 0.08f));
        register(Player.TYPE, EntityState.JUMP, knight.animation(2, 2, 1, 1f)); // une seule image

        // Pièce : images de 16x16, pas de marge sous les pieds.
        SpriteSheet coin = addSheet("sprites/coin.png", 16, 16);
        setFeetPadding(Coin.TYPE, 0f);
        register(Coin.TYPE, EntityState.IDLE, coin.animation(0, 0, 12, 0.08f));

        // Slime vert : images de 24x24, pieds tout en bas, dessiné vers la gauche.
        // La ligne 1 de la feuille forme une boucle d'écrasement ; elle sert à tous les états.
        SpriteSheet slime = addSheet("sprites/slime_green.png", 24, 24);
        setFeetPadding(SlimeGreen.TYPE, 0f);
        spritesFacingLeft.add(SlimeGreen.TYPE);
        register(SlimeGreen.TYPE, EntityState.IDLE, slime.animation(1, 0, 4, 0.15f));

        // Slime violet : même feuille que le vert, autres couleurs.
        SpriteSheet purple = addSheet("sprites/slime_purple.png", 24, 24);
        setFeetPadding(SlimePurple.TYPE, 0f);
        spritesFacingLeft.add(SlimePurple.TYPE);
        register(SlimePurple.TYPE, EntityState.IDLE, purple.animation(1, 0, 4, 0.15f));
    }

    private SpriteSheet addSheet(String file, int frameWidth, int frameHeight) {
        SpriteSheet sheet = new SpriteSheet(file, frameWidth, frameHeight);
        sheets.add(sheet);
        return sheet;
    }

    private void register(String type, EntityState state, Animation<TextureRegion> animation) {
        Map<EntityState, Animation<TextureRegion>> byState = animations.get(type);
        if (byState == null) {
            byState = new EnumMap<>(EntityState.class);
            animations.put(type, byState);
        }
        byState.put(state, animation);
    }

    /** Pixels transparents sous les pieds dans l'image : sert à poser les pieds sur le sol. */
    private void setFeetPadding(String type, float padding) {
        feetPadding.put(type, padding);
    }

    public void render(OrthographicCamera camera, List<Entity> entities, float delta) {
        stateTime += delta;
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Entity entity : entities) {
            Animation<TextureRegion> animation = findAnimation(entity);
            if (animation == null) {
                continue; // aucun rendu défini pour ce type
            }
            drawFrame(entity, animation.getKeyFrame(stateTime, true));
        }
        batch.end();
    }

    private Animation<TextureRegion> findAnimation(Entity entity) {
        Map<EntityState, Animation<TextureRegion>> byState = animations.get(entity.getType());
        if (byState == null) {
            return null;
        }
        Animation<TextureRegion> animation = byState.get(entity.getState());
        return animation != null ? animation : byState.get(EntityState.IDLE);
    }

    private void drawFrame(Entity entity, TextureRegion frame) {
        float w = frame.getRegionWidth();
        float h = frame.getRegionHeight();
        // L'image est centrée sur l'entité en X, et posée sur le bas de sa hitbox en Y.
        float x = entity.getX() - w / 2f;
        float y = entity.getY() - entity.getHeight() / 2f - feetPadding.get(entity.getType());
        boolean spriteFacesRight = !spritesFacingLeft.contains(entity.getType());
        if (entity.isFacingRight() == spriteFacesRight) {
            batch.draw(frame, x, y, w, h);
        } else {
            batch.draw(frame, x + w, y, -w, h); // largeur négative = image retournée
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        for (SpriteSheet sheet : sheets) {
            sheet.dispose();
        }
    }
}
