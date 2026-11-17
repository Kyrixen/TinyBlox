package io.kyrixen.tinyblox.sound;

import java.util.Objects;

import io.kyrixen.tinyblox.utils.Experimental;
import io.kyrixen.tinyblox.utils.TinyIdentifier;


@Experimental(since = "dev-3", reason = "New style of API")
public class Music {

    // Music vars //

    private float fadeIn = 0f;
    private float fadeOut = 0f;
    private float volume = 1f;

    private final float musicLength;
    private final TinyIdentifier musicID;
    private final com.badlogic.gdx.audio.Music music;


    // Constructor
    public Music(TinyIdentifier musicID, com.badlogic.gdx.audio.Music music, float musicLength) {
        this.musicID = musicID;
        this.music = music;
        this.musicLength = musicLength;
    }


    // Setters //

    public Music fadeIn(float fadeIn) {
        if(fadeIn >= 0f && fadeIn < musicLength) this.fadeIn = fadeIn;
        return this;
    }

    public Music fadeOut(float fadeOut) {
        if(fadeOut >= 0f && fadeOut < musicLength) this.fadeOut = fadeOut;
        return this;
    }


    public Music volume(float volume) {
        if(volume < 0f || volume > 1f) return this;
        this.volume = volume;
        return this;
    }


    // Getters //

    public float getFadeIn() { return this.fadeIn; }
    public float getFadeOut() { return this.fadeOut; }

    public float getVolume() { return volume; }

    public float getMusicLength() { return this.musicLength; }
    public TinyIdentifier getMusicID() { return this.musicID; }
    public com.badlogic.gdx.audio.Music getMusic() { return this.music; }


    // Overrides //

    @Override
    public String toString() {
        return "Music {" + "id=" + musicID + ", volume=" + getVolume() + ", fadeIn=" + fadeIn + ", fadeOut=" + fadeOut + "}";
    }

    @Override
    public boolean equals(Object o) {
        
        if(o == null) return false;
        if(!(o instanceof Music)) return false;

        Music other = (Music) o;

        return musicID.equals(other.musicID);

    }

    @Override
    public int hashCode() {
        return Objects.hash(musicID, musicLength);
    }

}