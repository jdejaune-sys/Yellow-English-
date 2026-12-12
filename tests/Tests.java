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
        System.out.println("9 checks passed");
    }
}
