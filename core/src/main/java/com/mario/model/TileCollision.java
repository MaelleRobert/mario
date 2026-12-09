package com.mario.model;

/**
 * Comportement d'une case vis-à-vis des collisions.
 * L'ordre compte : une case plus "forte" l'emporte quand deux calques se superposent.
 */
public enum TileCollision {
    NONE("none"),
    /** Plateforme : on se pose dessus, mais on la traverse par en dessous et sur les côtés. */
    ONE_WAY("one_way"),
    /** Solide de tous les côtés. */
    SOLID("solid");

    private final String tiledName;

    TileCollision(String tiledName) {
        this.tiledName = tiledName;
    }

    /** Valeur écrite dans la propriété "collision" d'un calque Tiled. */
    public String getTiledName() {
        return tiledName;
    }

    /** Renvoie la constante correspondant au texte Tiled, ou null si inconnu. */
    public static TileCollision fromTiledName(String name) {
        for (TileCollision value : values()) {
            if (value.tiledName.equals(name)) {
                return value;
            }
        }
        return null;
    }
}
