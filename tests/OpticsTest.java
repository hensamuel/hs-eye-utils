import dev.hs.eyeutils.features.Optics;

public final class OpticsTest {
    private static void near(double a,double b,double eps){if(!Double.isFinite(a)||Math.abs(a-b)>eps)throw new AssertionError(a+" != "+b);}
    public static void main(String[] args){
        near(Optics.zoomFov(110,1),110,0);
        near(Optics.zoomFov(90,4),Math.toDegrees(2*Math.atan(.25)),1e-5);
        if(Optics.zoomFov(30,64)>=1)throw new AssertionError("high magnification clipped");
        near(Optics.wheel(4,.25,1,1,64),5,1e-12);
        near(Optics.wheel(5,.25,-1,1,64),4,1e-12);
        near(Optics.wheel(63,.25,3,1,64),64,0);
        near(Optics.wheel(1.1,.25,-3,1,64),1,0);
        var t=new Optics.Transition();
        t.retarget(4,.2,10);near(t.sample(10),1,1e-10);near(t.sample(10.1),2,1e-10);near(t.sample(10.2),4,0);
        t.retarget(16,.1,11);near(t.sample(11.05),8,1e-9);double partial=t.sample(11.06);t.retarget(1,.3,11.06);near(t.sample(11.06),partial,1e-10);near(t.sample(11.36),1,0);
        t.retarget(8,0,12);near(t.sample(12),8,0);t.reset();near(t.sample(13),1,0);
        near(Optics.angleDelta(179,-179),2,0);near(Optics.angleDelta(-179,179),-2,0);
        near(Optics.follow(1/60d,0),1,0);
        near(Optics.cinemaElevation(0),0,0);
        near(Optics.cinemaElevation(90),1.15,1e-9);
        near(Optics.cinemaElevation(-90),-1.15,1e-9);
        near(Optics.cinemaLook(90),.65,1e-9);
        near(Optics.cinemaLook(-90),-.65,1e-9);
        t.reset();t.retarget(4,.08,20);near(t.sample(20.04),2,1e-9);near(t.sample(20.08),4,0);
        near(Optics.movementYaw(0,1,0),-90,1e-9);
        near(Optics.movementYaw(0,-1,0),90,1e-9);
        near(Optics.angleDelta(180,Optics.movementYaw(0,0,-1)),0,1e-9);
        near(Optics.movementYaw(90,1,1),45,1e-9);
        // When attacking, movement keeps its world heading relative to the aimed player.
        near(Optics.relativeInput(0,-90,1)[0],1,1e-9);
        near(Optics.relativeInput(0,-90,1)[1],0,1e-9);
        near(Optics.relativeInput(90,0,1)[0],1,1e-9);
        near(Optics.relativeInput(90,0,1)[1],0,1e-9);
        near(Optics.rescaleFov(70,110,70),110,1e-5);
        near(Optics.rescaleFov(Optics.zoomFov(70,4),110,70),Optics.zoomFov(110,4),1e-5);
        double prev=0;
        for(int i=0;i<=100;i++){double f=Optics.bezier(i/100d,.12,.75,.45,1);if(f<prev||f>1)throw new AssertionError("curve not monotonic");prev=f;}
        near(Optics.bezier(.5,1d/3,1d/3,2d/3,2d/3),.5,1e-12);
        if(Optics.bezier(.2,.12,.75,.45,1)<.5)throw new AssertionError("fast start");
        t.reset();t.retarget(8,.2,30,.12,.75,.45,1);double middle=t.sample(30.05);t.retarget(1,.3,30.05,.55,0,.88,.25);near(t.sample(30.05),middle,1e-10);near(t.sample(30.35),1,0);
        for(int fps:new int[]{30,60,144,240}){
            var m=new Optics.Motion();double sum=0;
            for(int i=0;i<fps*4;i++)sum+=m.apply(i<fps?100d/fps:0,0,.25,.7,1d/fps)[0];
            near(sum,25,1e-4);m.reset();near(m.apply(0,0,1,.7,1d/fps)[0],0,0);
        }
        System.out.println("PASS: projection, scroll, fades, interruption, angle wrapping and mouse conservation (30/60/144/240 FPS)");
    }
}
