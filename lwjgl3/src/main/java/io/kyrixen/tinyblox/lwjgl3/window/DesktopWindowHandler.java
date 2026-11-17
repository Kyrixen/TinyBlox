package io.kyrixen.tinyblox.lwjgl3.window;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowAdapter;

import io.kyrixen.tinyblox.platform.WindowHandler;

public class DesktopWindowHandler implements WindowHandler {

    private FocusListener listener;


    public DesktopWindowHandler(Lwjgl3ApplicationConfiguration config) {

        config.setWindowListener(new Lwjgl3WindowAdapter() {

            @Override
            public void focusLost() {
                if(listener != null) listener.focusLost();
            }

            @Override
            public void focusGained() {
                if(listener != null) listener.focusGained();
            }

        });

    }

    
    @Override
    public void setFocusListener(FocusListener listener) {
        this.listener = listener;
    }

}
