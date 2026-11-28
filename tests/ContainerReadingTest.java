import dev.hs.eyeutils.inspect.ContainerReading;
import java.util.List;
import java.util.ArrayList;
public class ContainerReadingTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        var rows=new ArrayList<ContainerReading.Slot>();for(int i=0;i<54;i++)rows.add(new ContainerReading.Slot(i,"minecraft:diamond",64));
        var full=new ContainerReading(54,rows);check(ContainerReading.decode(full.encode()).equals(full));
        check(ContainerReading.decode("27").size()==27&&ContainerReading.decode("27").slots().isEmpty());
        for(String s:List.of("", "55", "27\n27|minecraft:stone|1", "27\n0|minecraft:stone|-1", "27\n0|bad id|1", "27\n0|minecraft:stone|1\n0|minecraft:stone|1", "x".repeat(8193)))check(ContainerReading.decode(s).equals(ContainerReading.NONE));
        check(new ContainerReading(27,List.of(new ContainerReading.Slot(99,"minecraft:stone",1))).encode().isEmpty());
        System.out.println("PASS inventory payload: all 54 slots, empty vs unavailable, malformed/duplicate/bounded data");
    }
}
