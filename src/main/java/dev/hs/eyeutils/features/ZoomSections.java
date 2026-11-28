package dev.hs.eyeutils.features;
import java.util.*;
/** Positions represent visual progress, not elapsed time. A divider owns the time of its preceding section. */
public final class ZoomSections {
    private ZoomSections(){}
    public static final int MAX_MARKERS=10;
    public record Divider(double position,double seconds){}
    public record Fader(double position,double strength){}
    public record Plan(List<Divider> dividers,List<Fader> faders,double tailSeconds){}
    public static Plan defaults(double seconds){return new Plan(List.of(),List.of(new Fader(.5,1)),seconds);}
    private static double finite(double x,double fallback){return Double.isFinite(x)?x:fallback;}
    public static Plan normalize(Plan raw){
        if(raw==null)return defaults(.25);
        var div=new TreeMap<Double,Divider>();var fades=new TreeMap<Double,Fader>();
        if(raw.dividers()!=null)for(var d:raw.dividers())if(d!=null&&Double.isFinite(d.position())&&div.size()<MAX_MARKERS){
            double x=Math.clamp(d.position(),.001,.999);div.put(x,new Divider(x,Math.clamp(finite(d.seconds(),.1),0,3)));}
        if(raw.faders()!=null)for(var d:raw.faders())if(d!=null&&Double.isFinite(d.position())&&fades.size()<MAX_MARKERS){
            double x=Math.clamp(d.position(),.001,.999);fades.put(x,new Fader(x,Math.clamp(finite(d.strength(),0),0,1)));}
        return new Plan(List.copyOf(div.values()),List.copyOf(fades.values()),Math.clamp(finite(raw.tailSeconds(),.25),0,3));
    }
    public static double duration(Plan p){return p.tailSeconds()+p.dividers().stream().mapToDouble(Divider::seconds).sum();}
    public static Plan fromTimeline(List<ZoomTimeline.Point> old,double seconds){
        var list=ZoomTimeline.normalize(old);var d=new ArrayList<Divider>();var f=new ArrayList<Fader>();
        double prev=0;
        for(int i=1;i<list.size();i++){
            var a=list.get(i-1);var b=list.get(i);double x=b.progress();
            if(i<list.size()-1&&x>prev+.001&&x<.999&&d.size()<MAX_MARKERS){
                d.add(new Divider(x,(b.time()-a.time())*seconds));prev=x;
            }
            if(b.fade()>0&&x>a.progress()&&f.size()<MAX_MARKERS)f.add(new Fader((x+a.progress())/2,b.fade()));
        }
        double used=d.stream().mapToDouble(Divider::seconds).sum();
        return normalize(new Plan(d,f,Math.max(0,seconds-used)));
    }
    public static List<ZoomTimeline.Point> compile(Plan raw){
        Plan p=normalize(raw);double total=duration(p);
        if(total<=1e-9)return ZoomTimeline.defaults();
        var positions=new TreeSet<Double>();positions.add(0d);positions.add(1d);
        for(var d:p.dividers())positions.add(d.position());
        for(var f:p.faders())positions.add(f.position());
        // A fader governs both neighboring intervals, with the nearest marker winning ties.
        var out=new ArrayList<ZoomTimeline.Point>();out.add(new ZoomTimeline.Point(0,0,0));
        double last=0,lastTime=0;
        for(double x:positions){if(x==0)continue;
            double time=timeAt(p,x)/total;
            double fade=0;
            for(var f:p.faders())if(Math.abs(f.position()-last)<1e-9||Math.abs(f.position()-x)<1e-9)fade=Math.max(fade,f.strength());
            if(time<=lastTime+1e-9&&x<1){last=x;continue;}
            out.add(new ZoomTimeline.Point(x==1?1:time,x,fade));last=x;lastTime=time;
        }
        return ZoomTimeline.normalize(out);
    }
    private static double timeAt(Plan p,double x){
        double previous=0,elapsed=0;
        for(var d:p.dividers()){
            if(x<=d.position())return elapsed+d.seconds()*(x-previous)/(d.position()-previous);
            elapsed+=d.seconds();previous=d.position();
        }
        return elapsed+p.tailSeconds()*(x-previous)/(1-previous);
    }
}
