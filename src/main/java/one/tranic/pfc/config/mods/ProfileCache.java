package one.tranic.pfc.config.mods;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.authlib.services.ProfileResult;

import java.time.Duration;
import java.util.HashSet;
import java.util.UUID;

public record ProfileCache(Cache<String, PlayData> sessions, Cache<UUID, ProfileResult> profiles) {
    public ProfileCache(Duration lifetime) {
        this(Caffeine.newBuilder().expireAfterWrite(lifetime).build(),
                Caffeine.newBuilder().expireAfterWrite(lifetime).build());
    }

    public boolean invalidate(String name) {
        boolean removed = sessions.asMap().remove(name) != null;
        return profiles.asMap().values().removeIf(result -> name.equals(result.profile().name())) || removed;
    }

    public void invalidateAll() {
        sessions.invalidateAll();
        profiles.invalidateAll();
    }

    public int size() {
        var players = new HashSet<>(profiles.asMap().keySet());
        sessions.asMap().values().forEach(data -> players.add(data.profile().profile().id()));
        return players.size();
    }
}
