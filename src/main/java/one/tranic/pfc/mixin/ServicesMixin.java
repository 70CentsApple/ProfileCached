package one.tranic.pfc.mixin;

import com.mojang.authlib.minecraft.SessionService;
import com.mojang.authlib.services.MinecraftServicesDiscoveryService;
import net.minecraft.server.Services;
import one.tranic.pfc.auth.PFCSessionService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Services.class)
public abstract class ServicesMixin {
    @Redirect(
            method = "create",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/authlib/services/MinecraftServicesDiscoveryService;createMinecraftSessionService()Lcom/mojang/authlib/minecraft/SessionService;",
                    remap = false
            )
    )
    private static SessionService profileCached$createSessionService(MinecraftServicesDiscoveryService discovery) {
        return new PFCSessionService(discovery);
    }
}
