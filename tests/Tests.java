package fr.jdejaune.yellowenglish;
public class Tests{
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        Track t=new Track("\ufeff1\r\n00:00:02,000 --> 00:00:04,000\r\n<i>Hi</i>\r\nthere\r\n\r\n2\n00:00:06,000 --> 00:00:08,100\nTest");
        check(t.at(1999,0)==null);
        check(t.at(2000,0).text.equals("Hi there"));
        check(t.at(4000,0)==null);
        check(t.at(4100,500).start==2000);
        check(t.at(6000,3000).end==8100);
        check(new Track("WEBVTT\n\n00:01.100 --> 00:03.501 align:start\nYes").at(1500,0).end==3501);
        check(Track.position(2000,1000,.75f)==2750);
        check(Track.position(-1,500,1)==-1);
        try{new Track("bad");throw new AssertionError();}catch(IllegalArgumentException ok){}
        check(Timeline.parse("12:45")==765000);
        check(Timeline.parse("1:02:30")==3750000);
        try{Timeline.parse("00:61");throw new AssertionError();}catch(IllegalArgumentException ok){}
        Timeline timer=new Timeline();
        timer.toggle(100);check(timer.read(1100)==1000);
        timer.set(3000,1200);check(timer.read(2200)==4000);
        timer.toggle(2200);check(timer.read(3300)==4000);
        timer.set(-500,3300);check(timer.read(4000)==0);
        for(int code:new int[]{126,127,85,89,90}){
            StringBuilder events=new StringBuilder();
            MediaKeys.press(code,(action,key)->events.append(action).append("/").append(key).append(" "));
            check(events.toString().equals("0/"+code+" 1/"+code+" "));
        }
        try{MediaKeys.press(87,(action,key)->{throw new AssertionError();});throw new AssertionError();}
        catch(IllegalArgumentException expected){}
        System.out.println("22 checks passed");
    }
}
