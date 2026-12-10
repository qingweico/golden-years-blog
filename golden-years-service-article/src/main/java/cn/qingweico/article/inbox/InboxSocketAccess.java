package cn.qingweico.article.inbox;

import cn.qingweico.global.RedisConst;
import cn.qingweico.util.JwtUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Component
class InboxSocketAccess {
    private static final String TICKET_PREFIX = "gy:portal:inbox:ticket:";
    private static final Pattern TICKET = Pattern.compile("[a-f0-9-]{36}");
    private static final DefaultRedisScript<String> TAKE_TICKET = new DefaultRedisScript<>(
            "local ticket = redis.call('GET', KEYS[1]); "
                    + "if ticket then redis.call('DEL', KEYS[1]); end; return ticket", String.class);
    private static final DefaultRedisScript<Long> SEND_LIMIT = new DefaultRedisScript<>(
            "local total = redis.call('INCR', KEYS[1]); "
                    + "if total == 1 then redis.call('EXPIRE', KEYS[1], 10); end; return total", Long.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper json;

    InboxSocketAccess(StringRedisTemplate redis, ObjectMapper json) {
        this.redis = redis;
        this.json = json;
    }

    String issue(String userId, String token, String origin) {
        String ticket = UUID.randomUUID().toString();
        try {
            redis.opsForValue().set(TICKET_PREFIX + ticket,
                    json.writeValueAsString(Arrays.asList(userId, token, origin)), 30, TimeUnit.SECONDS);
            return ticket;
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException("无法建立消息连接", e);
        }
    }

    Login consume(String ticket, String origin) {
        if (ticket == null || !TICKET.matcher(ticket).matches()) {
            return null;
        }
        String value = redis.execute(TAKE_TICKET, Collections.singletonList(TICKET_PREFIX + ticket));
        if (value == null) {
            return null;
        }
        try {
            JsonNode fields = json.readTree(value);
            Login login = new Login(fields.path(0).asText(), fields.path(1).asText());
            String actualOrigin = origin == null ? "" : origin;
            return actualOrigin.equals(fields.path(2).asText()) && valid(login) ? login : null;
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            return null;
        }
    }

    boolean valid(Login login) {
        return login != null && !login.getUserId().isEmpty() && !login.getToken().isEmpty()
                && login.getToken().equals(redis.opsForValue().get(RedisConst.REDIS_USER_TOKEN + ":" + login.getUserId()))
                && JwtUtils.parseJwt(login.getToken()) != null;
    }

    boolean maySend(String userId) {
        Long count = redis.execute(SEND_LIMIT, Collections.singletonList("gy:portal:inbox:send:" + userId));
        return count != null && count <= 25;
    }

    @Value
    static class Login {
        String userId;
        String token;
    }
}
