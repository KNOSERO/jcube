# Commit i rollback

Publikuj przez `EventPublisher` w aktywnej transakcji. Faza należy do typu zdarzenia.

~~~java
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.Event;
import com.ravcube.jcube.lib.event.EventPhase;

@Event(topic = "orders.failed", phase = EventPhase.ROLLBACK)
public record OrderFailed(String id) implements DomainEvent {}
~~~

~~~java
import com.ravcube.jcube.lib.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class OrderFailedListener implements EventListener<OrderFailed> {
    @Override public void on(OrderFailed event) {
        // Obsługa po rollback
    }
}
~~~

Domyślna faza `COMMIT` uruchamia lokalny listener po zatwierdzeniu.
Po zakończeniu transakcji rozpocznij osobną transakcję, jeśli listener musi
zapisać dane. Dla Outbox z fazą rollback biblioteka utrwala próbę w niezależnej
transakcji i wykorzystuje recovery.
