package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.mario.model.entities.EntityState;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Bibliothèque d'apparences : lit un fichier JSON qui décrit, pour chaque type d'entité,
 * sa feuille de sprites et ses animations par état. Ajouter l'apparence d'un nouvel
 * ennemi se fait donc dans le JSON, sans modifier le code de rendu.
 *
 * Format d'une entrée (la clé est le type de l'entité, comme dans Tiled) :
 *   sheet, frameWidth, frameHeight : feuille de sprites et taille d'une image ;
 *   feetPadding (facultatif)       : pixels transparents sous les pieds dans l'image ;
 *   facesLeft (facultatif)         : true si l'image regarde vers la gauche ;
 *   animations                     : pour chaque état (IDLE, RUN, JUMP) : row, firstFrame
 *                                    (facultatif), frameCount, frameDuration.
 */
public class SpriteLibrary implements Disposable {

    private final Map<String, SpriteSheet> sheets = new HashMap<>();
    private final Map<String, Map<EntityState, Animation<TextureRegion>>> animations = new HashMap<>();
    private final Map<String, Float> feetPadding = new HashMap<>();
    private final Set<String> facingLeft = new HashSet<>();

    public SpriteLibrary(String jsonPath) {
        JsonValue root = new JsonReader().parse(Gdx.files.internal(jsonPath));
        for (JsonValue entry = root.child; entry != null; entry = entry.next) {
            try {
                load(entry);
            } catch (RuntimeException e) {
                // Une entrée invalide n'empêche pas le jeu : cette entité ne sera juste pas dessinée.
                Gdx.app.error("SpriteLibrary", "Entrée '" + entry.name + "' invalide : " + e.getMessage());
            }
        }
    }

    private void load(JsonValue entry) {
        String type = entry.name;
        SpriteSheet sheet = sheetFor(entry.getString("sheet"),
            entry.getInt("frameWidth"), entry.getInt("frameHeight"));

        JsonValue states = entry.get("animations");
        if (states == null) {
            throw new IllegalArgumentException("aucune animation");
        }
        Map<EntityState, Animation<TextureRegion>> byState = new EnumMap<>(EntityState.class);
        for (JsonValue a = states.child; a != null; a = a.next) {
            EntityState state = EntityState.valueOf(a.name); // le nom doit être un état connu
            byState.put(state, sheet.animation(
                a.getInt("row"), a.getInt("firstFrame", 0),
                a.getInt("frameCount"), a.getFloat("frameDuration")));
        }

        animations.put(type, byState);
        feetPadding.put(type, entry.getFloat("feetPadding", 0f));
        if (entry.getBoolean("facesLeft", false)) {
            facingLeft.add(type);
        }
    }

    /** Une même feuille n'est chargée qu'une fois, même partagée par plusieurs types. */
    private SpriteSheet sheetFor(String file, int frameWidth, int frameHeight) {
        String key = file + ":" + frameWidth + "x" + frameHeight;
        SpriteSheet sheet = sheets.get(key);
        if (sheet == null) {
            sheet = new SpriteSheet(file, frameWidth, frameHeight);
            sheets.put(key, sheet);
        }
        return sheet;
    }

    /**
     * Animation du type pour l'état donné ; à défaut, celle de l'état IDLE ;
     * null si le type n'a aucune apparence définie.
     */
    public Animation<TextureRegion> getAnimation(String type, EntityState state) {
        Map<EntityState, Animation<TextureRegion>> byState = animations.get(type);
        if (byState == null) {
            return null;
        }
        Animation<TextureRegion> animation = byState.get(state);
        return animation != null ? animation : byState.get(EntityState.IDLE);
    }

    /** Pixels transparents sous les pieds dans l'image : sert à poser les pieds sur le sol. */
    public float getFeetPadding(String type) {
        Float padding = feetPadding.get(type);
        return padding != null ? padding : 0f;
    }

    /** Vrai si l'image de ce type est dessinée vers la gauche (la vue la retourne alors). */
    public boolean isFacingLeft(String type) {
        return facingLeft.contains(type);
    }

    @Override
    public void dispose() {
        for (SpriteSheet sheet : sheets.values()) {
            sheet.dispose();
        }
    }
}
