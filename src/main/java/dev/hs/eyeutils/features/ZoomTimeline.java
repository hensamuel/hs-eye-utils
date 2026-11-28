package dev.hs.eyeutils.features;
import java.util.*;
/** Keyframes: time and progress are fractions; fade belongs to the segment ending at this point. */
public final class ZoomTimeline {
    private ZoomTimeline() {}
    public record Point(double time,double progress,double fade) {}
    public static final int MAX_POINTS=24;
    public static List<Point> defaults(){return List.of(new Point(0,0,0),new Point(1,1,1));}
    public static List<Point> fromSpeed(List<SpeedCurve.Point> speed){
        var out=new ArrayList<Point>();out.add(new Point(0,0,0));
        for(int i=1;i<=8;i++){double t=i/8d;out.add(new Point(t,SpeedCurve.progress(speed,t),0));}
        return List.copyOf(out);
    }
    public static List<Point> normalize(List<Point> raw){
        if(raw==null||raw.isEmpty())return defaults();
        var sorted=new TreeMap<Double,Point>();
        for(Point p:raw){if(p==null||!Double.isFinite(p.time())||!Double.isFinite(p.progress())||!Double.isFinite(p.fade()))continue;
            double t=Optics.clamp(p.time(),0,1);if(t==0)continue;
            if(t==1||sorted.size()<MAX_POINTS-2)sorted.put(t,new Point(t,Optics.clamp(p.progress(),0,1),Optics.clamp(p.fade(),0,1)));}
        var out=new ArrayList<Point>();out.add(new Point(0,0,0));double prev=0;
        for(Point p:sorted.values()){if(p.time()>=1)break;prev=Math.max(prev,p.progress());out.add(new Point(p.time(),prev,p.fade()));}
        Point end=sorted.get(1d);out.add(new Point(1,1,end==null?1:end.fade()));return List.copyOf(out);
    }
    public static double progress(List<Point> points,double t){
        t=Optics.clamp(t,0,1);if(t<=0||t>=1)return t;
        for(int i=1;i<points.size();i++){Point a=points.get(i-1),b=points.get(i);if(t<=b.time()){
            double u=(t-a.time())/(b.time()-a.time());double v=u+(Optics.smoothStep(u)-u)*b.fade();
            return a.progress()+(b.progress()-a.progress())*v;
        }}return 1;
    }
}
