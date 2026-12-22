package cn.qingweico.article.inbox;

import cn.qingweico.article.inbox.InboxSocketAccess.Login;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Configuration
@EnableWebSocket
class InboxSocketConfig implements WebSocketConfigurer {
    private final InboxSocket socket;
    private final InboxSocketAccess access;

    InboxSocketConfig(InboxSocket socket, InboxSocketAccess access) {
        this.socket = socket;
        this.access = access;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // A one-use ticket is bound to the origin that requested it.
        registry.addHandler(socket, "/inbox/socket").addInterceptors(new HandshakeInterceptor() {
            @Override
            public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                           WebSocketHandler handler, Map<String, Object> attributes) {
                String ticket = UriComponentsBuilder.fromUri(request.getURI()).build().getQueryParams().getFirst("ticket");
                Login login = access.consume(ticket, request.getHeaders().getOrigin());
                if (login == null) {
                    response.setStatusCode(HttpStatus.UNAUTHORIZED);
                    return false;
                }
                attributes.put(InboxSocket.LOGIN, login);
                return true;
            }

            @Override
            public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                       WebSocketHandler handler, Exception error) {
            }
        }).setAllowedOrigins("*");
    }

    @Bean
    RedisMessageListenerContainer inboxRedisListener(RedisConnectionFactory factory) {
        RedisMessageListenerContainer listener = new RedisMessageListenerContainer();
        listener.setConnectionFactory(factory);
        listener.addMessageListener((message, pattern) -> socket.deliver(message.getBody()), new ChannelTopic(InboxEvents.TOPIC));
        return listener;
    }
}
