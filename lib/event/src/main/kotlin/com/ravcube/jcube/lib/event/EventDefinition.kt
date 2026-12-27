package com.ravcube.jcube.lib.event

class EventDefinition private constructor(
    val topic: String,
    val type: EventType,
    val phase: EventPhase
) {
    companion object {
        @JvmStatic
        fun of(eventType: Class<out DomainEvent>): EventDefinition {
            val event = eventType.getAnnotation(Event::class.java)
            require(event != null && event.topic.isNotBlank()) {
                "Missing or blank @Event topic on ${eventType.name}"
            }
            return EventDefinition(event.topic, event.type, event.phase)
        }
    }
}

