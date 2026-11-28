package dev.hs.eyeutils.inspect;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Versioned, bounded, read-only protocol. Only bounded measurement rows and authorized inventory summaries; no arbitrary NBT. */
public final class InspectProtocol {
    private InspectProtocol() {}
    public record EntityRequest(int entityId,int serial) implements CustomPacketPayload {
        public static final Type<EntityRequest> TYPE=new Type<>(Identifier.fromNamespaceAndPath("hs_eye_utils","inspect_entity_request_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,EntityRequest> CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,EntityRequest::entityId,ByteBufCodecs.VAR_INT,EntityRequest::serial,EntityRequest::new);
        @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    }
    public record EntityResponse(int entityId,int serial,String slots) implements CustomPacketPayload {
        public static final Type<EntityResponse> TYPE=new Type<>(Identifier.fromNamespaceAndPath("hs_eye_utils","inspect_entity_response_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,EntityResponse> CODEC=StreamCodec.of(
            (buf,v)->{buf.writeVarInt(v.entityId());buf.writeVarInt(v.serial());buf.writeUtf(v.slots(),ContainerReading.MAX_WIRE);},
            buf->new EntityResponse(buf.readVarInt(),buf.readVarInt(),buf.readUtf(ContainerReading.MAX_WIRE)));
        @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    }
    public record Request(BlockPos pos,int serial,boolean containers) implements CustomPacketPayload {
        public static final Type<Request> TYPE=new Type<>(Identifier.fromNamespaceAndPath("hs_eye_utils","inspect_request_v3"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Request> CODEC=StreamCodec.composite(BlockPos.STREAM_CODEC,Request::pos,ByteBufCodecs.VAR_INT,Request::serial,ByteBufCodecs.BOOL,Request::containers,Request::new);
        @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    }
    public record Response(BlockPos pos,int serial,String details,String slots) implements CustomPacketPayload {
        public static final Type<Response> TYPE=new Type<>(Identifier.fromNamespaceAndPath("hs_eye_utils","inspect_response_v3"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Response> CODEC=StreamCodec.of(
            (buf,value)->{BlockPos.STREAM_CODEC.encode(buf,value.pos());buf.writeVarInt(value.serial());buf.writeUtf(value.details(),512);buf.writeUtf(value.slots(),ContainerReading.MAX_WIRE);},
            buf->new Response(BlockPos.STREAM_CODEC.decode(buf),buf.readVarInt(),buf.readUtf(512),buf.readUtf(ContainerReading.MAX_WIRE)));
        @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    }
}
