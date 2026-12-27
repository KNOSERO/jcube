package com.ravcube.jcube.lib.stream;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

final class Subscription {
    private final String resourceName;
    private final Set<String> resourceIds;

    private Subscription(String resourceName, Set<String> resourceIds) {
        this.resourceName = resourceName;
        this.resourceIds = Collections.unmodifiableSet(resourceIds);
    }

    boolean accepts(String name, String id) {
        return resourceName.equals(name) && resourceIds.contains(id);
    }

    static Subscription create(String name, Collection<String> ids, int maxIds) {
        if (maxIds <= 0) throw new IllegalArgumentException("maxIds must be greater than zero");
        if (ids.size() > maxIds) {
            throw new CapacityExceededException(
                    "Maximum number of ids per stream subscription is " + maxIds
            );
        }
        String resourceName = requireText(name, "resourceName");
        Set<String> resourceIds = new LinkedHashSet<>();
        ids.forEach(id -> resourceIds.add(requireText(id, "resourceId")));
        if (resourceIds.isEmpty()) throw new IllegalArgumentException("resourceIds must not be empty");
        return new Subscription(resourceName, resourceIds);
    }

    static String requireText(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
        return value;
    }
}
