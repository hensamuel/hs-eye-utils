package dev.hs.eyeutils.inspect;

import java.util.ArrayList;
import java.util.List;

/** Bounded wire representation of a machine measurement. No NBT, full ItemStacks or executable data. */
public record MachineReading(Kind kind, String label, String value, long amount, long capacity) {
    public enum Kind { ENERGY, FLUID, PROCESS, STATUS, ITEM }
    public MachineReading {
        if (kind == null || amount < 0 || capacity < 0) throw new IllegalArgumentException("invalid measurement");
        label = clean(label, 72); value = clean(value, 100);
    }
    private static String clean(String value, int limit) {
        String s = value == null ? "" : value.replaceAll("[\\p{Cntrl}\\|]", " ");
        return s.length() > limit ? s.substring(0, limit) : s;
    }
    public float fraction() { return capacity == 0 ? -1 : (float)Math.min(1.0, (double)amount / capacity); }
    public String text() { return label + ": " + value; }
    public int color() { return switch(kind) {case ENERGY -> 0xFFFFC45A; case FLUID -> 0xFF72C6FF; case PROCESS -> 0xFFB989FF; case STATUS, ITEM -> 0xFFDDDDDD;}; }
    public static String encode(List<MachineReading> readings) {
        var out = new StringBuilder(); int count = 0;
        for (var r : readings) {
            if (count >= 6) break;
            String row = r.kind+"|"+r.amount+"|"+r.capacity+"|"+r.label+"|"+r.value;
            if(out.length()+row.length()+1>512) break;
            if(!out.isEmpty())out.append('\n');
            out.append(row); count++;
        }
        return out.toString();
    }
    public static List<MachineReading> decode(String wire) {
        if(wire==null||wire.length()>512)return List.of();
        var out = new ArrayList<MachineReading>();
        for(String row:wire.split("\n",-1)) {
            if(out.size()>=6)break;
            String[] p=row.split("\\|",-1); if(p.length!=5)continue;
            try {out.add(new MachineReading(Kind.valueOf(p[0]),p[3],p[4],Long.parseLong(p[1]),Long.parseLong(p[2])));}
            catch(IllegalArgumentException ignored) { }
        }
        return List.copyOf(out);
    }
}
