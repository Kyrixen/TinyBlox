package io.kyrixen.tinyblox.platform;

public interface AudioChecker {

    // Checks sound file duration in seconds
    public float getSoundDuration(String path);

    // Checks music file duration in seconds
    public float getMusicDuration(String path);

}