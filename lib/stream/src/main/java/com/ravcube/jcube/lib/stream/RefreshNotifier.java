package com.ravcube.jcube.lib.stream;

/** Publishes a resource refresh signal to every Stream instance. */
public interface RefreshNotifier {

    void publish(Refresh message);
}
