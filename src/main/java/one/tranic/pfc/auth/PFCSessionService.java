package one.tranic.pfc.auth;

import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.services.MinecraftServicesDiscoveryService;
import com.mojang.authlib.services.MinecraftServicesSessionService;
import com.mojang.authlib.services.ProfileResult;
import one.tranic.pfc.ProfileCached;
import one.tranic.pfc.config.Config;
import one.tranic.pfc.config.mods.PlayData;
import one.tranic.pfc.helpful.YggdrasilProxyHelpful;

import java.net.InetAddress;
import java.util.UUID;

public final class PFCSessionService extends MinecraftServicesSessionService {
    public PFCSessionService(MinecraftServicesDiscoveryService discovery) {
        super(discovery.getServicesKeySet(), YggdrasilProxyHelpful.determineProxy(discovery.getProxy()), discovery);
    }

    @Override
    public ProfileResult hasJoinedServer(String name, String serverId, InetAddress address)
            throws AuthenticationUnavailableException {
        var config = Config.getCachedMain();
        if (config == null || !config.enabled() || serverId == null || serverId.isBlank()) {
            return super.hasJoinedServer(name, serverId, address);
        }

        var sessions = config.cache().sessions();
        var cached = sessions.getIfPresent(name);
        var ip = config.verifyLastIP() && address != null ? address.getHostAddress() : null;
        // A name alone cannot prove that a new connection belongs to this player.
        if (cached != null && serverId.equals(cached.serverId())
                && (!config.verifyLastIP() || (ip != null && ip.equals(cached.lastLoginIP())))) {
            if (config.debug()) ProfileCached.LOGGER.info("Session cache hit for {}", name);
            return cached.profile();
        }

        var result = super.hasJoinedServer(name, serverId, address);
        if (result != null && (!config.verifyLastIP() || ip != null)) {
            sessions.put(name, new PlayData(result, serverId, ip));
            if (config.debug()) ProfileCached.LOGGER.info("Cached verified session for {}", name);
        }
        return result;
    }

    @Override
    public ProfileResult fetchProfile(UUID profileId, boolean requireSecure) {
        var config = Config.getCachedMain();
        // Authlib already caches unsigned lookups. Never use them for signed requests.
        if (config == null || !config.enabled() || !requireSecure) {
            return super.fetchProfile(profileId, requireSecure);
        }
        return config.cache().profiles().get(profileId, id -> super.fetchProfile(id, true));
    }
}
