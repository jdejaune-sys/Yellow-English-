package fr.jdejaune.yellowenglish;
import android.media.session.MediaController;
import android.service.notification.NotificationListenerService;
import android.content.*;
import android.media.session.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.PixelFormat;
import android.provider.Settings;

public class Bridge extends NotificationListenerService {
    static Bridge live;
    Panel panel;
    WindowManager manager;
    WindowManager.LayoutParams layout;
    static String[] ids={"com.netflix.mediaclient","com.amazon.avod.thirdpartyclient","com.google.android.youtube"};
    static String[] names={"Netflix","Prime Video","YouTube"};
    public void onListenerConnected(){live=this;}
    public void onListenerDisconnected(){clear();}
    public void onDestroy(){clear();super.onDestroy();}
    void clear(){if(live==this)live=null;close();}
    void close(){
        if(panel!=null){try{manager.removeView(panel);}catch(Exception ignored){}panel=null;}
    }
    MediaController find(int id){
        try{
            for(MediaController c:getSystemService(MediaSessionManager.class).getActiveSessions(new ComponentName(this,Bridge.class)))
                if(c.getPackageName().equals(ids[id]))return c;
        }catch(Exception ignored){}
        return null;
    }
    boolean show(int id){
        close();
        if(!Settings.canDrawOverlays(this))return false;
        manager=getSystemService(WindowManager.class);
        layout=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        layout.gravity=Gravity.TOP|Gravity.START;layout.x=24;layout.y=90;
        panel=new Panel(this,id,null,this::close);
        panel.handle.setOnTouchListener(new View.OnTouchListener(){
            float x,y;int sx,sy;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==0){x=e.getRawX();y=e.getRawY();sx=layout.x;sy=layout.y;}
                if(e.getAction()==2&&panel!=null){
                    layout.x=Math.max(0,sx+(int)(e.getRawX()-x));
                    layout.y=Math.max(0,sy+(int)(e.getRawY()-y));
                    try{manager.updateViewLayout(panel,layout);}catch(Exception ignored){}
                }
                if(e.getAction()==1&&Math.abs(e.getRawX()-x)+Math.abs(e.getRawY()-y)<16)v.performClick();
                return true;
            }
        });
        try{manager.addView(panel,layout);return true;}catch(Exception e){close();return false;}
    }
}
