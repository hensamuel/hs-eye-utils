import dev.hs.eyeutils.features.ZoomTimeline;
import dev.hs.eyeutils.features.Optics;
import dev.hs.eyeutils.features.SpeedCurve;
import java.util.List;
public final class ZoomTimelineTest {
    private static void near(double x,double y){if(Math.abs(x-y)>1e-8)throw new AssertionError(x+" != "+y);}
    public static void main(String[] args){
        var points=ZoomTimeline.normalize(List.of(new ZoomTimeline.Point(.25,.2,0),new ZoomTimeline.Point(.75,.85,1),new ZoomTimeline.Point(1,1,0)));
        near(ZoomTimeline.progress(points,0),0);near(ZoomTimeline.progress(points,.25),.2);near(ZoomTimeline.progress(points,.75),.85);near(ZoomTimeline.progress(points,1),1);
        near(ZoomTimeline.progress(points,.125),.1);near(ZoomTimeline.progress(points,.375),.2+.65*.15625);
        double prev=0;for(int i=0;i<=1000;i++){double p=ZoomTimeline.progress(points,i/1000d);if(p<prev-1e-10||p>1)throw new AssertionError();prev=p;}
        var transition=new Optics.Transition();transition.retargetTimeline(6,.25,0,points);double current=transition.sample(.1);transition.retargetTimeline(1,.5,.1,ZoomTimeline.defaults());near(transition.sample(.1),current);near(transition.sample(.6),1);
        var old=SpeedCurve.ramps(.25,.35);var migrated=ZoomTimeline.fromSpeed(old);for(int i=0;i<=8;i++)near(ZoomTimeline.progress(migrated,i/8d),SpeedCurve.progress(old,i/8d));
        System.out.println("PASS timeline: keyframes, per-segment fade, monotonicity, interruption and legacy migration");
    }
}
