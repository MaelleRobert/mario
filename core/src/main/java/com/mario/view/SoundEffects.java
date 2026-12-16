package com.mario.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import com.mario.model.LevelListener;
import com.mario.model.entities.Coin;
import com.mario.model.entities.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Joue un son quand le niveau signale un ramassage. Même principe que EntityRenderer :
 * un registre type d'entité -> son. Un type sans son enregistré est simplement muet.
 */
public class SoundEffects implements LevelListener, Disposable {

    private final Map<String, Sound> collectSounds = new HashMap<>();
    private final Sound hurtSound = Gdx.audio.newSound(Gdx.files.internal("sounds/hurt.wav"));

    public SoundEffects() {
        collectSounds.put(Coin.TYPE, Gdx.audio.newSound(Gdx.files.internal("sounds/coin.wav")));
    }

    @Override
    public void onEntityCollected(Entity entity) {
        Sound sound = collectSounds.get(entity.getType());
        if (sound != null) {
            sound.play();
        }
    }

    @Override
    public void onPlayerHurt() {
        hurtSound.play();
    }

    @Override
    public void dispose() {
        hurtSound.dispose();
        for (Sound sound : collectSounds.values()) {
            sound.dispose();
        }
    }
}
