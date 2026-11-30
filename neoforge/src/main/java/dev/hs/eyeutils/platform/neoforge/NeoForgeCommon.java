package dev.hs.eyeutils.platform.neoforge;

import dev.hs.eyeutils.inspect.InspectProtocol;
import dev.hs.eyeutils.inspect.InspectServerLogic;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Registro comum, sem referências a classes do cliente. */
@Mod("hs_eye_utils")
public final class NeoForgeCommon {
    private final InspectServerLogic logic = new InspectServerLogic();
    public NeoForgeCommon(IEventBus bus) {
        dev.hs.eyeutils.inspect.ResourceInspection.install(new NeoForgeResourceInspection());
        bus.addListener(this::register);
    }
    private void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("3").optional();
        registrar.playToServer(InspectProtocol.Request.TYPE, InspectProtocol.Request.CODEC, (packet,ctx)->{
            if (ctx.player() instanceof ServerPlayer player)
                logic.handle(player, player.level().getServer().isDedicatedServer(), packet,
                    ctx.listener().hasChannel(InspectProtocol.Response.TYPE), ctx::reply);
        });
        registrar.playToServer(InspectProtocol.EntityRequest.TYPE, InspectProtocol.EntityRequest.CODEC, (packet,ctx)->{
            if (ctx.player() instanceof ServerPlayer player)
                logic.handle(player, player.level().getServer().isDedicatedServer(), packet,
                    ctx.listener().hasChannel(InspectProtocol.EntityResponse.TYPE), ctx::reply);
        });
        registrar.playToClient(InspectProtocol.Response.TYPE, InspectProtocol.Response.CODEC);
        registrar.playToClient(InspectProtocol.EntityResponse.TYPE, InspectProtocol.EntityResponse.CODEC);
    }
}
