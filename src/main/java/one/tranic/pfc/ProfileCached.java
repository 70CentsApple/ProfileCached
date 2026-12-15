package one.tranic.pfc;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import one.tranic.pfc.config.Config;
import org.slf4j.Logger;

@Mod(value = ProfileCached.MODID, dist = Dist.DEDICATED_SERVER)
public class ProfileCached {
    public static final String MODID = "profile_cached";
    public static final Logger LOGGER = org.slf4j.LoggerFactory.getLogger("Profile Cached");

    public ProfileCached(IEventBus bus) {
        bus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("ProfileCached requires an online-mode server.");
        Config.reload();
    }
}
