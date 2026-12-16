package com.mario.tiled;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.mario.model.CollisionGrid;
import com.mario.model.Level;
import com.mario.model.LevelInfo;
import com.mario.model.SpawnPoint;
import com.mario.model.TileCollision;
import com.mario.model.entities.Coin;
import com.mario.model.entities.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Seule classe qui connaît le format Tiled : elle lit le .tmx et fabrique un Level.
 *
 * Convention (le "contrat" avec Tiled) :
 *  - un calque d'objets nommé "entities" ; chaque objet a un champ Class/Type
 *    ("player", "coin", ...), sa position est celle de son point, et ses propriétés
 *    personnalisées (ex. "speed") sont transmises à la factory ;
 *  - tout calque de tuiles ayant une propriété "collision" ("solid" ou "one_way")
 *    rend ses tuiles solides ; un calque sans cette propriété est purement décoratif ;
 *  - propriétés de la CARTE (toutes facultatives) :
 *      coins_required (int) : objectif de pièces, par défaut toutes celles posées sur la carte ;
 *      intro_text / outro_text (string) : textes avant / après le niveau ("\n" = retour à la ligne) ;
 *      music (string) : chemin de la musique, relatif à assets (ex. music/desert.mp3) ;
 *      next_map (string) : chemin de la carte suivante (ex. maps/niveau2.tmx).
 */
public class TiledMapLoader {

    private static final String ENTITIES_LAYER = "entities";
    private static final String COLLISION_PROPERTY = "collision";

    private final TmxMapLoader loader = new TmxMapLoader();
    private final TiledEntityFactory factory = new TiledEntityFactory();

    /** Charge le fichier .tmx (l'appelant devient responsable de dispose()). */
    public TiledMap loadMap(String path) {
        return loader.load(path);
    }

    /** Extrait de la carte les informations utiles à la logique du jeu. */
    public Level buildLevel(TiledMap map) {
        MapProperties props = map.getProperties();
        int width = props.get("width", Integer.class);
        int height = props.get("height", Integer.class);
        int tileSize = props.get("tilewidth", Integer.class);

        CollisionGrid collisions = buildCollisionGrid(map, width, height, tileSize);
        List<Entity> entities = createEntities(map);
        int coinsRequired = readCoinsRequired(props, entities);
        return new Level(width, height, tileSize, collisions, coinsRequired, readInfo(props), entities);
    }

    private LevelInfo readInfo(MapProperties props) {
        return new LevelInfo(
            readText(props, "intro_text"),
            readText(props, "outro_text"),
            readString(props, "music"),
            readString(props, "next_map"));
    }

    /** Valeur texte d'une propriété, ou null si elle est absente ou vide. */
    private String readString(MapProperties props, String key) {
        String value = props.get(key, String.class);
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }

    /** Comme readString, en transformant les "\n" écrits dans Tiled en vrais retours à la ligne. */
    private String readText(MapProperties props, String key) {
        String value = readString(props, key);
        return value == null ? null : value.replace("\\n", "\n");
    }

    private int readCoinsRequired(MapProperties mapProperties, List<Entity> entities) {
        Integer configured = mapProperties.get("coins_required", Integer.class);
        if (configured != null) {
            return configured;
        }
        int total = 0;
        for (Entity entity : entities) {
            if (entity instanceof Coin) {
                total++;
            }
        }
        return total;
    }

    // ---------- collisions ----------

    private CollisionGrid buildCollisionGrid(TiledMap map, int width, int height, int tileSize) {
        CollisionGrid grid = new CollisionGrid(width, height, tileSize);
        for (MapLayer layer : map.getLayers()) {
            if (!(layer instanceof TiledMapTileLayer)) {
                continue;
            }
            String value = layer.getProperties().get(COLLISION_PROPERTY, String.class);
            if (value == null) {
                continue; // calque décoratif
            }
            TileCollision collision = TileCollision.fromTiledName(value);
            if (collision == null) {
                Gdx.app.error("TiledMapLoader", "Valeur de collision inconnue '" + value
                    + "' sur le calque '" + layer.getName() + "'");
                continue;
            }
            int marked = markLayer(grid, (TiledMapTileLayer) layer, collision);
            Gdx.app.log("COLLISIONS", layer.getName() + " : " + marked + " cases " + value);
        }
        return grid;
    }

    private int markLayer(CollisionGrid grid, TiledMapTileLayer layer, TileCollision collision) {
        int count = 0;
        for (int col = 0; col < layer.getWidth(); col++) {
            for (int row = 0; row < layer.getHeight(); row++) {
                TiledMapTileLayer.Cell cell = layer.getCell(col, row); // ligne 0 = bas de la carte
                if (cell != null && cell.getTile() != null) {
                    grid.mark(col, row, collision);
                    count++;
                }
            }
        }
        return count;
    }

    // ---------- entités ----------

    private List<Entity> createEntities(TiledMap map) {
        List<Entity> entities = new ArrayList<>();
        for (SpawnPoint spawn : readSpawnPoints(map)) {
            Entity entity = factory.create(spawn);
            if (entity != null) {
                entities.add(entity);
            }
        }
        return entities;
    }

    private List<SpawnPoint> readSpawnPoints(TiledMap map) {
        List<SpawnPoint> result = new ArrayList<>();
        MapLayer layer = map.getLayers().get(ENTITIES_LAYER);
        if (layer == null) {
            Gdx.app.error("TiledMapLoader", "Calque '" + ENTITIES_LAYER + "' introuvable");
            return result;
        }

        for (MapObject object : layer.getObjects()) {
            MapProperties p = object.getProperties();
            String type = readType(p);
            Float x = p.get("x", Float.class);
            Float y = p.get("y", Float.class);
            if (type == null || x == null || y == null) {
                Gdx.app.error("TiledMapLoader", "Objet ignoré (type/x/y manquant) : " + object.getName());
                continue;
            }
            result.add(new SpawnPoint(type, x, y, copyProperties(p)));
        }
        return result;
    }

    private Map<String, Object> copyProperties(MapProperties p) {
        Map<String, Object> copy = new HashMap<>();
        Iterator<String> keys = p.getKeys();
        while (keys.hasNext()) {
            String key = keys.next();
            copy.put(key, p.get(key));
        }
        return copy;
    }

    /** Selon la version, LibGDX expose le champ Class de Tiled sous "type" ou "class". */
    private String readType(MapProperties p) {
        String type = p.get("type", String.class);
        return type != null ? type : p.get("class", String.class);
    }
}
