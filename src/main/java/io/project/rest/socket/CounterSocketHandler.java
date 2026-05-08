package io.project.rest.socket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.HashSet;
import java.util.Set;

@Component
public class CounterSocketHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = new HashSet<>();

    private int count = 0;

    @Override
    public void afterConnectionEstablished(WebSocketSession session)
            throws Exception {

        sessions.add(session);

        session.sendMessage(
                new TextMessage(String.valueOf(count))
        );
    }

    @Override
    protected void handleTextMessage(WebSocketSession session,
                                     TextMessage message)
            throws Exception {

        String payload = message.getPayload();

        switch (payload) {

            case "increase":
                count++;
                break;

            case "reset":
                count = 0;
                break;
        }

        broadcast();
    }

    private void broadcast() throws Exception {

        for (WebSocketSession s : sessions) {

            if (s.isOpen()) {

                s.sendMessage(
                        new TextMessage(String.valueOf(count))
                );
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session,
                                      CloseStatus status)
            throws Exception {

        sessions.remove(session);
    }
}