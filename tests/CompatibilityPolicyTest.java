import dev.hs.eyeutils.compat.CompatibilityPolicy;
import java.util.HashSet;
import java.util.Set;

public final class CompatibilityPolicyTest {
    public static void main(String[] args) {
        String[] ids={"zoomify","appleskin","camerautils"};
        for(int mask=0;mask<8;mask++) {
            Set<String> mods=new HashSet<>(Set.of("sodium","iris","betterthirdperson"));
            for(int i=0;i<ids.length;i++)if((mask&(1<<i))!=0)mods.add(ids[i]);
            var p=CompatibilityPolicy.detect(mods::contains);
            if(p.zoom()!=((mask&5)==0)||p.food()!=((mask&2)==0)||p.fixed()!=((mask&4)==0))throw new AssertionError("Incorrect policy: "+mods);
            if(mods.contains("zoomify")&&!"Zoomify".equals(p.zoomProvider()))throw new AssertionError("Zoomify priority");
            if(!mods.contains("zoomify")&&mods.contains("camerautils")&&!"Camera Utils".equals(p.zoomProvider()))throw new AssertionError("Camera Utils fallback");
            if(mods.contains("appleskin")&&!"AppleSkin".equals(p.foodProvider()))throw new AssertionError("AppleSkin attribution");
        }
        System.out.println("PASS: 8 combinations of optional mods; Sodium/Iris/Better Third Person do not change the policy");
    }
}
