package fr.jdejaune.yellowenglish;
import java.util.*;
import java.util.regex.*;

class Track {
    static class Cue {
        long start,end;
        String text;
        Cue(long s,long e,String t){start=s;end=e;text=t;}
    }
    List<Cue> cues = new ArrayList<>();
    static final String TIME="(?:(\\d{1,3}):)?(\\d{2}):(\\d{2})[.,](\\d{3})";
    static long ms(Matcher m,int i){
        return (m.group(i)==null?0:Long.parseLong(m.group(i))*3600000)
            +Long.parseLong(m.group(i+1))*60000+Long.parseLong(m.group(i+2))*1000+Long.parseLong(m.group(i+3));
    }
    Track(String raw){
        Pattern p=Pattern.compile("(?m)^"+TIME+"[ \\t]+-->[ \\t]+"+TIME+"[^\\n]*\\n");
        for(String block:raw.replace("\ufeff","").replace("\r","").split("\\n[ \\t]*\\n+")){
            Matcher m=p.matcher(block);
            if(!m.find())continue;
            String t=block.substring(m.end()).replaceAll("<[^>]+>","").replace("\n"," ").trim();
            long s=ms(m,1),e=ms(m,5);
            if(e>s&&!t.isEmpty())cues.add(new Cue(s,e,t));
        }
        cues.sort(Comparator.comparingLong(c->c.start));
        if(cues.isEmpty())throw new IllegalArgumentException();
    }
    Cue at(long pos,long gap){
        int l=0,h=cues.size();
        while(l<h){int mid=(l+h)/2;if(cues.get(mid).start<=pos)l=mid+1;else h=mid;}
        if(l==0)return null;
        Cue c=cues.get(l-1);
        return pos<c.end+gap?c:null;
    }
    static long position(long base,long elapsed,float rate){
        return base<0?-1:Math.max(0,base+Math.round(elapsed*(double)rate));
    }
}
