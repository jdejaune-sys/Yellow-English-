package fr.jdejaune.yellowenglish;

import android.app.*;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;

import android.net.Uri;
import android.os.*;

import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;

public class Main extends Activity {
    static final int GOLD=0xffffd538,WHITE=0xfffafaf7,MUTED=0xffb7bfcc,BG=0xff101216;
    static Track[][] tracks=new Track[4][2];
    static long[] offset=new long[4];
    static MediaPlayer player;
    int id,requestId;
    VideoView video;
    String[] apps={"com.netflix.mediaclient","com.amazon.avod.thirdpartyclient","com.google.android.youtube"};
    String[] names={"Netflix","Prime Video","YouTube"};
    static Timeline[] timers={new Timeline(),new Timeline(),new Timeline()};
    TextView counter,answer;
    Runnable pulse=new Runnable(){
        public void run(){
            if(counter!=null&&id<3){
                counter.setText(clock(timers[id].read(SystemClock.elapsedRealtime())));
                handler.postDelayed(this,250);
            }
        }
    };
    void manual(LinearLayout p){
        LinearLayout remote=card(p,"Télécommande Android");
        gold(btn(remote,"Bulle YE  +  "+names[id],()->bubble(true)));
        label(remote,"Lance une vidéo puis touche YE. Lecture, Pause, Recul et Avance ciblent le lecteur choisi par Android. Si un autre lecteur tourne, il peut recevoir la commande.",14,MUTED);
        LinearLayout tools=row(remote);
        btn(tools,"Tester la bulle",()->bubble(false));
        btn(tools,"Fermer la bulle",()->stopService(new Intent(this,Bubble.class)));
        label(remote,"Autorise Yellow English à apparaître par-dessus les autres applis. Touche YE pour déplier, fais glisser pour déplacer. Certains lecteurs peuvent masquer la bulle.",14,MUTED);
        Timeline timer=timers[id];
        LinearLayout c=card(p,"Repère manuel   •   "+names[id]);
        LinearLayout first=row(c);
        counter=label(first,"00:00",24,GOLD);
        counter.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        TextView start=btn(first,timer.running?"Pause chrono":"Démarrer chrono",()->{});
        start.setOnClickListener(v->{
            timer.toggle(SystemClock.elapsedRealtime());
            start.setText(timer.running?"Pause chrono":"Démarrer chrono");
        });
        LinearLayout pos=row(c);
        EditText field=new EditText(this);
        field.setHint("mm:ss");field.setSingleLine(true);field.setTextSize(17);
        field.setInputType(android.text.InputType.TYPE_CLASS_DATETIME | android.text.InputType.TYPE_DATETIME_VARIATION_TIME);
        pos.addView(field,new LinearLayout.LayoutParams(0,-2,1));
        btn(pos,"Caler",()->{
            try{timer.set(Timeline.parse(field.getText().toString()),SystemClock.elapsedRealtime());field.setText("");answer.setText("");pulseNow();}
            catch(Exception e){toast("Exemple  12:45 ou 1:02:30");}
        });
        for(int shift:new int[]{-5,5})btn(pos,shift<0?"−5 s":"+5 s",()->{
            long n=SystemClock.elapsedRealtime();timer.set(timer.read(n)+1000*shift,n);answer.setText("");pulseNow();
        });
        LinearLayout show=row(c);
        for(int j=0;j<2;j++){
            int k=j;
            btn(show,j==0?"Voir anglais":"Voir français",()->{
                Track t=tracks[id][k];
                if(t==null){toast("Importe le fichier correspondant ci-dessous.");return;}
                Track.Cue cue=t.at(timer.read(SystemClock.elapsedRealtime()),3000);
                answer.setText(cue==null?"Aucune réplique à cet instant":cue.text);
            });
        }
        btn(show,"Masquer",()->answer.setText(""));
        answer=label(c,"",17,WHITE);
        label(c,"Importe les textes ci-dessous. Saisis le temps écoulé dans l’épisode puis touche Caler. Le chrono est indépendant du lecteur. Après une pause ou une publicité, recale-le. Seules les touches multimédias dans la bulle envoient des commandes au lecteur.",14,MUTED);
        pulseNow();
    }
    int pending=-1;
    void bubble(boolean launch){
        if(!android.provider.Settings.canDrawOverlays(this)){
            pending=launch?1:0;
            try{
                toast("Sélectionne Yellow English puis autorise la superposition et reviens ici.");
                startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));
            }catch(Exception e){pending=-1;toast("Active la superposition dans les accès spéciaux Android.");}
            return;
        }
        try{
            startForegroundService(new Intent(this,Bubble.class).putExtra("id",id).putExtra("name",names[id]));
        }catch(Exception e){toast("Démarrage de la bulle refusé.");return;}
        if(launch){
            Intent target=getPackageManager().getLaunchIntentForPackage(apps[id]);
            if(target==null){toast("Ouvre "+names[id]+" manuellement.");return;}
            try{startActivity(target);}catch(Exception e){toast("Application indisponible");}
        }
    }
    void pulseNow(){handler.removeCallbacks(pulse);pulse.run();}
    FrameLayout root;
    ScrollView scroll;
    int savedY;
    Handler handler=new Handler(Looper.getMainLooper());
    static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
    static void pad(View v,int n){int d=dp(v.getContext(),n);v.setPadding(d,d,d,d);}
    static GradientDrawable box(Context c,int color,int r){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(c,r));return g;
    }
    static LinearLayout layout(ViewGroup parent,int axis){
        LinearLayout l=new LinearLayout(parent.getContext());l.setOrientation(axis);parent.addView(l,-1,-2);return l;
    }
    static LinearLayout row(ViewGroup p){return layout(p,LinearLayout.HORIZONTAL);}
    static LinearLayout column(ViewGroup p){return layout(p,LinearLayout.VERTICAL);}
    static TextView label(ViewGroup p,String s,int size,int color){
        TextView t=new TextView(p.getContext());t.setText(s);t.setTextSize(size);t.setTextColor(color);pad(t,6);p.addView(t,-1,-2);return t;
    }
    static TextView btn(LinearLayout p,String text,Runnable action){
        Context c=p.getContext();TextView t=new TextView(c);t.setText(text);t.setTextSize(14);
        t.setGravity(Gravity.CENTER);t.setMinWidth(dp(c,49));t.setMinHeight(dp(c,44));
        t.setPadding(dp(c,5),dp(c,5),dp(c,5),dp(c,5));t.setTextColor(WHITE);
        t.setBackground(box(c,0xff303641,12));t.setOnClickListener(v->action.run());t.setFocusable(true);
        boolean horizontal=p.getOrientation()==LinearLayout.HORIZONTAL;
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(horizontal?-2:-1,-2,horizontal?1:0);
        int m=dp(c,3);lp.setMargins(m,m,m,m);p.addView(t,lp);return t;
    }
    static void gold(TextView t){t.setTextColor(BG);t.setBackground(box(t.getContext(),GOLD,12));}
    static String clock(long millis){return String.format(Locale.FRANCE,"%02d:%02d",millis/60000,millis/1000%60);}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    protected void onCreate(Bundle b){
        super.onCreate(b);
        id=getPreferences(0).getInt("id",0);
        if(b!=null)requestId=b.getInt("request");
        root=new FrameLayout(this);root.setBackgroundColor(BG);
        root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
        setContentView(root);home();
    }
    protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putInt("request",requestId);}
    LinearLayout card(LinearLayout p,String title){
        LinearLayout c=column(p);c.setBackground(box(this,0xff1d2128,20));pad(c,11);
        ((LinearLayout.LayoutParams)c.getLayoutParams()).topMargin=dp(this,14);
        TextView t=label(c,title,18,WHITE);t.setTypeface(null,1);return c;
    }
    void home(){
        if(video!=null){video.stopPlayback();video=null;player=null;}
        root.removeAllViews();scroll=new ScrollView(this);root.addView(scroll);
        LinearLayout p=column(scroll);pad(p,15);
        label(p,"Y E    /    LAB     0.4",12,GOLD);
        label(p,"Yellow English",31,WHITE).setTypeface(null,1);
        label(p,"Écoute en VO. Affiche le texte quand tu en as besoin.",15,MUTED);
        LinearLayout a=row(p);
        for(int i=0;i<4;i++){
            int n=i;
            TextView t=btn(a,i==3?"Local":names[i],()->{

                if(id!=n)stopService(new Intent(this,Bubble.class));
                id=n;getPreferences(0).edit().putInt("id",n).apply();savedY=0;home();
            });
            t.setTextSize(13);((LinearLayout.LayoutParams)t.getLayoutParams()).width=0;
            if(id==i)gold(t);
        }
        counter=null;
        if(id!=3)manual(p);
        LinearLayout e=card(p,id==3?"01   Textes facultatifs":"Sous-titres de l’épisode");
        label(e,id==3?"SRT ou VTT en UTF-8. Sans repère anglais, la boucle reprend les 5 dernières secondes.":"Importe un fichier SRT ou VTT UTF-8 par langue. Le français est facultatif.",14,MUTED);
        for(int j=0;j<2;j++){
            int k=j;Track tr=tracks[id][j];
            btn(e,(j==0?"Anglais":"Français")+(tr==null?"   +   Importer":"   •   "+tr.cues.size()+" lignes   /   Remplacer"),()->pick(k+1));
        }
        btn(e,"Effacer les textes et le décalage",()->{tracks[id]=new Track[2];offset[id]=0;if(id<3){stopService(new Intent(this,Bubble.class));timers[id]=new Timeline();}home();});
        label(e,"Les textes restent en mémoire jusqu’à leur suppression ou l’arrêt du processus. Remplace-les quand tu changes d’épisode.",13,MUTED);
        if(id==3){
            LinearLayout d=card(p,"02   Vidéo sur le téléphone");
            gold(btn(d,"Choisir une vidéo",()->pick(3)));
            label(d,"Aucune autorisation spéciale requise. Touche YE pour réduire les commandes et × pour revenir.",14,MUTED);
        }
        scroll.post(()->scroll.scrollTo(0,savedY));
    }
    protected void onResume(){super.onResume();pulseNow();
        if(pending>=0){
            int mode=pending;pending=-1;
            if(android.provider.Settings.canDrawOverlays(this))bubble(mode==1);
            else toast("Superposition non autorisée. Réessaie après activation.");
        }}
    protected void onPause(){handler.removeCallbacks(pulse);if(video!=null)video.pause();super.onPause();}
    protected void onDestroy(){if(video!=null){video.stopPlayback();player=null;}super.onDestroy();}
    void pick(int code){
        requestId=id;savedY=scroll.getScrollY();
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(code==3?"video/*":"*/*");
        try{startActivityForResult(i,code);}catch(Exception e){toast("Sélecteur de fichiers indisponible");}
    }
    protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        if(code==3){watch(uri);return;}
        int source=requestId;
        new Thread(()->{
            try(InputStream in=getContentResolver().openInputStream(uri);ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] buf=new byte[8192];int n;
                while((n=in.read(buf))!=-1){if(out.size()+n>2097152)throw new IOException();out.write(buf,0,n);}
                Track t=new Track(out.toString("UTF-8"));
                runOnUiThread(()->{tracks[source][code-1]=t;if(!isDestroyed()&&video==null)home();});
            }catch(Exception e){runOnUiThread(()->toast("Fichier illisible. Choisis un SRT ou VTT UTF-8 de 2 Mo maximum."));}
        }).start();
    }
    void watch(Uri uri){
        root.removeAllViews();counter=null;video=new VideoView(this);
        root.addView(video,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
        android.widget.MediaController bar=new android.widget.MediaController(this);
        video.setMediaController(bar);bar.setAnchorView(video);
        video.setOnPreparedListener(mp->{player=mp;video.start();});
        video.setOnErrorListener((mp,w,x)->{toast("Vidéo non compatible. Essaie un MP4 H.264.");home();return true;});
        root.addView(new Panel(this,3,video,this::home),new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END));
        video.setVideoURI(uri);
    }
    public void onBackPressed(){if(video!=null)home();else super.onBackPressed();}
}
