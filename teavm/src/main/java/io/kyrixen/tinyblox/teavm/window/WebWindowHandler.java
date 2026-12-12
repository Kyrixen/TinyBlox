package io.kyrixen.tinyblox.teavm.window;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

import io.kyrixen.tinyblox.platform.WindowHandler;

public class WebWindowHandler implements WindowHandler {

    private FocusListener listener;
    private boolean focused;

    private final EventCallback callback = this::updateFocus;


    public WebWindowHandler() {}


    @Override
    public void setFocusListener(FocusListener listener) {

        this.listener = listener;
        focused = isFocused();

        registerEvents(callback);
        if(!focused && listener != null) listener.focusLost();

    }

    private void updateFocus() {

        boolean newFocus = isFocused();
        if(newFocus == focused) return;

        focused = newFocus;
        if(listener == null) return;

        if(focused) listener.focusGained();
        else listener.focusLost();

    }


    @JSFunctor
    private interface EventCallback extends JSObject {
        void run();
    }

    @JSBody(params = "callback", script =
        "window.addEventListener('blur', callback);" +
        "window.addEventListener('focus', callback);" +
        "document.addEventListener('visibilitychange', callback);"
    )
    private static native void registerEvents(EventCallback callback);

    @JSBody(script =
        "return document.visibilityState === 'visible' && document.hasFocus();"
    )
    private static native boolean isFocused();

}
