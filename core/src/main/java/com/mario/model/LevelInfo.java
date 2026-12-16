package com.mario.model;

/**
 * Informations "de mise en scène" d'un niveau, écrites dans les propriétés de la carte Tiled :
 * textes d'introduction et de fin, musique, niveau suivant. Une valeur absente vaut null.
 */
public class LevelInfo {

    private final String introText;
    private final String outroText;
    private final String musicPath;
    private final String nextMap;

    public LevelInfo(String introText, String outroText, String musicPath, String nextMap) {
        this.introText = introText;
        this.outroText = outroText;
        this.musicPath = musicPath;
        this.nextMap = nextMap;
    }

    /** Texte affiché sur écran noir avant le niveau (null = pas d'écran d'introduction). */
    public String getIntroText() {
        return introText;
    }

    /** Texte affiché après la réussite du niveau (null = aucun). */
    public String getOutroText() {
        return outroText;
    }

    /** Chemin de la musique, relatif au dossier assets (null = pas de musique). */
    public String getMusicPath() {
        return musicPath;
    }

    /** Chemin de la carte suivante, relatif au dossier assets (null = dernier niveau). */
    public String getNextMap() {
        return nextMap;
    }
}
