package com.ravcube.jcube.lib.outbox

import com.ravcube.jcube.lib.event.DomainEvent

private class TrustedEventPackages(configured: String) {
    private val packages = configured.split(",").map(String::trim).filter(String::isNotEmpty).toSet()

    init {
        require(packages.isNotEmpty() && "*" !in packages) {
            "Configure explicit ravcube.event.outbox.trusted-event-packages"
        }
    }

    fun requireTrusted(eventType: Class<out DomainEvent>) {
        val name = eventType.name
        require(packages.any { name == it || name.startsWith("$it.") }) {
            "Outbox event type is outside trusted packages: $name"
        }
    }
}
