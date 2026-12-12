package fr.jdejaune.yellowenglish;
import android.app.*;
import android.media.AudioManager;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import static fr.jdejaune.yellowenglish.Main.*;

public class Bubble extends Service {
    private WindowManager wm;
    private WindowManager.LayoutParams params;
    private LinearLayout shell,body;
    private TextView time,run,text,feedback;
    private LinearLayout transport,adjust;
    private long messageUntil;
    private int source;
    private Timeline timer;
    private final Handler h=new Handler(Looper.getMainLooper());
    public IBinder onBind(Intent i){return null;}
    public int onStartCommand(Intent intent,int flags,int startId){
        if(intent==null||"close".equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        clear();
        source=intent.getIntExtra("id",0);
        timer=timers[source];
        String name=intent.getStringExtra("name");
        try{
            NotificationManager nm=getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel("study","Bulle YE",NotificationManager.IMPORTANCE_LOW));
            PendingIntent close=PendingIntent.getService(this,1,new Intent(this,Bubble.class).setAction("close"),PendingIntent.FLAG_IMMUTABLE);
            PendingIntent open=PendingIntent.getActivity(this,2,new Intent(this,Main.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE);
            startForeground(23,new Notification.Builder(this,"study").setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("Yellow English • "+name).setContentText("Télécommande et sous-titres")
                .setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Fermer",close).build()).build());
            if(!Settings.canDrawOverlays(this))throw new SecurityException();
            mount(name);
        }catch(RuntimeException e){
            Toast.makeText(this,"Bulle indisponible. Vérifie la superposition dans Android.",Toast.LENGTH_LONG).show();
            stopSelf();
        }
        return START_NOT_STICKY;
    }
    private void mount(String name){
        wm=getSystemService(WindowManager.class);
        params=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.START;params.x=dp(this,12);params.y=dp(this,72);
        shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackground(box(this,0xf71c2027,19));
        LinearLayout head=row(shell);head.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
        TextView handle=btn(head,"YE",()->{
            boolean expand=body.getVisibility()!=View.VISIBLE;
            shell.setMinimumWidth(dp(this,expand?292:55));
            body.setVisibility(expand?View.VISIBLE:View.GONE);
            for(int i=1;i<head.getChildCount();i++)head.getChildAt(i).setVisibility(body.getVisibility());
            if(!expand){hide();setClockMode(false);}
            update();
        });
        gold(handle);handle.setContentDescription("Déplier ou réduire la bulle. Glisser pour déplacer.");
        handle.setOnTouchListener(new View.OnTouchListener(){
            float x,y;int sx,sy;boolean moved;
            public boolean onTouch(View v,MotionEvent e){
                float dx=e.getRawX()-x,dy=e.getRawY()-y;
                switch(e.getActionMasked()){
                    case MotionEvent.ACTION_DOWN:
                        x=e.getRawX();y=e.getRawY();sx=params.x;sy=params.y;moved=false;break;
                    case MotionEvent.ACTION_MOVE:
                        if(Math.hypot(dx,dy)>dp(Bubble.this,6))moved=true;
                        if(moved)move(sx+(int)dx,sy+(int)dy);break;
                    case MotionEvent.ACTION_UP:if(!moved)v.performClick();break;
                }
                return true;
            }
        });
        time=btn(head,"Chrono",()->setClockMode(adjust.getVisibility()!=View.VISIBLE));
        time.setVisibility(View.GONE);
        btn(head,"×",this::stopSelf).setVisibility(View.GONE);
        body=column(shell);body.setLayoutParams(new LinearLayout.LayoutParams(dp(this,292),-2));
        body.setVisibility(View.GONE);
        transport=column(body);
        feedback=label(transport,"Lecteur sélectionné par Android",12,MUTED);
        LinearLayout keys=row(transport);
        gold(btn(keys,"Lecture",()->sendKey(KeyEvent.KEYCODE_MEDIA_PLAY,"Lecture")));
        gold(btn(keys,"Pause",()->sendKey(KeyEvent.KEYCODE_MEDIA_PAUSE,"Pause")));
        btn(keys,"▶ / Ⅱ",()->sendKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,"Bascule"))
            .setContentDescription("Alterner lecture et pause");
        LinearLayout seek=row(transport);
        btn(seek,"«  Recul",()->sendKey(KeyEvent.KEYCODE_MEDIA_REWIND,"Recul"));
        btn(seek,"Avance  »",()->sendKey(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,"Avance"));
        adjust=column(body);
        adjust.setVisibility(View.GONE);
        TextView clockLabel=label(adjust,"Chrono des textes",13,MUTED);
        clockLabel.setTag("timer");
        LinearLayout controls=row(adjust);
        run=btn(controls,"Départ",()->{timer.toggle(SystemClock.elapsedRealtime());update();});
        for(int step:new int[]{-5,-1,1,5})btn(controls,(step>0?"+":"")+step,()->{
            long now=SystemClock.elapsedRealtime();timer.set(timer.read(now)+step*1000L,now);hide();update();
        });
        LinearLayout reveal=row(body);
        btn(reveal,"Anglais",()->show(0));btn(reveal,"Français",()->show(1));btn(reveal,"Masquer",this::hide);
        text=label(body,"",16,WHITE);text.setMaxLines(3);hide();
        wm.addView(shell,params);h.post(tick);
    }
    private void setClockMode(boolean clockMode){
        adjust.setVisibility(clockMode?View.VISIBLE:View.GONE);
        transport.setVisibility(clockMode?View.GONE:View.VISIBLE);
        time.setText(clockMode?"Lecteur":"Chrono");
        hide();
        update();
    }
    private void sendKey(int code,String label){
        long down=SystemClock.uptimeMillis();
        AudioManager audio=getSystemService(AudioManager.class);
        try{
            MediaKeys.press(code,(action,key)->audio.dispatchMediaKeyEvent(
                new KeyEvent(down,SystemClock.uptimeMillis(),action,key,0)));
            feedback.setText(label+" • touche envoyée à Android");
        }catch(RuntimeException e){
            feedback.setText(label+" • envoi impossible");
        }
        messageUntil=SystemClock.elapsedRealtime()+2400;
    }
    private void move(int x,int y){
        if(shell==null||!shell.isAttachedToWindow())return;
        android.util.DisplayMetrics d=getResources().getDisplayMetrics();
        params.x=Math.max(0,Math.min(x,d.widthPixels-shell.getWidth()));
        params.y=Math.max(0,Math.min(y,d.heightPixels-shell.getHeight()));
        try{wm.updateViewLayout(shell,params);}catch(RuntimeException e){stopSelf();}
    }
    public void onConfigurationChanged(android.content.res.Configuration c){
        super.onConfigurationChanged(c);h.post(()->move(dp(this,12),dp(this,48)));
    }
    private void hide(){text.setVisibility(View.GONE);h.removeCallbacks(clearText);}
    private final Runnable clearText=this::hide;
    private void show(int lang){
        Track t=tracks[source][lang];
        Track.Cue cue=t==null?null:t.at(timer.read(SystemClock.elapsedRealtime()),3000);
        text.setText(t==null?"Importe le fichier "+(lang==0?"anglais":"français")+" dans Yellow English.":cue==null?"Aucun texte à cet instant. Vérifie le chrono.":cue.text);
        text.setVisibility(View.VISIBLE);h.removeCallbacks(clearText);h.postDelayed(clearText,7000);
    }
    private void update(){
        if(body.getVisibility()!=View.VISIBLE)return;
        long now=SystemClock.elapsedRealtime();
        if(now>=messageUntil)feedback.setText("Lecteur sélectionné par Android");
        ((TextView)adjust.findViewWithTag("timer")).setText("Chrono des textes    "+clock(timer.read(now)));
        run.setText(timer.running?"Pause":"Départ");
    }
    private final Runnable tick=new Runnable(){
        public void run(){
            if(!Settings.canDrawOverlays(Bubble.this)){stopSelf();return;}
            update();h.postDelayed(this,800);
        }
    };
    private void clear(){
        h.removeCallbacksAndMessages(null);
        if(shell!=null){try{wm.removeViewImmediate(shell);}catch(RuntimeException ignored){}shell=null;}
    }
    public void onDestroy(){clear();super.onDestroy();}
}
