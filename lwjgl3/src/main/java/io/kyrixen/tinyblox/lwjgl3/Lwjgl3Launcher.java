package io.kyrixen.tinyblox.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

import io.kyrixen.tinyblox.Constants;
import io.kyrixen.tinyblox.Main;
import io.kyrixen.tinyblox.lwjgl3.desktopie.DesktopIE;
import io.kyrixen.tinyblox.lwjgl3.storage.DesktopFileManager;
import io.kyrixen.tinyblox.lwjgl3.window.DesktopWindowHandler;
import io.kyrixen.tinyblox.platform.Platform;


/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
    public static void main(String[] args) {

        // if (StartupHelper.startNewJvmIfRequired()) return; // This handles macOS support and helps on Windows.
        createApplication();
    
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new Main(), getDefaultConfiguration());
    }


    // Handles platform specific code
    private static void setupPlatform(Lwjgl3ApplicationConfiguration configuration) {
        Platform.fileManager = new DesktopFileManager();
        Platform.worldIE = new DesktopIE();
        Platform.windowHandler = new DesktopWindowHandler(configuration);
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();

        setupPlatform(configuration);

        configuration.setTitle("TinyBlox " + Constants.VERSION);
        
        configuration.useVsync(Constants.VSYNC);
        configuration.setForegroundFPS(Constants.FPS);
        configuration.setAudioConfig(16, 1024, 9);
        configuration.setWindowedMode(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        configuration.setWindowIcon("tinyblox128.png", "tinyblox64.png", "tinyblox32.png", "tinyblox16.png");

        return configuration;
    
    }

}
