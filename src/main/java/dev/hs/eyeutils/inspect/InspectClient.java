package dev.hs.eyeutils.inspect;

import dev.hs.eyeutils.config.ConfigManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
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
    private InspectClient(){}
    public static void register(){
        ClientPlayNetworking.registerGlobalReceiver(InspectProtocol.Response.TYPE,(response,context)->{
            Minecraft mc=context.client();
            if(mc.level!=world || target==null || !target.equals(response.pos()) || response.serial()<firstSerial || response.serial()<=acceptedSerial || response.serial()>serial)return;
            acceptedSerial=response.serial();
            lines=MachineReading.decode(response.details());
            inventory=ContainerReading.decode(response.slots());
            lastResponse=System.nanoTime();
        });
    }
    public static void tick(Minecraft mc){
        var config=ConfigManager.get();
        boolean valid=mc.level!=null&&mc.player!=null&&mc.gui.screen()==null&&!mc.gui.hud.isHidden()
            &&config.inspector.enabled&&config.inspector.blocks&&(config.inspector.showMachineData||config.inspector.showContainers)
            &&(!dev.hs.eyeutils.compat.ModCompat.POLICY.fixed()||!config.freeCamera.enabled)&&!config.orbitCamera.enabled&&!config.cinematic.enabled
            &&!(config.inspector.hideWithJade&&net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("jade"));
        if(!valid || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType()!=HitResult.Type.BLOCK || !ClientPlayNetworking.canSend(InspectProtocol.Request.TYPE)){
            clear();return;
        }
        var state=mc.level.getBlockState(hit.getBlockPos());
        if(world!=mc.level||!hit.getBlockPos().equals(target)||state!=targetState||hit.getDirection()!=targetFace){
            clear();world=mc.level;target=hit.getBlockPos().immutable();targetState=state;targetFace=hit.getDirection();firstSerial=serial+1;acceptedSerial=serial;
        }
        long now=System.nanoTime();
        if(now-lastRequest>=300_000_000L){
            lastRequest=now;serial++;
            ClientPlayNetworking.send(new InspectProtocol.Request(target,serial,config.inspector.showContainers&&(!config.inspector.containersOnShift||mc.options.keyShift.isDown())));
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
    private static void clear(){
        if(target!=null||world!=null)serial++;
        world=null;target=null;targetState=null;targetFace=null;lines=List.of();inventory=ContainerReading.NONE;lastResponse=0;
        // Keep global request spacing even when rapidly switching targets.
    }
}
