package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class OutboxHandlerRegistry {

    private final Map<String, OutboxEventHandler> handlers = new HashMap<>();

    public OutboxHandlerRegistry(List<OutboxEventHandler> handlerList) {
        for (OutboxEventHandler handler : handlerList) {
            handlers.put(handler.getEventType(), handler);
        }
    }

    public OutboxEventHandler getHandler(String eventType) {
        return handlers.get(eventType);
    }
}
