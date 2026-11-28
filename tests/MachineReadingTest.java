import dev.hs.eyeutils.inspect.MachineReading;
import java.util.ArrayList;
import java.util.List;
public class MachineReadingTest {
    static void check(boolean test){if(!test)throw new AssertionError();}
    public static void main(String[] args){
        var energy=new MachineReading(MachineReading.Kind.ENERGY,"Energia","500 / 1000 E",500,1000);
        var water=new MachineReading(MachineReading.Kind.FLUID,"minecraft:water","250 / 1000 mB",250,1000);
        check(energy.fraction()==.5f && water.fraction()==.25f);
        check(MachineReading.decode(MachineReading.encode(List.of(energy,water))).equals(List.of(energy,water)));
        check(MachineReading.decode("bad|0|5|a|b\nENERGY|-1|1|x|y").isEmpty());
        check(MachineReading.decode("x".repeat(513)).isEmpty());
        var oversized=new MachineReading(MachineReading.Kind.STATUS,"a|b\nc","z".repeat(1000),0,0);
        check(!oversized.label().contains("|") && !oversized.label().contains("\n") && oversized.value().length()==100);
        check(oversized.fraction()==-1);
        var rows=new ArrayList<MachineReading>();for(int i=0;i<50;i++)rows.add(energy);
        String bounded=MachineReading.encode(rows);check(bounded.length()<=512&&MachineReading.decode(bounded).size()==6);
        check(new MachineReading(MachineReading.Kind.PROCESS,"x","y",Long.MAX_VALUE,1).fraction()==1);
        check(new MachineReading(MachineReading.Kind.PROCESS,"x","y",0,5).fraction()==0);
        System.out.println("PASS: machine measurements, malformed messages, bounds, delimiters, zero and overflow");
    }
}
