import dev.hs.eyeutils.inspect.InspectMath;

public final class InspectMathTest {
    static void check(boolean condition){if(!condition)throw new AssertionError();}
    static void near(double a,double b){check(Math.abs(a-b)<1e-6);}
    public static void main(String[] args){
        near(InspectMath.mining(.4f,.2f,.5f),.5);
        near(InspectMath.mining(.95f,.2f,1),1);
        near(InspectMath.mining(.4f,-1,1),.4);
        near(InspectMath.mining(0,.3f,2),.3);
        near(InspectMath.mining(Float.NaN,1,1),-1);
        check(InspectMath.iconSlots(20)==10);
        check(InspectMath.iconSlots(19)==10);
        check(InspectMath.iconSlots(5000)==11);
        check(InspectMath.iconSlots(Float.POSITIVE_INFINITY)==0);
        check(InspectMath.iconFill(19,9)==1);
        check(InspectMath.iconFill(18,9)==0);
        check(InspectMath.iconFill(20,9)==2);
        check(InspectMath.alpha(50)==128);
        near(InspectMath.milliBuckets(81000,81000),1000);
        near(InspectMath.milliBuckets(40500,81000),500);
        System.out.println("PASS: mining interpolation, full/half/empty icons, opacity, bucket units and bounds");
    }
}
