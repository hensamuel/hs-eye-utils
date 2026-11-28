package dev.hs.eyeutils.inspect;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;

/** Read-only slot snapshots. A missing snapshot is distinct from an empty inventory. */
public record ContainerReading(int size,List<Slot> slots) {
    public static final int MAX_SLOTS=54, MAX_WIRE=8192;
    public record Slot(int index,String item,int count) {}
    public static final ContainerReading NONE=new ContainerReading(0,List.of());
    public ContainerReading {slots=List.copyOf(slots);}
    public String encode(){
        if(size<=0||size>MAX_SLOTS)return "";
        var out=new StringBuilder(Integer.toString(size));
        var seen=new HashSet<Integer>();
        for(Slot s:slots){if(!valid(s,size)||!seen.add(s.index()))return "";out.append('\n').append(s.index()).append('|').append(s.item()).append('|').append(s.count());}
        return out.length()>MAX_WIRE?"":out.toString();
    }
    private static boolean valid(Slot s,int size){return s.index()>=0&&s.index()<size&&s.count()>0&&s.count()<=999999&&s.item()!=null&&s.item().length()<=128&&s.item().matches("[a-z0-9_.-]+:[a-z0-9_./-]+");}
    public static ContainerReading decode(String wire){
        if(wire==null||wire.isEmpty()||wire.length()>MAX_WIRE)return NONE;
        try{
            String[] rows=wire.split("\n",-1);int size=Integer.parseInt(rows[0]);if(size<=0||size>MAX_SLOTS||rows.length>size+1)return NONE;
            var slots=new ArrayList<Slot>();var seen=new HashSet<Integer>();
            for(int i=1;i<rows.length;i++){String[] p=rows[i].split("\\|",-1);if(p.length!=3)return NONE;var s=new Slot(Integer.parseInt(p[0]),p[1],Integer.parseInt(p[2]));if(!valid(s,size)||!seen.add(s.index()))return NONE;slots.add(s);}
            return new ContainerReading(size,slots);
        }catch(IllegalArgumentException ex){return NONE;}
    }
}
