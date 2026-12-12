package fr.jdejaune.yellowenglish;
import android.media.session.MediaController;
import android.content.*;
import android.widget.*;
import android.view.*;
import android.media.session.*;
import android.os.*;
import static android.media.session.PlaybackState.*;
import static fr.jdejaune.yellowenglish.Main.*;

class Panel extends LinearLayout {
    int id,remaining;
    long pos=-1,from,to,deadline,refresh;
    boolean playing,waiting,slow;
    VideoView video;
    MediaController control;
    TextView handle,status,line,play,speed,repeat;
    LinearLayout body;
    String note="";
    long until;
    Panel(Context c,int index,VideoView local,Runnable exit){
        super(c);id=index;video=local;
        setOrientation(VERTICAL);setBackground(box(c,0xf51c2027,18));pad(this,6);
        LinearLayout top=row(this);
        handle=btn(top,local==null?"⠿  YE":"YE",()->fold());
        btn(top,"↶ 5 s",()->back(5000));
        play=btn(top,"Ⅱ",()->toggle());
        btn(top,"×",exit);
        body=column(this);
        body.setLayoutParams(new LinearLayout.LayoutParams(dp(c,285),-2));
        status=label(body,"",12,GOLD);
        line=label(body,"",15,WHITE);line.setMaxLines(3);line.setVisibility(GONE);
        LinearLayout a=row(body);
        btn(a,"↶ 10 s",()->back(10000));
        btn(a,"Réplique",()->loop(1));
        speed=btn(a,"0,75×",()->rate());
        LinearLayout b=row(body);
        btn(b,"× 3",()->loop(3));btn(b,"× 5",()->loop(5));btn(b,"× 10",()->loop(10));
        repeat=btn(b,"Stop",()->cancel("Boucle arrêtée"));
        LinearLayout d=row(body);
        btn(d,"EN",()->reveal(0));btn(d,"FR",()->reveal(1));
        btn(d,"− ½ s",()->shift(-500));btn(d,"+ ½ s",()->shift(500));
        if(local==null)fold();
    }
    void fold(){body.setVisibility(body.getVisibility()==VISIBLE?GONE:VISIBLE);}
    void message(String s){
        note=s;until=SystemClock.elapsedRealtime()+3000;
        if(body.getVisibility()==GONE)fold();
    }
    void cancel(String s){remaining=0;waiting=false;if(!s.isEmpty())message(s);}
    void shift(int delta){offset[id]+=delta;cancel("Décalage des textes  "+offset[id]/1000f+" s");}
    void reveal(int lang){
        if(tracks[id][lang]==null){message("Importer le fichier "+(lang==0?"anglais":"français")+" dans Yellow English");return;}
        if(pos<0){message("Position inconnue");return;}
        Track.Cue cue=tracks[id][lang].at(pos-offset[id],3000);
        if(cue==null){message("Aucun texte à cet instant");return;}
        if(line.getVisibility()==VISIBLE&&line.getText().toString().equals(cue.text)){line.setVisibility(GONE);return;}
        line.setText(cue.text);line.setVisibility(VISIBLE);
        line.removeCallbacks(hide);line.postDelayed(hide,5500);
    }
    Runnable hide=()->line.setVisibility(GONE);
    boolean can(long action){
        if(video!=null)return true;
        PlaybackState s=control==null?null:control.getPlaybackState();
        return s!=null&&(s.getActions()&action)!=0;
    }
    void toggle(){
        try{
            if(video!=null){if(playing)video.pause();else video.start();}
            else if(can((playing?ACTION_PAUSE:ACTION_PLAY)|ACTION_PLAY_PAUSE)){
                if(playing)control.getTransportControls().pause();else control.getTransportControls().play();
            }else message("Lecture ou pause indisponible");
        }catch(Exception e){message("Commande refusée");}
    }
    void rate(){
        try{
            float target=slow?1f:.75f;
            if(video!=null&&player!=null){player.setPlaybackParams(player.getPlaybackParams().setSpeed(target));if(!playing)video.pause();}
            else if(Build.VERSION.SDK_INT>=29&&can(ACTION_SET_PLAYBACK_SPEED))control.getTransportControls().setPlaybackSpeed(target);
            else {message("Vitesse à régler dans le lecteur");return;}
            message("Vitesse demandée  "+target+"×");
        }catch(Exception e){message("Vitesse refusée");}
    }
    boolean seek(long ms){
        try{
            if(pos>=0&&can(ACTION_SEEK_TO)){
                if(video!=null&&player!=null)player.seekTo(Math.max(0,ms),android.media.MediaPlayer.SEEK_CLOSEST);
                else control.getTransportControls().seekTo(Math.max(0,ms));
                return true;
            }
        }catch(Exception ignored){}
        cancel("Retour indisponible dans ce lecteur");return false;
    }
    void back(long ms){cancel("");seek(pos-ms);}
    void loop(int times){
        if(pos<0){message("Position inconnue");return;}
        Track t=tracks[id][0];
        Track.Cue cue=t==null?null:t.at(pos-offset[id],3000);
        from=cue==null?Math.max(0,pos-5000):Math.max(0,cue.start+offset[id]-100);
        to=cue==null?pos:cue.end+offset[id]+80;
        if(to-from<300){message("Avance un peu dans la vidéo");return;}
        remaining=times;
        message((cue==null?"Dernières secondes":"Réplique")+"  × "+times);
        restart();
    }
    void restart(){
        if(!seek(from))return;
        waiting=true;deadline=SystemClock.elapsedRealtime()+4500;
        if(!playing)toggle();
    }
    protected void onAttachedToWindow(){super.onAttachedToWindow();post(tick);}
    protected void onDetachedFromWindow(){removeCallbacks(tick);line.removeCallbacks(hide);cancel("");super.onDetachedFromWindow();}
    Runnable tick=new Runnable(){
        public void run(){
            try{update();}catch(Exception e){control=null;pos=-1;cancel("");status.setText("Lecteur en attente");}
            postDelayed(this,remaining>0?75:350);
        }
    };
    void update(){
        long now=SystemClock.elapsedRealtime();
        float speedNow=1;
        if(video!=null){
            pos=video.getCurrentPosition();playing=video.isPlaying();
            if(player!=null)speedNow=player.getPlaybackParams().getSpeed();
        }else{
            if(now>=refresh){control=((Bridge)getContext()).find(id);refresh=now+1200;}
            PlaybackState s=control==null?null:control.getPlaybackState();
            playing=s!=null&&s.getState()==STATE_PLAYING;
            if(s!=null)speedNow=s.getPlaybackSpeed();
            pos=s==null?-1:Track.position(s.getPosition(),playing&&s.getLastPositionUpdateTime()>0?Math.max(0,now-s.getLastPositionUpdateTime()):0,speedNow);
        }
        slow=speedNow>0&&speedNow<.99f;
        play.setText(playing?"Ⅱ":"▶");speed.setText(slow?"1×":"0,75×");
        if(remaining>0){
            if(pos<0)cancel("Position perdue");
            else if(waiting){
                if(pos>=from-1500&&pos<to&&pos<from+Math.max(300,(to-from)*3/4))waiting=false;
                else if(now>deadline)cancel("Retour non confirmé par le lecteur");
            }else if(pos>=to&&playing){
                if(--remaining>0)restart();
            }
        }
        repeat.setText(remaining>0?"■ "+remaining:"Stop");
        String diag=pos<0?"En attente de position":clock(pos)+"   •   retour "+(can(ACTION_SEEK_TO)?"oui":"non")+"   •   "+speedNow+"×";
        status.setText(now<until?note:diag);
    }
}
