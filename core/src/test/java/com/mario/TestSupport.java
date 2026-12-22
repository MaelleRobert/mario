package com.mario;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.mario.model.CollisionGrid;
import com.mario.model.TileCollision;

import java.lang.reflect.Proxy;

/** Outils partagés par les tests : petites cartes de collision et journal LibGDX muet. */
public final class TestSupport {

    public static final int TILE = 16;
    public static final float DT = 1f / 60f;

    private TestSupport() { }

    /** Carte 20 x 10 cases dont la ligne du bas (ligne 0) est solide : le sol est à y = 16. */
    public static CollisionGrid flatGround() {
        CollisionGrid grid = new CollisionGrid(20, 10, TILE);
        for (int col = 0; col < 20; col++) {
            grid.mark(col, 0, TileCollision.SOLID);
        }
        return grid;
    }

    /** Les classes testées écrivent parfois dans Gdx.app (journal) : on le remplace par un faux muet. */
    public static void silenceGdxLogging() {
        Gdx.app = (Application) Proxy.newProxyInstance(
                Application.class.getClassLoader(), new Class<?>[] {Application.class},
                (proxy, method, args) -> null);
    }
}
