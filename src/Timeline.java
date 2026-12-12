package fr.jdejaune.yellowenglish;
class Timeline {
    long base,started;
    boolean running;
    long read(long now){return base+(running?Math.max(0,now-started):0);}
    void set(long ms,long now){base=Math.max(0,ms);started=now;}
    void toggle(long now){set(read(now),now);running=!running;}
    static long parse(String value){
        String[] parts=value.trim().split(":",-1);
        if(parts.length<2||parts.length>3)throw new IllegalArgumentException();
        long sec=0;
        for(int i=0;i<parts.length;i++){
            if(!parts[i].matches("[0-9]{1,4}"))throw new IllegalArgumentException();
            int v=Integer.parseInt(parts[i]);
            if(i>0&&v>59)throw new IllegalArgumentException();
            sec=sec*60+v;
        }
        return sec*1000;
    }
}
