package com.github.czyzby.websocket;

import io.kyrixen.tinyblox.teavm.network.TeaVMWebSocket;

public final class TeaVMWebSocketRegistration {

    // We dont need to instanciate this
    private TeaVMWebSocketRegistration() {}


    // Registration method
    public static void register() {        
        WebSockets.FACTORY = TeaVMWebSocket::new;
    }

}