package dev.hs.eyeutils.inspect;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Adaptador Fabric: registro de capacidades e transporte; regras no núcleo compartilhado. */
public final class InspectServer implements ModInitializer {
    private final InspectServerLogic logic=new InspectServerLogic();
    @Override public void onInitialize(){
        ResourceInspection.install(new ResourceInspection.Provider() {
            public java.util.List<MachineReading> block(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face) { return FabricResourceInspection.block(level,pos,face); }
            public ContainerReading inventory(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face) { return FabricResourceInspection.inventory(level,pos,face); }
            public java.util.List<MachineReading> item(net.minecraft.world.item.ItemStack stack) { return FabricResourceInspection.item(stack); }
        });
        PayloadTypeRegistry.serverboundPlay().register(InspectProtocol.EntityRequest.TYPE,InspectProtocol.EntityRequest.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(InspectProtocol.EntityResponse.TYPE,InspectProtocol.EntityResponse.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(InspectProtocol.Request.TYPE,InspectProtocol.Request.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(InspectProtocol.Response.TYPE,InspectProtocol.Response.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(InspectProtocol.EntityRequest.TYPE,(request,context)->{
            var player=context.player();
            logic.handle(player,context.server().isDedicatedServer(),request,
                ServerPlayNetworking.canSend(player,InspectProtocol.EntityResponse.TYPE),response->ServerPlayNetworking.send(player,response));
        });
        ServerPlayNetworking.registerGlobalReceiver(InspectProtocol.Request.TYPE,(request,context)->{
            var player=context.player();
            logic.handle(player,context.server().isDedicatedServer(),request,
                ServerPlayNetworking.canSend(player,InspectProtocol.Response.TYPE),response->ServerPlayNetworking.send(player,response));
        });
    }
}
