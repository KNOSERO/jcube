package com.ravcube.jcube.lib.idempotency;

import com.ravcube.jcube.lib.cache.CacheStore;
import io.github.josipmusa.idempotency.core.AcquireResult;
import io.github.josipmusa.idempotency.core.IdempotencyContext;
import io.github.josipmusa.idempotency.core.IdempotencyStore;
import io.github.josipmusa.idempotency.core.StoredResponse;
import io.github.josipmusa.idempotency.core.exception.IdempotencyLeaseLostException;
import java.time.Clock;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.function.UnaryOperator;

class CachedStore implements IdempotencyStore {

    private static final Duration FAILED_ENTRY_TTL = Duration.ofMinutes(1);
    private static final long POLL_NANOS = TimeUnit.MILLISECONDS.toNanos(20);

    private final Clock clock;
    private final CacheKeyFactory cacheKeyFactory;
    private final EntryRepository entries;

    CachedStore(CacheStore cacheStore, String keyPrefix) {
        this(cacheStore, Clock.systemUTC(), keyPrefix);
    }

    CachedStore(CacheStore cacheStore, Clock clock, String keyPrefix) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
        this.cacheKeyFactory = new CacheKeyFactory(keyPrefix);
        this.entries = new EntryRepository(cacheStore);
    }

    @Override
    public AcquireResult tryAcquire(IdempotencyContext context) {
        Objects.requireNonNull(context, "context must not be null");
        CacheKey key = cacheKeyFactory.from(context.key());
        String leaseId = UUID.randomUUID().toString();
        long started = System.nanoTime();
        long timeout = context.lockTimeout().toNanos();

        do {
            Entry current = entries.find(key).orElse(null);
            if (current != null && current.isComplete()) {
                return current.hasSameFingerprint(context)
                        ? AcquireResult.duplicate(current.toStoredResponse())
                        : AcquireResult.fingerprintMismatch(current.requestFingerprint(), context.requestFingerprint());
            }

            var now = clock.instant();
            Entry next = Entry.inProgress(context, now, leaseId);
            boolean acquired = current == null
                    ? entries.putIfAbsent(key, next, context.ttl())
                    : current.canBeAcquired(now) && entries.replace(key, current, next, context.ttl());
            if (acquired) {
                return AcquireResult.acquired(leaseId);
            }

            long remaining = timeout - (System.nanoTime() - started);
            if (remaining <= 0 || Thread.currentThread().isInterrupted()) {
                break;
            }
            LockSupport.parkNanos(Math.min(POLL_NANOS, remaining));
        } while (System.nanoTime() - started < timeout);
        return AcquireResult.lockTimeout(context.key());
    }

    @Override
    public void complete(String key, String leaseId, StoredResponse response, Duration ttl) {
        Objects.requireNonNull(response, "response must not be null");
        update(key, leaseId, Objects.requireNonNull(ttl, "ttl must not be null"),
                entry -> entry.complete(response), false);
    }

    @Override
    public void release(String key, String leaseId) {
        update(key, leaseId, FAILED_ENTRY_TTL, entry -> entry.failed(FAILED_ENTRY_TTL), false);
    }

    @Override
    public void extendLock(String key, String leaseId, Duration extension) {
        Objects.requireNonNull(extension, "extension must not be null");
        update(key, leaseId, null, entry -> entry.extendLock(clock.instant(), extension), true);
    }

    @Override
    public int purgeExpired() {
        return 0;
    }

    private void update(String key, String leaseId, Duration ttl,
                        UnaryOperator<Entry> change, boolean ignoreLostLease) {
        CacheKey cacheKey = cacheKeyFactory.from(key);
        Objects.requireNonNull(leaseId, "leaseId must not be null");
        for (int attempt = 0; attempt < 16; attempt++) {
            Entry current = entries.find(cacheKey).orElse(null);
            if (current == null || !current.isInProgress() || !leaseId.equals(current.leaseId())) {
                if (ignoreLostLease) {
                    return;
                }
                throw new IdempotencyLeaseLostException("Idempotency lease lost for key " + key);
            }
            if (entries.replace(cacheKey, current, change.apply(current), ttl == null ? current.ttl() : ttl)) {
                return;
            }
        }
        if (!ignoreLostLease) {
            throw new IdempotencyLeaseLostException("Could not update idempotency lease for key " + key);
        }
    }

    private static final class CacheKeyFactory {

        private static final String DEFAULT_PREFIX = "idempotency";

        private final String prefix;

        CacheKeyFactory(String prefix) {
            this.prefix = normalizePrefix(prefix);
        }

        CacheKey from(String key) {
            String normalizedKey = Objects.requireNonNull(key, "key must not be null").trim();
            if (normalizedKey.isEmpty()) {
                throw new IllegalArgumentException("key must not be blank");
            }
            return new CacheKey(prefix + normalizedKey);
        }

        private String normalizePrefix(String prefix) {
            String normalizedPrefix = Objects.requireNonNullElse(prefix, DEFAULT_PREFIX).trim();
            if (normalizedPrefix.isEmpty()) {
                normalizedPrefix = DEFAULT_PREFIX;
            }
            return normalizedPrefix.endsWith(":") ? normalizedPrefix : normalizedPrefix + ":";
        }
    }

    private static final class EntryRepository {

        private final CacheStore cacheStore;

        EntryRepository(CacheStore cacheStore) {
            this.cacheStore = Objects.requireNonNull(cacheStore, "cacheStore must not be null");
        }

        Optional<Entry> find(CacheKey cacheKey) {
            return cacheStore.get(cacheKey.value(), Entry.class);
        }

        boolean putIfAbsent(CacheKey cacheKey, Entry entry, Duration ttl) {
            return cacheStore.putIfAbsent(cacheKey.value(), entry, ttl);
        }

        boolean replace(CacheKey cacheKey, Entry expectedEntry, Entry newEntry, Duration ttl) {
            return cacheStore.replace(cacheKey.value(), expectedEntry, newEntry, ttl);
        }
    }
}
