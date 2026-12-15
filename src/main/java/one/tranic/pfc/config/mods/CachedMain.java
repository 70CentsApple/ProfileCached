package one.tranic.pfc.config.mods;

public record CachedMain(boolean debug, boolean verifyLastIP, ProfileCache cache) {
    public boolean enabled() {
        return cache != null;
    }
}
