package cn.qingweico.article.inbox;

import cn.qingweico.article.inbox.InboxData.Message;
import cn.qingweico.article.inbox.InboxData.ReadReceipt;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
class InboxEvents {
    static final String TOPIC = "gy:portal:inbox:events";

    private final StringRedisTemplate redis;
    private final ObjectMapper json;

    InboxEvents(StringRedisTemplate redis, ObjectMapper json) {
        this.redis = redis;
        this.json = json;
    }

    void changed(String viewer, String type, Message message) {
        Map<String, Object> event = event(viewer, type);
        if (message != null) {
            event.put("message", message);
        }
        publishAfterCommit(event);
    }

    void readReceipt(String viewer, ReadReceipt receipt) {
        Map<String, Object> event = event(viewer, "receipt");
        event.put("receipt", receipt);
        publishAfterCommit(event);
    }

    private Map<String, Object> event(String viewer, String type) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("viewer", viewer);
        event.put("type", type);
        return event;
    }

    private void publishAfterCommit(Map<String, Object> event) {
        Runnable publish = () -> {
            try {
                redis.convertAndSend(TOPIC, json.writeValueAsString(event));
            } catch (Exception e) {
                log.warn("Inbox live update unavailable: {}", e.getClass().getSimpleName());
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    publish.run();
                }
            });
        } else {
            publish.run();
        }
    }
}
