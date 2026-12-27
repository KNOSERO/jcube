package com.ravcube.jcube.stream;

/** Publishes a resource refresh signal to every Stream instance. */
public interface RefreshNotifier {

    void publish(Refresh message);
}
