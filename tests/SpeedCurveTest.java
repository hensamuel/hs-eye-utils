import dev.hs.eyeutils.features.SpeedCurve;
import dev.hs.eyeutils.features.Optics;
import java.util.List;
public class SpeedCurveTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    static void near(double a,double b){check(Math.abs(a-b)<1e-9);}
    public static void main(String[] args){
        var p=SpeedCurve.defaults();near(SpeedCurve.progress(p,0),0);near(SpeedCurve.progress(p,1),1);
        double last=0;for(int i=0;i<=1000;i++){double v=SpeedCurve.progress(p,i/1000d);check(v>=last-1e-12&&v<=1);last=v;}
        var linear=List.of(new SpeedCurve.Point(0,0),new SpeedCurve.Point(1,0));near(SpeedCurve.progress(linear,.3),.3);
        var accelerating=List.of(new SpeedCurve.Point(0,0),new SpeedCurve.Point(1,1));near(SpeedCurve.progress(accelerating,.5),.25);
        var malformed=SpeedCurve.normalize(List.of(new SpeedCurve.Point(.5,Double.NaN),new SpeedCurve.Point(.7,3),new SpeedCurve.Point(.7,-1)));check(malformed.size()==3);near(malformed.get(1).speed(),0);
        var t=new Optics.Transition();t.retarget(4,.2,1,p);double m=t.sample(1.08);t.retarget(1,.3,1.08,p);near(t.sample(1.08),m);near(t.sample(1.38),1);
        var decelerating=List.of(new SpeedCurve.Point(0,1),new SpeedCurve.Point(1,0));
        near(SpeedCurve.progress(decelerating,.5),.75);
        for(double camera:new double[]{0,90,180,-135})for(double player:new double[]{0,90,-90,170})
            for(int left=-1;left<=1;left++)for(int forward=-1;forward<=1;forward++){
                if(left==0&&forward==0)continue;
                double heading=Optics.movementYaw(camera,left,forward);
                double[] input=Optics.relativeInput(player,heading,1);
                near(Math.hypot(input[0],input[1]),1);
                near(Optics.angleDelta(heading,Optics.movementYaw(player,input[0],input[1])),0);
            }
        var ramp=SpeedCurve.ramps(.25,.35);
        check(ramp.size()==4);near(ramp.get(1).time(),.25);near(ramp.get(2).time(),.65);
        near(SpeedCurve.progress(SpeedCurve.ramps(0,0),.37),.37);
        near(SpeedCurve.progress(SpeedCurve.ramps(.5,.5),.5),.5);
        near(SpeedCurve.progress(SpeedCurve.ramps(.5,0),.25),1d/12);
        near(SpeedCurve.progress(SpeedCurve.ramps(0,.5),.75),11d/12);
        System.out.println("PASS speed curve: endpoints, integration, monotonicity, invalid data and interrupted zoom");
    }
}
