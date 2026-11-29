package dev.hs.eyeutils.platform.fabric;

import dev.hs.eyeutils.HsEyeUtilsClient;
import dev.hs.eyeutils.hud.EyeHud;
import dev.hs.eyeutils.hud.TargetInspector;
import dev.hs.eyeutils.inspect.InspectClient;
import dev.hs.eyeutils.inspect.InspectProtocol;
import dev.hs.eyeutils.ui.SettingsRouter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class FabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("sodium"))
            SettingsRouter.installSodiumBridge(parent -> dev.hs.eyeutils.sodium.SodiumScreenBridge.create(parent));
        HsEyeUtilsClient.initialize(KeyMappingHelper::registerKeyMapping, KeyMapping.Category::register);
        ClientTickEvents.END_CLIENT_TICK.register(HsEyeUtilsClient::tick);
        HudElementRegistry.attachElementAfter(VanillaHudElements.TITLE_AND_SUBTITLE, Identifier.fromNamespaceAndPath("hs_eye_utils","overlay"), EyeHud::draw);
        HudElementRegistry.attachElementAfter(VanillaHudElements.TITLE_AND_SUBTITLE, Identifier.fromNamespaceAndPath("hs_eye_utils","target_inspector"), (g,d)->TargetInspector.draw(g));
        InspectClient.installTransport(new InspectClient.Transport() {
            public boolean canSend(CustomPacketPayload.Type<?> type) { return ClientPlayNetworking.canSend(type); }
            public void send(CustomPacketPayload payload) { ClientPlayNetworking.send(payload); }
        });
        ClientPlayNetworking.registerGlobalReceiver(InspectProtocol.EntityResponse.TYPE,(response,context)->InspectClient.receive(context.client(),response));
        ClientPlayNetworking.registerGlobalReceiver(InspectProtocol.Response.TYPE,(response,context)->InspectClient.receive(context.client(),response));
    }
}
