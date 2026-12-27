package com.ravcube.jcube.lib.event;

public interface DomainEvent {
    static String getTopic(Class<? extends DomainEvent> eventType) {
        Event topic = eventType.getAnnotation(Event.class);
        if (topic == null) {
            throw new IllegalArgumentException("Missing @Event on event type: " + eventType.getName());
        }
        return topic.topic();
    }

    default String getKey() {
        return "";
    }
}
