package io.kyrixen.tinyblox.platform;

public interface WindowHandler {

    // Listener for window focus
    void setFocusListener(FocusListener listener);

    // The two listeners methods
    interface FocusListener {
    
        // Focused
        void focusLost();
    
        // Unfocused
        void focusGained();
    
    }

}

