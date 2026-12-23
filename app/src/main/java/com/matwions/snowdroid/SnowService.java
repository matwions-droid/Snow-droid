package com.matwions.snowdroid;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.RemoteViews;
import java.util.*;

public class SnowService extends Service {
    static final String ACTION_UPDATE = "com.matwions.snowdroid.UPDATE";
    private WindowManager wm;
    private SnowView snowView;
    private WindowManager.LayoutParams params;
    private static final String CHANNEL = "snow_overlay";

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        Notification n = nb.setSmallIcon(android.R.drawable.ic_menu_gallery)
            .setContentTitle("Snow Screen")
            .setContentText("Снігопад працює поверх екрана")
            .setContentIntent(pi).setOngoing(true).build();
        startForeground(7, n);
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        snowView = new SnowView(this);
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(-1, -1, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        wm.addView(snowView, params);
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(CHANNEL, "Snow overlay", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        if (intent != null && ACTION_UPDATE.equals(intent.getAction()) && snowView != null) snowView.reload();
        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (snowView != null && wm != null) { snowView.stop(); wm.removeView(snowView); }
        stopForeground(true);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    static class Flake {
        float x,y,r,vy,vx,phase;
    }

    class SnowView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random random = new Random();
        private final ArrayList<Flake> flakes = new ArrayList<>();
        private final Handler handler = new Handler(Looper.getMainLooper());
        private int count=110, size=5, speed=5, wind=0;
        private boolean active=true;
        private final Runnable frame = new Runnable() {
            @Override public void run() { if(active) { invalidate(); handler.postDelayed(this, 32); } }
        };

        SnowView(Context c) { super(c); setLayerType(View.LAYER_TYPE_HARDWARE, null); reload(); handler.post(frame); }

        void reload() {
            android.content.SharedPreferences p=getSharedPreferences("snow", MODE_PRIVATE);
            count=p.getInt("flakes",110); size=p.getInt("size",5); speed=p.getInt("speed",5); wind=p.getInt("wind",0);
            while(flakes.size()<count) flakes.add(makeFlake(true));
            while(flakes.size()>count) flakes.remove(flakes.size()-1);
            invalidate();
        }

        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            for (Flake f : flakes) {
                f.x = random.nextFloat() * Math.max(1, w);
                f.y = random.nextFloat() * Math.max(1, h);
            }
        }

        Flake makeFlake(boolean anywhere) {
            Flake f=new Flake(); f.x=random.nextFloat()*Math.max(1,getWidth());
            f.y=anywhere?random.nextFloat()*Math.max(1,getHeight()):-10;
            f.r=(0.7f+random.nextFloat()*1.5f)*size;
            f.vy=(0.7f+random.nextFloat()*1.5f)*speed*0.32f;
            f.vx=(random.nextFloat()-0.5f)*0.7f; f.phase=random.nextFloat()*6.28f; return f;
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            paint.setColor(Color.WHITE);
            for(Flake f:flakes) {
                paint.setAlpha(110+(int)(random.nextFloat()*120));
                c.drawCircle(f.x,f.y,f.r,paint);
                f.y+=f.vy; f.x+=f.vx+wind*0.22f+(float)Math.sin(f.phase+=0.018f)*0.35f;
                if(f.y>h+12) { f.y=-10; f.x=random.nextFloat()*Math.max(1,w); }
                if(f.x<-15) f.x=w+10; if(f.x>w+15) f.x=-10;
            }
        }

        void stop() { active=false; handler.removeCallbacks(frame); }
    }
}
