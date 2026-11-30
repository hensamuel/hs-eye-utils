package dev.hs.eyeutils.platform.forge;

import dev.hs.eyeutils.HsEyeUtilsClient;
import dev.hs.eyeutils.hud.EyeHud;
import dev.hs.eyeutils.hud.TargetInspector;
import dev.hs.eyeutils.platform.PlatformServices;
import dev.hs.eyeutils.inspect.InspectClient;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.api.distmarker.Dist;

@Mod("hs_eye_utils")
public final class ForgeClient {
    public ForgeClient() {
        ForgeInspectNetwork.register();
        dev.hs.eyeutils.inspect.ResourceInspection.install(new ForgeResourceInspection());
        if (FMLEnvironment.dist == Dist.CLIENT) ClientEvents.register();
    }
    private static final class ClientEvents {
        private static boolean ready;
        static void register() {
            PlatformServices.install(new ForgePlatform());
            ForgeInspectNetwork.installClient(packet -> InspectClient.receive(Minecraft.getInstance(), packet),
                packet -> InspectClient.receive(Minecraft.getInstance(), packet));
            InspectClient.installTransport(new InspectClient.Transport() {
                public boolean canSend(CustomPacketPayload.Type<?> type) {
                    var listener = Minecraft.getInstance().getConnection();
                    return listener != null && ForgeInspectNetwork.CHANNEL.isRemotePresent(listener.getConnection());
                }
                public void send(CustomPacketPayload payload) {
                    var listener = Minecraft.getInstance().getConnection();
                    if (listener != null && ForgeInspectNetwork.CHANNEL.isRemotePresent(listener.getConnection()))
                        ForgeInspectNetwork.CHANNEL.send(payload, listener.getConnection());
                }
            });
            RegisterKeyMappingsEvent.BUS.addListener(ClientEvents::keys);
            TickEvent.ClientTickEvent.Post.BUS.addListener(ClientEvents::tick);
            AddGuiOverlayLayersEvent.BUS.addListener(ClientEvents::hud);
        }
        private static void keys(RegisterKeyMappingsEvent event) {
            HsEyeUtilsClient.initialize(event::register, KeyMapping.Category::register);
            ready = true;
        }
        private static void tick(TickEvent.ClientTickEvent.Post event) {
            if (ready) HsEyeUtilsClient.tick(Minecraft.getInstance());
        }
        private static void hud(AddGuiOverlayLayersEvent event) {
            var layers = event.getLayeredDraw();
            layers.addAbove(ForgeLayeredDraw.POST_SLEEP_STACK, Identifier.fromNamespaceAndPath("hs_eye_utils","overlay"), ForgeLayeredDraw.TITLE_OVERLAY, (g,d)->{ if (ready) EyeHud.draw(g,d); });
            layers.addAbove(ForgeLayeredDraw.POST_SLEEP_STACK, Identifier.fromNamespaceAndPath("hs_eye_utils","target_inspector"), ForgeLayeredDraw.TITLE_OVERLAY, (g,d)->{ if (ready) TargetInspector.draw(g); });
        }
    }
}
