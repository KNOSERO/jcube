package com.ravcube.jcube.idempotency;

import com.ravcube.jcube.cache.CacheStore;
import com.ravcube.jcube.cache.config.CacheApiConfiguration;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import io.github.josipmusa.idempotency.core.AcquireResult;
import io.github.josipmusa.idempotency.core.IdempotencyContext;
import io.github.josipmusa.idempotency.core.StoredResponse;
import io.github.josipmusa.idempotency.core.exception.IdempotencyLeaseLostException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static com.ravcube.jcube.test.awaitility.Eventually.untilAsserted;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CachedStoreTest {

    private static final String FINGERPRINT = "0123456789abcdef";

    private final CacheStore cacheStore = createCacheStore();

    private static CacheStore createCacheStore() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(CacheApiConfiguration.class)) {
            return context.getBean(CacheStore.class);
        }
    }

    @Test
    void shouldAcquireKeyOnlyOnceAcrossStoreInstancesSharingCache() {
        CachedStore firstStore = new CachedStore(cacheStore, "idempotency");
        CachedStore secondStore = new CachedStore(cacheStore, "idempotency");
        IdempotencyContext context = context("same-key", Duration.ofSeconds(10));

        AcquireResult firstResult = firstStore.tryAcquire(context);
        AcquireResult secondResult = secondStore.tryAcquire(context("same-key", Duration.ofMillis(40)));

        assertInstanceOf(AcquireResult.Acquired.class, firstResult);
        assertInstanceOf(AcquireResult.LockTimeout.class, secondResult);
    }

    @Test
    void shouldNotCompleteEntryAfterExpiredLockWasStolen() {
        CachedStore slowStore = new CachedStore(cacheStore, "idempotency");
        CachedStore retryStore = new CachedStore(cacheStore, "idempotency");
        IdempotencyContext context = context("stolen-key", Duration.ofMillis(2));

        String lease = assertInstanceOf(AcquireResult.Acquired.class, slowStore.tryAcquire(context)).leaseId();
        untilAsserted(
                Duration.ofSeconds(1),
                Duration.ofMillis(10),
                () -> assertInstanceOf(AcquireResult.Acquired.class, retryStore.tryAcquire(context))
        );

        StoredResponse lateResponse = new StoredResponse(200, Map.of(), new byte[0], Instant.now());
        assertThrows(
                IdempotencyLeaseLostException.class,
                () -> slowStore.complete(context.key(), lease, lateResponse, Duration.ofMinutes(5))
        );
    }

    @Test
    void shouldCompleteEntryAfterLockWasExtendedByHeartbeatThread() throws InterruptedException {
        CachedStore store = new CachedStore(cacheStore, "idempotency");
        IdempotencyContext context = context("heartbeat-key", Duration.ofSeconds(10));
        StoredResponse response = new StoredResponse(200, Map.of(), new byte[0], Instant.now());

        String lease = assertInstanceOf(AcquireResult.Acquired.class, store.tryAcquire(context)).leaseId();
        Thread heartbeatThread = new Thread(() -> store.extendLock(context.key(), lease, Duration.ofSeconds(10)));
        heartbeatThread.start();
        heartbeatThread.join();

        assertDoesNotThrow(() -> store.complete(context.key(), lease, response, Duration.ofMinutes(5)));
    }

    @Test
    void shouldNotExtendLockFromStoreInstanceThatDidNotAcquireKey() {
        CachedStore ownerStore = new CachedStore(cacheStore, "idempotency");
        CachedStore outsiderStore = new CachedStore(cacheStore, "idempotency");
        CachedStore retryStore = new CachedStore(cacheStore, "idempotency");
        IdempotencyContext context = context("outsider-heartbeat-key", Duration.ofMillis(20));

        assertInstanceOf(AcquireResult.Acquired.class, ownerStore.tryAcquire(context));
        outsiderStore.extendLock(context.key(), "other-lease", Duration.ofSeconds(10));

        untilAsserted(
                Duration.ofSeconds(1),
                Duration.ofMillis(10),
                () -> assertInstanceOf(AcquireResult.Acquired.class, retryStore.tryAcquire(context))
        );
    }

    @Test
    void shouldNotReleaseLockFromStoreInstanceThatDidNotAcquireKey() {
        CachedStore ownerStore = new CachedStore(cacheStore, "idempotency");
        CachedStore outsiderStore = new CachedStore(cacheStore, "idempotency");
        CachedStore retryStore = new CachedStore(cacheStore, "idempotency");
        IdempotencyContext context = context("outsider-release-key", Duration.ofSeconds(10));

        ownerStore.tryAcquire(context);

        assertThrows(IdempotencyLeaseLostException.class, () -> outsiderStore.release(context.key(), "other-lease"));
        assertInstanceOf(AcquireResult.LockTimeout.class, retryStore.tryAcquire(context(context.key(), Duration.ofMillis(40))));
    }

    @Test
    void shouldRejectBlankKey() {
        CachedStore store = new CachedStore(cacheStore, "idempotency");

        assertThrows(
                IllegalArgumentException.class,
                () -> store.complete("   ", "lease", new StoredResponse(200, Map.of(), new byte[0], Instant.now()), Duration.ofMinutes(5))
        );
    }

    private IdempotencyContext context(String key, Duration lockTimeout) {
        return new IdempotencyContext(key, Duration.ofMinutes(5), lockTimeout, FINGERPRINT);
    }
}
