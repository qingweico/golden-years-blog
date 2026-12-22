package cn.qingweico.article.inbox;

import cn.qingweico.article.inbox.InboxData.Message;
import cn.qingweico.article.inbox.InboxSocketAccess.Login;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@Component
class InboxSocket extends TextWebSocketHandler {
    static final String LOGIN = InboxSocket.class.getName() + ".login";

    private final InboxSocketAccess access;
    private final InboxService inbox;
    private final ObjectMapper json;
    private final ConcurrentMap<String, ConcurrentMap<String, WebSocketSession>> sessions = new ConcurrentHashMap<>();

    InboxSocket(InboxSocketAccess access, InboxService inbox, ObjectMapper json) {
        this.access = access;
        this.inbox = inbox;
        this.json = json;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        Login login = login(session);
        if (!access.valid(login)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        session.setTextMessageSizeLimit(16 * 1024);
        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, 5_000, 128 * 1024);
        sessions.compute(login.getUserId(), (user, current) -> {
            ConcurrentMap<String, WebSocketSession> group = current == null ? new ConcurrentHashMap<>() : current;
            group.put(safe.getId(), safe);
            return group;
        });
        send(safe, frame("ready"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession raw, TextMessage input) throws IOException {
        Login login = login(raw);
        if (!access.valid(login)) {
            raw.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        ConcurrentMap<String, WebSocketSession> group = sessions.get(login.getUserId());
        WebSocketSession session = group == null ? null : group.get(raw.getId());
        if (session == null) {
            raw.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        String clientId = "";
        try {
            JsonNode packet = json.readTree(input.getPayload());
            if (packet == null || !packet.isObject()) {
                error(session, clientId, "无效的消息格式");
                return;
            }
            String type = packet.path("type").asText();
            if ("ping".equals(type)) {
                send(session, frame("pong"));
                return;
            }
            clientId = packet.path("clientId").asText();
            if (!"send".equals(type)) {
                error(session, clientId, "不支持的消息操作");
                return;
            }
            if (!access.maySend(login.getUserId())) {
                error(session, clientId, "发送过于频繁, 请稍后再试");
                return;
            }
            Message message = inbox.send(login.getUserId(), packet.path("peer").asText(), clientId,
                    packet.path("body").asText());
            ObjectNode ack = frame("ack");
            ack.put("clientId", clientId);
            ack.set("message", json.valueToTree(message));
            send(session, ack);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            error(session, clientId, "无效的消息格式");
        } catch (IllegalArgumentException e) {
            error(session, clientId, e.getMessage());
        } catch (RuntimeException e) {
            log.warn("Inbox send unavailable: {}", e.getClass().getSimpleName());
            error(session, clientId, "消息暂时无法发送, 请稍后重试");
        }
    }

    void deliver(byte[] body) {
        try {
            JsonNode event = json.readTree(body);
            ConcurrentMap<String, WebSocketSession> group = sessions.get(event.path("viewer").asText());
            if (group == null) {
                return;
            }
            ObjectNode payload = frame(event.path("type").asText());
            if (event.has("message")) {
                payload.set("message", event.get("message"));
            }
            if (event.has("receipt")) {
                payload.set("receipt", event.get("receipt"));
            }
            for (WebSocketSession session : group.values()) {
                try {
                    if (access.valid(login(session))) {
                        send(session, payload);
                    } else {
                        session.close(CloseStatus.POLICY_VIOLATION);
                    }
                } catch (IOException | RuntimeException e) {
                    forget(session);
                    try {
                        session.close(CloseStatus.SERVER_ERROR);
                    } catch (IOException ignored) {
                        // The network may already have closed.
                    }
                }
            }
        } catch (IOException | RuntimeException e) {
            log.warn("Inbox live event could not be delivered: {}", e.getClass().getSimpleName());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        forget(session);
    }

    private void forget(WebSocketSession session) {
        Login login = login(session);
        if (login != null) {
            sessions.computeIfPresent(login.getUserId(), (user, group) -> {
                group.remove(session.getId());
                return group.isEmpty() ? null : group;
            });
        }
    }

    private Login login(WebSocketSession session) {
        return (Login) session.getAttributes().get(LOGIN);
    }

    private ObjectNode frame(String type) {
        return json.createObjectNode().put("type", type);
    }

    private void error(WebSocketSession session, String clientId, String message) throws IOException {
        send(session, frame("error").put("clientId", clientId.length() <= 36 ? clientId : "").put("error", message));
    }

    private void send(WebSocketSession session, ObjectNode frame) throws IOException {
        if (session.isOpen()) {
            session.sendMessage(new TextMessage(json.writeValueAsString(frame)));
        }
    }
}
