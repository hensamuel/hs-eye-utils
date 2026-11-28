package dev.hs.eyeutils.features;

/** Pure camera math, independent of game state and testable without Minecraft. */
public final class Optics {
    private Optics() {}
    public static double clamp(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }
    public static double wheel(double current, double step, double notches, double min, double max) {
        return clamp(current * Math.pow(1 + step, notches), min, max);
    }
    public static float zoomFov(float base, double magnification) {
        if (magnification <= 1) return base;
        double half = Math.toRadians(clamp(base, 1, 179) / 2);
        return (float)Math.max(.05, Math.toDegrees(2 * Math.atan(Math.tan(half) / magnification)));
    }
    public static double smoothStep(double t) { t=clamp(t,0,1); return t*t*(3-2*t); }
    public static double follow(double dt, double smoothing) {
        return smoothing <= 0 ? 1 : -Math.expm1(-Math.max(0,dt)/(.015 + .45*smoothing*smoothing));
    }
    public static double angleDelta(double from, double to) {
        return ((to-from+180)%360+360)%360-180;
    }
    /** Soft vertical follow: the subject remains in frame even at extreme look angles. */
    public static double cinemaElevation(double pitch) {
        return 1.15 * Math.sin(Math.toRadians(clamp(pitch,-90,90)));
    }
    public static double cinemaLook(double pitch) {
        return .65 * Math.sin(Math.toRadians(clamp(pitch,-90,90)));
    }
    /** Monotonic cubic Bézier easing: solve the time coordinate, then evaluate progress. */
    public static double bezier(double time,double x1,double y1,double x2,double y2){
        if(time<=0)return 0;if(time>=1)return 1;
        double lo=0,hi=1;
        for(int i=0;i<48;i++){
            double mid=(lo+hi)*.5;
            if(cubic(mid,x1,x2)<time)lo=mid;else hi=mid;
        }
        return cubic((lo+hi)*.5,y1,y2);
    }
    private static double cubic(double t,double a,double b){
        double u=1-t;return 3*u*u*t*a+3*u*t*t*b+t*t*t;
    }
    public static double movementYaw(double cameraYaw,double left,double forward){
        return cameraYaw+Math.toDegrees(Math.atan2(-left,forward));
    }
    /** Movement relative to the real player's yaw, preserving a chosen world heading. */
    public static double[] relativeInput(double playerYaw,double worldHeading,double speed){
        double angle=Math.toRadians(angleDelta(playerYaw,worldHeading));
        return new double[]{-Math.sin(angle)*speed,Math.cos(angle)*speed};
    }
    /** Rescale a projection without replacing a zoom ratio already supplied by another mod. */
    public static float rescaleFov(float incoming,float configured,float baseline){
        if(!Float.isFinite(incoming)||!Float.isFinite(configured)||!Float.isFinite(baseline)||baseline<=0)return incoming;
        double ratio=Math.tan(Math.toRadians(clamp(configured,1,179)/2))/Math.tan(Math.toRadians(clamp(baseline,1,179)/2));
        return (float)Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(clamp(incoming,.01,179)/2))*ratio));
    }
    /** A retargetable finite-duration transition in log-magnification space. */
    public static final class Transition {
        private double from=1, target=1, start, duration;
        private double x1=1d/3,y1=0,x2=2d/3,y2=1;
        private java.util.List<SpeedCurve.Point> speed;
        private java.util.List<ZoomTimeline.Point> timeline;
        public double target() { return target; }
        public double sample(double time) {
            if(duration<=0 || time>=start+duration) return target;
            double t=timeline!=null?ZoomTimeline.progress(timeline,(time-start)/duration):speed==null?bezier((time-start)/duration,x1,y1,x2,y2):SpeedCurve.progress(speed,(time-start)/duration);
            return Math.exp(Math.log(from)+(Math.log(target)-Math.log(from))*t);
        }
        public void retarget(double next, double seconds, double now) {
            retarget(next,seconds,now,1d/3,0,2d/3,1);
        }
        public void retarget(double next,double seconds,double now,double a,double b,double c,double d){
            if(next==target)return;
            from=sample(now); target=next; start=now; duration=Math.max(0,seconds);
            x1=a;y1=b;x2=c;y2=d;speed=null;timeline=null;
        }
        public void retarget(double next,double seconds,double now,java.util.List<SpeedCurve.Point> points){
            if(next==target)return;
            from=sample(now);target=next;start=now;duration=Math.max(0,seconds);speed=SpeedCurve.normalize(points);timeline=null;
        }
        public void retargetTimeline(double next,double seconds,double now,java.util.List<ZoomTimeline.Point> points){
            if(next==target)return;
            from=sample(now);target=next;start=now;duration=Math.max(0,seconds);timeline=ZoomTimeline.normalize(points);speed=null;
        }
        public void reset() { from=target=1; start=duration=0;speed=null;timeline=null; }
    }
    /** Time-based mouse filter; consumes movement once, with a decaying remainder. */
    public static final class Motion {
        private double pendingX,pendingY;
        public double[] apply(double x,double y,double gain,double smoothing,double dt) {
            pendingX+=x*gain; pendingY+=y*gain;
            double a=follow(dt,smoothing);
            double dx=pendingX*a,dy=pendingY*a;
            pendingX-=dx;pendingY-=dy;
            if(Math.abs(pendingX)<.00001) {dx+=pendingX;pendingX=0;}
            if(Math.abs(pendingY)<.00001) {dy+=pendingY;pendingY=0;}
            return new double[]{dx,dy};
        }
        public void reset(){pendingX=pendingY=0;}
    }
}
