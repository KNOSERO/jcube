package com.ravcube.jcube.lib.event;

import java.util.Objects;
import java.util.function.Consumer;

@FunctionalInterface
public interface EventListener<E extends DomainEvent> {

    void on(E event);

    /** Override when the event type cannot be inferred from the implementation. */
    default Class<E> eventType() {
        return null;
    }

    static <E extends DomainEvent> EventListener<E> of(Class<E> type, Consumer<E> handler) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(handler, "handler must not be null");
        return new EventListener<>() {
            @Override
            public void on(E event) {
                handler.accept(event);
            }

            @Override
            public Class<E> eventType() {
                return type;
            }
        };
    }
}
