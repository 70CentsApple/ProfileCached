package one.tranic.pfc.config.mods;

import com.mojang.authlib.services.ProfileResult;

public record PlayData(ProfileResult profile, String serverId, String lastLoginIP) {
}
