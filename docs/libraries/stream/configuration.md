# Konfiguracja Redis, Stream i Pub/Sub

Stream i Pub/Sub korzystają z tego samego połączenia Redis. Dodaj starter `org.springframework.boot:spring-boot-starter-data-redis` i włącz profil `redis`. Dla Stream włącz również `stream`. Spring Boot rejestruje obie konfiguracje automatycznie.

Ustaw `spring.application.name` tak samo na wszystkich instancjach danej usługi. Nazwa wyznacza kanał Stream w Redis. Możesz ją też podać przez `ravcube.stream.pubsub.service-name`.

~~~yaml
spring:
  application:
    name: orders
  profiles:
    active: stream,redis
ravcube:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    database: 0
    username: ${REDIS_USERNAME:}
    password: ${REDIS_PASSWORD:}
    timeout: 2s
  stream:
    pubsub:
      service-name: orders
    path: /streams
    timeout: 30m
    max-ids-per-subscription: 100
    max-subscriptions: 1000
~~~

Sekcja `ravcube.redis` konfiguruje połączenie dla obu mechanizmów. Przy samym Pub/Sub pomiń ustawienia `ravcube.stream`. Przekroczenie limitu subskrypcji skutkuje HTTP 429. Niepoprawna lista identyfikatorów skutkuje HTTP 400.
