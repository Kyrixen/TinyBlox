package io.kyrixen.tinyblox.sound;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.GdxRuntimeException;

import io.kyrixen.tinyblox.Constants;
import io.kyrixen.tinyblox.utils.Logger;
import io.kyrixen.tinyblox.utils.OggAudioReader;
import io.kyrixen.tinyblox.utils.TinyIdentifier;
import io.kyrixen.tinyblox.utils.TinyIdentifier.IdentifierType;

public class MusicManager {

    // List of loaded music
    private final Map<TinyIdentifier, Music> loadedMusic = new HashMap<>();

    // List of paused music
    private final List<Music> pausedMusic = new ArrayList<>();


    // Constructor
    public MusicManager() {}


    // Load sound
    public Music load(TinyIdentifier identifier, String file) {
    
        if(identifier.getType() != IdentifierType.MUSIC) { Logger.LOGGER.error("MUSIC", "Tried to register non-music identifier type: " + identifier); return null; }

        String path = identifier.getNamespace() + "/music/" + file;

        Logger.LOGGER.debug("MUSIC", "Loading: " + path);
    
        Music musicID = null;
        try {

            com.badlogic.gdx.audio.Music asset = Gdx.audio.newMusic(Gdx.files.internal(path));
            
            if(loadedMusic.containsKey(identifier)) { Logger.LOGGER.error("MUSIC", "ID already registered!: " + identifier.toString()); return musicID; }

            musicID = new Music(identifier, asset, OggAudioReader.getDuration(Gdx.files.internal(path).read()));
            loadedMusic.put(identifier, musicID);

        } catch(GdxRuntimeException e) {
            Logger.LOGGER.error("MUSIC", "File not found: " + path);
        }

        return musicID;

    }

    // Get music
    public Music getMusic(TinyIdentifier identifier) {
    
        Music musicID = loadedMusic.get(identifier);

        if(musicID == null) { Logger.LOGGER.error("MUSIC", "Music not loaded: " + identifier.toString());  return null; }

        return musicID;
    
    }


    // Update method
    public void updateMusic() {

        for(Music music : loadedMusic.values()) {

            if(!music.getMusic().isPlaying()) continue;

            float volume = music.getVolume() * (Constants.VOLUME / 100f);
            if(music.getFadeIn() > 0f && music.getMusic().getPosition() < music.getFadeIn()) volume *= music.getMusic().getPosition() / music.getFadeIn();
            if(music.getFadeOut() > 0f && music.getMusic().getPosition() >= music.getMusicLength() - music.getFadeOut()) volume *= Math.max(0f, (music.getMusicLength() - music.getMusic().getPosition()) / music.getFadeOut());

            music.getMusic().setVolume(volume);

        }
    
    }


    // Music misc //

    public void pauseAllMusic() {
        
        for(Music music : loadedMusic.values()) {
            
            if(!music.getMusic().isPlaying()) continue;
            
            music.getMusic().pause();
            pausedMusic.add(music);

        }

    }

    public void resumeAllMusic() {

        for(Music music : pausedMusic) {
            music.getMusic().play();
        }

        pausedMusic.clear();

    }

    public void stopAllMusic() {
        for(Music music : loadedMusic.values()) {
            if(music.getMusic().isPlaying()) music.getMusic().stop();;
        }
    }


    // Load functions //


    // Load Menu music
    public void loadMenu() {

        this.load(new TinyIdentifier("tinyblox", IdentifierType.MUSIC, "joy"), "menu/Joy.ogg");

    }


    // Cleanup resources
    public void cleanup() {

        stopAllMusic();

        for(Music music : loadedMusic.values()) { music.getMusic().dispose(); }

        // Clear loaded music list
        loadedMusic.clear();

    }

}
