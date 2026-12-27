package com.ravcube.jcube.lib.event

class EventRoutes {
    private val routes = linkedMapOf<String, Class<out DomainEvent>>()
    private val listeners = linkedMapOf<Class<out DomainEvent>, MutableList<EventListener<*>>>()
    val topics: Set<String> get() = routes.keys

    fun register(eventType: Class<out DomainEvent>) {
        val definition = EventDefinition.of(eventType)
        if (!definition.type.isExternal) return
        val topic = EventSource.forPhase(definition.phase).formatTopic(definition.topic)
        val previous = routes.putIfAbsent(topic, eventType)
        require(previous == null || previous == eventType) {
            "Multiple event types registered for topic $topic"
        }
    }

    fun register(eventType: Class<out DomainEvent>, listener: EventListener<*>) {
        register(eventType)
        listeners.getOrPut(eventType) { mutableListOf() }.add(listener)
    }

    @Suppress("UNCHECKED_CAST")
    fun dispatch(event: DomainEvent) {
        listeners[event.javaClass].orEmpty().forEach {
            (it as EventListener<DomainEvent>).on(event)
        }
    }

    fun accept(topic: String, payload: Any?): DomainEvent {
        val type = routes[topic]
        require(type != null && payload != null && payload.javaClass == type) {
            "Unexpected event type for topic $topic"
        }
        return payload as DomainEvent
    }
}
