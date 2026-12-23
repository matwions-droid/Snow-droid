package com.matwions.snowdroid;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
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
        float x,y,r,vy,vx,phase,rotation,spin;
        int alpha;
        boolean crystal;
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
            Flake f=new Flake();
            f.x=random.nextFloat()*Math.max(1,getWidth());
            f.y=anywhere?random.nextFloat()*Math.max(1,getHeight()):-20;
            float depth=0.45f+random.nextFloat()*1.15f;
            f.r=(1.0f+random.nextFloat()*1.3f)*size*depth;
            f.vy=(0.55f+random.nextFloat()*1.25f)*speed*0.30f*depth;
            f.vx=(random.nextFloat()-0.5f)*0.55f;
            f.phase=random.nextFloat()*6.28f;
            f.rotation=random.nextFloat()*360f;
            f.spin=(random.nextFloat()-0.5f)*1.5f;
            f.alpha=105+random.nextInt(145);
            f.crystal=random.nextFloat()>0.28f;
            return f;
        }

        private void drawCrystal(Canvas canvas, Flake f) {
            float radius=f.r;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(Math.max(0.8f, radius*0.105f));
            paint.setColor(Color.WHITE);
            paint.setAlpha(f.alpha);
            canvas.save();
            canvas.rotate(f.rotation);
            // Six main arms and delicate forked branches form a tiny ice crystal.
            for(int arm=0; arm<6; arm++) {
                canvas.save();
                canvas.rotate(arm*60f);
                Path main=new Path();
                main.moveTo(0,0);
                main.lineTo(0,-radius);
                canvas.drawPath(main,paint);
                for(int branch=0; branch<2; branch++) {
                    float y= -radius*(0.38f+branch*0.25f);
                    float len=radius*(0.25f-branch*0.045f);
                    Path fork=new Path();
                    fork.moveTo(0,y);
                    fork.lineTo(-len*0.62f,y-len*0.72f);
                    fork.moveTo(0,y);
                    fork.lineTo(len*0.62f,y-len*0.72f);
                    canvas.drawPath(fork,paint);
                }
                canvas.restore();
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setAlpha(Math.min(255,f.alpha+25));
            canvas.drawCircle(0,0,Math.max(0.7f,radius*0.09f),paint);
            canvas.restore();
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            for(Flake f:flakes) {
                c.save();
                c.translate(f.x,f.y);
                if(f.crystal) {
                    drawCrystal(c,f);
                } else {
                    // Distant flakes look softer and more out of focus.
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(Color.WHITE);
                    paint.setAlpha(f.alpha/2);
                    c.drawCircle(0,0,f.r*1.35f,paint);
                    paint.setAlpha(f.alpha);
                    c.drawCircle(0,0,f.r*0.62f,paint);
                }
                c.restore();

                f.y+=f.vy;
                f.x+=f.vx+wind*0.20f+(float)Math.sin(f.phase+=0.018f)*0.42f;
                f.rotation+=f.spin;
                if(f.y>h+24) { f.y=-20; f.x=random.nextFloat()*Math.max(1,w); }
                if(f.x<-24) f.x=w+15;
                if(f.x>w+24) f.x=-15;
            }
        }

        void stop() { active=false; handler.removeCallbacks(frame); }
    }
}
