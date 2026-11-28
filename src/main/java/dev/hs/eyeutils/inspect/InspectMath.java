package dev.hs.eyeutils.inspect;

/** Pure numeric policy shared by the inspect HUD and resource readers. */
public final class InspectMath {
    private InspectMath() {}
    public static float mining(float completed,float perTick,float partial){
        if(!Float.isFinite(completed)||!Float.isFinite(perTick)||!Float.isFinite(partial))return -1;
        return Math.max(0f,Math.min(1f,completed+Math.max(0f,Math.min(1f,partial))*Math.max(0f,perTick)));
    }
    public static int iconSlots(float points){
        if(!Float.isFinite(points)||points<=0)return 0;
        return (int)Math.min(11,Math.ceil(points/2.0));
    }
    public static int iconFill(float points,int slot){
        float amount=points-2*slot;
        return amount>=2?2:amount>0?1:0;
    }
    public static int alpha(int percent){return Math.round(255*Math.max(0,Math.min(100,percent))/100f);}
    public static double milliBuckets(long amount,long bucket){return (double)amount*1000/bucket;}
}
