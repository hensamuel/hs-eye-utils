package dev.hs.eyeutils.config;

import dev.hs.eyeutils.platform.PlatformServices;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Local preferences and portable, versioned JSON. No network access. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Gson COMPACT = new Gson();
    private static final Path PATH = PlatformServices.get().configDirectory().resolve("hs-eye-utils.json");
    private static final int MAX_BYTES = 1024 * 1024;
    private static EyeConfig config = new EyeConfig();
    private ConfigManager() {}
    public static EyeConfig get(){return config;}
    public static Path path(){return PATH;}
    public static Path sharePath(){return PATH.resolveSibling("hs-eye-utils-share.json");}
    public static Path backupPath(){return PATH.resolveSibling("hs-eye-utils-before-import.json");}
    private static String readLimited(Path path)throws IOException{
        try(var in=Files.newInputStream(path)){
            byte[] data=in.readNBytes(MAX_BYTES+1);
            if(data.length>MAX_BYTES)throw new IOException("JSON > 1 MiB");
            return new String(data,StandardCharsets.UTF_8);
        }
    }
    private static EyeConfig parse(String text){
        if(text==null||text.length()>MAX_BYTES||text.getBytes(StandardCharsets.UTF_8).length>MAX_BYTES)throw new IllegalArgumentException("JSON > 1 MiB");
        var element=JsonParser.parseString(text);
        if(!element.isJsonObject())throw new IllegalArgumentException("JSON object required");
        JsonObject root=element.getAsJsonObject();
        if(root.has("schemaVersion")){
            var v=root.get("schemaVersion");
            if(!v.isJsonPrimitive()||!v.getAsJsonPrimitive().isNumber()||!v.getAsString().matches("[0-9]+"))throw new IllegalArgumentException("Invalid schemaVersion");
            var version=new java.math.BigInteger(v.getAsString());
            if(version.signum()<=0||version.compareTo(java.math.BigInteger.valueOf(new EyeConfig().schemaVersion))>0)throw new IllegalArgumentException("Newer schemaVersion: "+version);
        } else root.addProperty("schemaVersion",1);
        boolean recognized=false;
        for(String key:new String[]{"zoom","orbitCamera","freeCamera","cinematic","hud","inspector","nightVision","petVision","fov"}){
            if(root.has(key)){
                if(!root.get(key).isJsonObject())throw new IllegalArgumentException("Invalid section: "+key);
                recognized=true;
            }
        }
        if(!recognized)throw new IllegalArgumentException("No HEU settings found");
        EyeConfig next=GSON.fromJson(root,EyeConfig.class);
        next.normalize();
        return next;
    }
    private static void writeAtomic(Path target,String text)throws IOException{
        Files.createDirectories(target.getParent());
        Path temp=Files.createTempFile(target.getParent(),"heu-",".tmp");
        try{
            Files.writeString(temp,text,StandardCharsets.UTF_8);
            try{Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(java.nio.file.AtomicMoveNotSupportedException e){Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temp);}
    }
    public static void load(){
        try{if(Files.exists(PATH))config=parse(readLimited(PATH));}
        catch(Exception e){
            try{Files.copy(PATH,PATH.resolveSibling("hs-eye-utils.invalid.json"),StandardCopyOption.REPLACE_EXISTING);}
            catch(IOException ignored){}
            System.err.println("[HS Eye Utils] Configuração inválida: "+e.getMessage());
            config=new EyeConfig();
            // Keep the original file untouched on failed parsing.
            config.normalize();return;
        }
        config.normalize();save();
    }
    private static EyeConfig portable(EyeConfig original){
        EyeConfig copy=GSON.fromJson(GSON.toJson(original),EyeConfig.class);
        copy.freeCamera.enabled=false;copy.orbitCamera.enabled=false;copy.cinematic.enabled=false;
        copy.zoom.active=false;
        copy.normalize();
        return copy;
    }
    public static String exportText(){return COMPACT.toJson(portable(config));}
    public static void exportFile()throws IOException{writeAtomic(sharePath(),GSON.toJson(portable(config)));}
    public static String readShareFile()throws IOException{return readLimited(sharePath());}
    public static String readBackupFile()throws IOException{return readLimited(backupPath());}
    public static EyeConfig validateImport(String text){return portable(parse(text));}
    /** Validate before replacing; write backup and new settings before swapping the live reference. */
    public static void applyImport(EyeConfig next)throws IOException{
        next=portable(next);
        writeAtomic(backupPath(),GSON.toJson(config));
        writeAtomic(PATH,GSON.toJson(next));
        config=next;
    }
    public static void save(){
        config.normalize();
        try{writeAtomic(PATH,GSON.toJson(config));}
        catch(IOException e){System.err.println("[HS Eye Utils] Falha ao salvar configurações: "+e.getMessage());}
    }
}
