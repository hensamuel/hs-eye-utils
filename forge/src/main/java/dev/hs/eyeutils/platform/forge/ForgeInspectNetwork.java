package dev.hs.eyeutils.platform.forge;

import dev.hs.eyeutils.inspect.InspectProtocol;
import dev.hs.eyeutils.inspect.InspectServerLogic;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import java.util.function.Consumer;

/** Canal opcional: o cliente continua funcionando em servidores sem HEU. */
final class ForgeInspectNetwork {
    private static final InspectServerLogic LOGIC = new InspectServerLogic();
    private static Consumer<InspectProtocol.Response> response = packet -> {};
    private static Consumer<InspectProtocol.EntityResponse> entityResponse = packet -> {};
    static final Channel<CustomPacketPayload> CHANNEL = ChannelBuilder.named("hs_eye_utils:inspect")
        .networkProtocolVersion(3).optional().payloadChannel().play()
        .serverbound()
        .addMain(InspectProtocol.Request.TYPE, InspectProtocol.Request.CODEC, ForgeInspectNetwork::request)
        .addMain(InspectProtocol.EntityRequest.TYPE, InspectProtocol.EntityRequest.CODEC, ForgeInspectNetwork::entityRequest)
        .clientbound()
        .addMain(InspectProtocol.Response.TYPE, InspectProtocol.Response.CODEC, (packet,ctx)->response.accept(packet))
        .addMain(InspectProtocol.EntityResponse.TYPE, InspectProtocol.EntityResponse.CODEC, (packet,ctx)->entityResponse.accept(packet))
        .build();

    static void register() { /* inicializa o canal durante a construção do mod */ }
    static void installClient(Consumer<InspectProtocol.Response> blocks, Consumer<InspectProtocol.EntityResponse> entities) {
        response = blocks;
        entityResponse = entities;
    }
    private static void request(InspectProtocol.Request packet, CustomPayloadEvent.Context ctx) {
        var player = ctx.getSender();
        if (player != null)
            LOGIC.handle(player, player.level().getServer().isDedicatedServer(), packet,
                CHANNEL.isRemotePresent(ctx.getConnection()), reply -> CHANNEL.reply(reply, ctx));
    }
    private static void entityRequest(InspectProtocol.EntityRequest packet, CustomPayloadEvent.Context ctx) {
        var player = ctx.getSender();
        if (player != null)
            LOGIC.handle(player, player.level().getServer().isDedicatedServer(), packet,
                CHANNEL.isRemotePresent(ctx.getConnection()), reply -> CHANNEL.reply(reply, ctx));
    }
}
