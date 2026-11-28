package dev.hs.eyeutils.features;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/** Non-negative piecewise linear speed; normalized integral is the easing progress. */
public final class SpeedCurve {
    public record Point(double time, double speed) {}
    public static final int MAX_POINTS=32;
    public static List<Point> defaults(){return List.of(new Point(0,.2),new Point(.5,.9),new Point(1,.1));}
    /** Ramp durations are fractions of the full transition, each at most one half. */
    public static List<Point> ramps(double acceleration,double deceleration){
        double a=Double.isFinite(acceleration)?Optics.clamp(acceleration,0,.5):.25;
        double d=Double.isFinite(deceleration)?Optics.clamp(deceleration,0,.5):.35;
        var points=new ArrayList<Point>();
        points.add(new Point(0,a>0?0:1));
        if(a>0)points.add(new Point(a,1));
        if(1-d>a&&d>0)points.add(new Point(1-d,1));
        points.add(new Point(1,d>0?0:1));
        return List.copyOf(points);
    }
    public static List<Point> normalize(List<Point> input){
        var points=new TreeMap<Double,Double>();
        if(input!=null)for(Point p:input){
            if(p==null||!Double.isFinite(p.time())||!Double.isFinite(p.speed()))continue;
            double x=Optics.clamp(p.time(),0,1),y=Optics.clamp(p.speed(),0,1);
            if(x==0||x==1||points.size()<MAX_POINTS-2||points.containsKey(x))points.put(x,y);
        }
        if(points.isEmpty())return defaults();
        points.putIfAbsent(0d,points.firstEntry().getValue());points.putIfAbsent(1d,points.lastEntry().getValue());
        var out=new ArrayList<Point>();points.forEach((x,y)->out.add(new Point(x,y)));return List.copyOf(out);
    }
    public static double progress(List<Point> points,double time){
        double t=Optics.clamp(time,0,1);if(t<=0||t>=1)return t;
        double area=0,partial=0;
        for(int i=1;i<points.size();i++){
            Point a=points.get(i-1),b=points.get(i);double dx=b.time()-a.time();
            if(dx<=0)continue;
            area+=dx*(a.speed()+b.speed())*.5;
            double q=Optics.clamp(t-a.time(),0,dx);
            partial+=q*(a.speed()+.5*(b.speed()-a.speed())*q/dx);
        }
        return area<=1e-12?t:Optics.clamp(partial/area,0,1);
    }
}
