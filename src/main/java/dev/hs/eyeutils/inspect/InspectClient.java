package dev.hs.eyeutils.inspect;

import dev.hs.eyeutils.platform.PlatformServices;

import dev.hs.eyeutils.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import java.util.List;

/** Polls only the current target; responses expire and cannot leak across target/world changes. */
public final class InspectClient {
    private static ClientLevel world;
    private static BlockPos target;
    private static int serial, firstSerial, acceptedSerial;
    private static Object targetState, targetFace;
    private static long lastRequest,lastResponse;
    private static List<MachineReading> lines=List.of();
    private static ContainerReading inventory=ContainerReading.NONE;
    private static net.minecraft.world.entity.Entity entityTarget;
    private static ContainerReading entityInventory=ContainerReading.NONE;
    private static long entityResponse;
    private static int entityFirst,entityAccepted;
    private InspectClient(){}
    public interface Transport {
        boolean canSend(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<?> type);
        void send(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload);
    }
    private static Transport transport;
    public static void installTransport(Transport value) { transport = java.util.Objects.requireNonNull(value); }
    private static final InspectServerLogic LOCAL_LOGIC=new InspectServerLogic();
    private static final System.Logger LOG = System.getLogger(InspectClient.class.getName());
    private static final java.util.Set<String> WARNED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static void warnTransport(String operation, Throwable failure) {
        if (WARNED.add(operation)) LOG.log(System.Logger.Level.WARNING,
            "Eye Inspect: optional network transport " + operation + " failed", failure);
    }
    private static boolean remoteAvailable(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<?> type) {
        try { return transport != null && transport.canSend(type); }
        catch (RuntimeException | LinkageError failure) {
            warnTransport("availability", failure); return false;
        }
    }
    private static boolean canSend(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<?> type) {
        return remoteAvailable(type) || Minecraft.getInstance().getSingleplayerServer()!=null;
    }
    private static void send(Minecraft mc,net.minecraft.network.protocol.common.custom.CustomPacketPayload packet){
        if(remoteAvailable(packet.type())){
            try { transport.send(packet); return; }
            catch (RuntimeException | LinkageError failure) { warnTransport("send", failure); }
        }
        // Only the integrated server; never query a remote world directly.
        var server=mc.getSingleplayerServer();
        if(server==null||mc.player==null)return;
        var uuid=mc.player.getUUID();
        var requestedWorld=mc.level;
        server.execute(()->{
            var player=server.getPlayerList().getPlayer(uuid);
            if(player==null)return;
            if(packet instanceof InspectProtocol.Request request)
                LOCAL_LOGIC.handle(player,false,request,true,response->mc.execute(()->{if(mc.level==requestedWorld)receive(mc,response);}));
            else if(packet instanceof InspectProtocol.EntityRequest request)
                LOCAL_LOGIC.handle(player,false,request,true,response->mc.execute(()->{if(mc.level==requestedWorld)receive(mc,response);}));
        });
    }
    public static void receive(Minecraft mc, InspectProtocol.EntityResponse response) {
        if(mc.level!=world||entityTarget==null||entityTarget.getId()!=response.entityId()||!(mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit)||hit.getEntity()!=entityTarget||response.serial()<entityFirst||response.serial()<=entityAccepted||response.serial()>serial)return;
        entityAccepted=response.serial();entityInventory=ContainerReading.decode(response.slots());entityResponse=System.nanoTime();
    }
    public static void receive(Minecraft mc, InspectProtocol.Response response) {
        if(mc.level!=world || target==null || !target.equals(response.pos()) || response.serial()<firstSerial || response.serial()<=acceptedSerial || response.serial()>serial)return;
        acceptedSerial=response.serial();lines=MachineReading.decode(response.details());inventory=ContainerReading.decode(response.slots());lastResponse=System.nanoTime();
    }
    public static void tick(Minecraft mc){
        var config=ConfigManager.get();
        boolean valid=mc.level!=null&&mc.player!=null&&mc.gui.screen()==null&&!mc.gui.hud.isHidden()
            &&config.inspector.enabled&&(config.inspector.blocks||config.inspector.entities)&&(config.inspector.showMachineData||config.inspector.showContainers)
            &&(!dev.hs.eyeutils.compat.ModCompat.POLICY.fixed()||!config.freeCamera.enabled)&&!config.orbitCamera.enabled&&!config.cinematic.enabled
            &&!PlatformServices.get().isModLoaded("jade");
        if(valid&&config.inspector.entities&&config.inspector.showContainers&&(!config.inspector.containersOnShift||mc.options.keyShift.isDown())&&mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult eh&&canSend(InspectProtocol.EntityRequest.TYPE)){
            var e=eh.getEntity();
            if(!(e instanceof net.minecraft.world.entity.vehicle.ContainerEntity||e instanceof net.minecraft.world.entity.animal.equine.AbstractChestedHorse)){clear();return;}
            if(world!=mc.level||entityTarget!=e){clear();world=mc.level;entityTarget=e;entityFirst=serial+1;entityAccepted=serial;}
            long now=System.nanoTime();
            if(now-lastRequest>=300_000_000L){lastRequest=now;send(mc,new InspectProtocol.EntityRequest(e.getId(),++serial));}
            return;
        }
        if(entityTarget!=null)clear();
        if(!valid || !config.inspector.blocks || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType()!=HitResult.Type.BLOCK || !canSend(InspectProtocol.Request.TYPE)){
            clear();return;
        }
        var state=mc.level.getBlockState(hit.getBlockPos());
        if(world!=mc.level||!hit.getBlockPos().equals(target)||state!=targetState||hit.getDirection()!=targetFace){
            clear();world=mc.level;target=hit.getBlockPos().immutable();targetState=state;targetFace=hit.getDirection();firstSerial=serial+1;acceptedSerial=serial;
        }
        long now=System.nanoTime();
        if(now-lastRequest>=300_000_000L){
            lastRequest=now;serial++;
            send(mc,new InspectProtocol.Request(target,serial,config.inspector.showContainers&&(!config.inspector.containersOnShift||mc.options.keyShift.isDown())));
        }
    }
    public static List<MachineReading> details(Minecraft mc,BlockPos pos){
        if(world!=mc.level||!pos.equals(target)||System.nanoTime()-lastResponse>1_000_000_000L
            ||!(mc.hitResult instanceof BlockHitResult hit)||!pos.equals(hit.getBlockPos())||hit.getDirection()!=targetFace
            ||mc.level.getBlockState(pos)!=targetState)return List.of();
        return lines;
    }
    public static ContainerReading inventory(Minecraft mc,BlockPos pos){
        if(world!=mc.level||!pos.equals(target)||System.nanoTime()-lastResponse>1_000_000_000L||!(mc.hitResult instanceof BlockHitResult hit)||!pos.equals(hit.getBlockPos())||hit.getDirection()!=targetFace||mc.level.getBlockState(pos)!=targetState)return ContainerReading.NONE;
        return inventory;
    }
    public static ContainerReading inventory(Minecraft mc,net.minecraft.world.entity.Entity entity){
        if(world!=mc.level||entityTarget!=entity||entity.isRemoved()||entity.isInvisible()||!(mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit)||hit.getEntity()!=entity||System.nanoTime()-entityResponse>1_000_000_000L)return ContainerReading.NONE;
        return entityInventory;
    }
    private static void clear(){
        entityTarget=null;entityInventory=ContainerReading.NONE;entityResponse=0;
        if(target!=null||world!=null)serial++;
        world=null;target=null;targetState=null;targetFace=null;lines=List.of();inventory=ContainerReading.NONE;lastResponse=0;
        // Keep global request spacing even when rapidly switching targets.
    }
}
