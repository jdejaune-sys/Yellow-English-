package fr.jdejaune.yellowenglish;
import android.media.session.MediaController;
import android.app.*;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.session.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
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
    TextView diagnosis;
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
        label(p,"Y E    /    LAB     0.1",12,GOLD);
        label(p,"Yellow English",31,WHITE).setTypeface(null,1);
        label(p,"Écoute en VO. Affiche le texte quand tu en as besoin.",15,MUTED);
        LinearLayout a=row(p);
        for(int i=0;i<4;i++){
            int n=i;
            TextView t=btn(a,i==3?"Local":Bridge.names[i],()->{
                if(Bridge.live!=null)Bridge.live.close();
                id=n;getPreferences(0).edit().putInt("id",n).apply();savedY=0;home();
            });
            t.setTextSize(13);((LinearLayout.LayoutParams)t.getLayoutParams()).width=0;
            if(id==i)gold(t);
        }
        diagnosis=null;
        if(id!=3){
            LinearLayout c=card(p,"01   Connexion Android");
            label(c,"L’accès aux notifications permet de repérer le lecteur actif. Android accorde un accès large. Yellow English ne lit pas le contenu des messages et n’a pas accès à Internet.",14,MUTED);
            btn(c,"Accès aux notifications",()->settings(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
            btn(c,"Affichage par-dessus les applis",()->settings(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
            LinearLayout d=card(p,"02   "+Bridge.names[id]);
            diagnosis=label(d,"",14,GOLD);
            label(d,"Démarre la bulle, puis lance un épisode en anglais. Touche YE pour déplier les commandes ou déplace la bulle en faisant glisser YE.",14,MUTED);
            gold(btn(d,"Activer la bulle et ouvrir "+Bridge.names[id],this::launch));
            LinearLayout ops=row(d);
            btn(ops,"Fermer la bulle",()->{if(Bridge.live!=null)Bridge.live.close();});
            btn(ops,"Copier le bilan",()->{
                getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Yellow English",Bridge.names[id]+" • "+diagnosis.getText()));
                toast("Bilan copié sans titre ni contenu de notification.");
            });
            label(d,"Le lecteur peut masquer la bulle ou refuser les commandes annoncées. YouTube utilise ici son application externe.",13,MUTED);
        }
        LinearLayout e=card(p,id==3?"01   Textes facultatifs":"03   Textes facultatifs");
        label(e,"SRT ou VTT en UTF-8 pour cet épisode. Le fichier anglais définit les répliques. Sans repère, la boucle reprend les 5 dernières secondes.",14,MUTED);
        for(int j=0;j<2;j++){
            int k=j;Track tr=tracks[id][j];
            btn(e,(j==0?"Anglais":"Français")+(tr==null?"   +   Importer":"   •   "+tr.cues.size()+" lignes   /   Remplacer"),()->pick(k+1));
        }
        btn(e,"Effacer les textes et le décalage",()->{tracks[id]=new Track[2];offset[id]=0;home();});
        label(e,"Les textes restent en mémoire jusqu’à leur suppression ou l’arrêt du processus. Remplace-les quand tu changes d’épisode.",13,MUTED);
        if(id==3){
            LinearLayout d=card(p,"02   Vidéo sur le téléphone");
            gold(btn(d,"Choisir une vidéo",()->pick(3)));
            label(d,"Aucune autorisation spéciale requise. Touche YE pour réduire les commandes et × pour revenir.",14,MUTED);
        }
        scroll.post(()->scroll.scrollTo(0,savedY));update();
    }
    void settings(Intent i){try{startActivity(i);}catch(Exception e){toast("Ouvre les accès spéciaux dans les réglages Android.");}}
    void launch(){
        if(Bridge.live==null){toast("Active l’accès aux notifications puis reviens ici.");return;}
        if(!Bridge.live.show(id)){toast("Vérifie l’autorisation d’affichage par-dessus les applis.");return;}
        Intent i=getPackageManager().getLaunchIntentForPackage(Bridge.ids[id]);
        if(i==null)toast("Ouvre manuellement "+Bridge.names[id]);else settings(i);
    }
    void update(){
        if(diagnosis==null)return;
        Bridge b=Bridge.live;
        String s="Notifications "+(b==null?"à activer":"OK")+"   •   Superposition "+(Settings.canDrawOverlays(this)?"OK":"à activer");
        MediaController m=b==null?null:b.find(id);
        PlaybackState st=m==null?null:m.getPlaybackState();
        if(st==null)s+="\nEn attente du lecteur";
        else{
            s+="\nPosition "+(st.getPosition()<0?"inconnue":clock(st.getPosition()))+"   •   "+st.getPlaybackSpeed()+"×\nCommandes annoncées";
            long[] flags={PlaybackState.ACTION_PLAY|PlaybackState.ACTION_PLAY_PAUSE,PlaybackState.ACTION_PAUSE|PlaybackState.ACTION_PLAY_PAUSE,PlaybackState.ACTION_SEEK_TO,PlaybackState.ACTION_SET_PLAYBACK_SPEED};
            String[] names={"Lecture","Pause","Retour précis","Vitesse"};
            for(int j=0;j<4;j++)s+="\n"+names[j]+((st.getActions()&flags[j])!=0?"   oui":"   non");
        }
        diagnosis.setText(s);
    }
    Runnable monitor=new Runnable(){public void run(){update();handler.postDelayed(this,1200);}};
    protected void onResume(){super.onResume();monitor.run();}
    protected void onPause(){handler.removeCallbacks(monitor);if(video!=null)video.pause();super.onPause();}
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
        root.removeAllViews();diagnosis=null;video=new VideoView(this);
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
