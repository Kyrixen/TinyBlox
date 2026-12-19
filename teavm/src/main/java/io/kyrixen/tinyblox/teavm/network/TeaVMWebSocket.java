package io.kyrixen.tinyblox.teavm.network;

import com.github.czyzby.websocket.impl.AbstractWebSocket;
import com.github.czyzby.websocket.data.WebSocketState;

import org.teavm.jso.dom.events.Event;
import org.teavm.jso.dom.events.MessageEvent;
import org.teavm.jso.typedarrays.ArrayBuffer;
import org.teavm.jso.typedarrays.Uint8Array;
import org.teavm.jso.websocket.WebSocket;


public class TeaVMWebSocket extends AbstractWebSocket {

    // Connection field
    private WebSocket socket;


    // Constructor
    public TeaVMWebSocket(String url) {
        super(url);
    }


    // Overrides //

    @Override
    public void connect() {
        
        socket = new WebSocket(this.getUrl());
        socket.setBinaryType("arraybuffer");

        socket.onOpen(event -> this.postOpenEvent());
        socket.onClose(event -> this.postCloseEvent(event.getCode(), event.getReason()));

        socket.onMessage(this::onMessage);
        socket.onError(this::onError);
    
    }

    @Override
    public void close(int code, String reason) {
        if(socket != null) socket.close(code, reason);
    }


    @Override
    public WebSocketState getState() {
        if(socket == null) return WebSocketState.CLOSED;
        return WebSocketState.getById(socket.getReadyState());
    }


    // Senders //

    @Override
    protected void sendBinary(byte[] packet) throws Exception {
        Uint8Array data = new Uint8Array(packet.length);
        data.set(packet);
        socket.send(data);
    }

    @Override
    protected void sendString(String packet) throws Exception {
        socket.send(packet);
    }


    // Recievers //

    private void onMessage(MessageEvent event) {
    
        if(event.getDataAsString() != null) this.postMessageEvent(event.getDataAsString());
        else {
            
            ArrayBuffer buffer = event.getDataAsArray();
            Uint8Array data = new Uint8Array(buffer);

            byte[] packet = new byte[data.getLength()];
            for(int i = 0; i < packet.length; i++) { packet[i] = (byte) data.get(i); }

            this.postMessageEvent(packet);

        }
        
    }

    private void onError(Event event) {
        this.postErrorEvent(new RuntimeException("Web websocket error!"));
    }

}