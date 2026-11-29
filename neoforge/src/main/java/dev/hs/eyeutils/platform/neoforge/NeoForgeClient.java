package dev.hs.eyeutils.platform.neoforge;

import dev.hs.eyeutils.HsEyeUtilsClient;
import dev.hs.eyeutils.hud.EyeHud;
import dev.hs.eyeutils.hud.TargetInspector;
import dev.hs.eyeutils.platform.PlatformServices;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@Mod(value="hs_eye_utils", dist=Dist.CLIENT)
public final class NeoForgeClient {
    private boolean ready;
    public NeoForgeClient(IEventBus bus) {
        PlatformServices.install(new NeoForgePlatform());
        bus.addListener(this::keys);
        bus.addListener(this::hud);
        NeoForge.EVENT_BUS.addListener(this::tick);
    }
    private void keys(RegisterKeyMappingsEvent event) {
        HsEyeUtilsClient.initialize(event::register, id -> {
            var category = new KeyMapping.Category(id);
            event.registerCategory(category);
            return category;
        });
        ready = true;
    }
    private void tick(ClientTickEvent.Post event) {
        if (ready) HsEyeUtilsClient.tick(Minecraft.getInstance());
    }
    private void hud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(Identifier.fromNamespaceAndPath("hs_eye_utils","overlay"), (g,d)->{ if (ready) EyeHud.draw(g,d); });
        event.registerAboveAll(Identifier.fromNamespaceAndPath("hs_eye_utils","target_inspector"), (g,d)->{ if (ready) TargetInspector.draw(g); });
    }
}
