package be.kdg.konnectandgo.service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class TtlCache<K, V> {

    private record Entry<V>(V value, Instant expiresAt) {}

    private final ConcurrentHashMap<K, Entry<V>> map = new ConcurrentHashMap<>();
    private final Duration ttl;

    public TtlCache(Duration ttl) {
        this.ttl = ttl;
    }

    public V get(K key, Supplier<V> loader) {
        Instant now = Instant.now();
        Entry<V> existing = map.get(key);
        if (existing != null && existing.expiresAt.isAfter(now)) {
            return existing.value;
        }
        V loaded = loader.get();
        if (loaded != null) {
            map.put(key, new Entry<>(loaded, now.plus(ttl)));
        }
        return loaded;
    }
}
