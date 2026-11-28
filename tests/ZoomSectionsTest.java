import dev.hs.eyeutils.features.ZoomSections;
import dev.hs.eyeutils.features.ZoomTimeline;
import java.util.List;
public final class ZoomSectionsTest {
    private static void near(double a,double b){if(Math.abs(a-b)>1e-8)throw new AssertionError(a+" != "+b);}
    public static void main(String[] args){
        var p=new ZoomSections.Plan(List.of(new ZoomSections.Divider(.5,.1)),List.of(),.3);
        near(ZoomSections.duration(p),.4);
        var timeline=ZoomSections.compile(p);
        near(ZoomTimeline.progress(timeline,.25),.5);
        var f=new ZoomSections.Plan(p.dividers(),List.of(new ZoomSections.Fader(.25,1)),p.tailSeconds());
        near(ZoomSections.duration(f),.4);
        near(ZoomTimeline.progress(ZoomSections.compile(f),.25),.5);
        double prev=0;for(int i=0;i<=1000;i++){double v=ZoomTimeline.progress(ZoomSections.compile(f),i/1000d);if(v<prev-1e-8)throw new AssertionError();prev=v;}
        System.out.println("PASS independent section times and faders");
    }
}
