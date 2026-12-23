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
    private static final String CHANNEL = "snow_overlay";

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        Notification n = nb.setSmallIcon(android.R.drawable.ic_menu_gallery)
            .setContentTitle("Snow Screen").setContentText("Зимові ефекти працюють")
            .setContentIntent(pi).setOngoing(true).build();
        startForeground(7, n);
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        snowView = new SnowView(this);
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1, type,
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
        if (snowView != null) snowView.reload();
        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (snowView != null && wm != null) { snowView.stop(); wm.removeView(snowView); }
        stopForeground(true);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    static class Flake { float x,y,r,vy,vx,phase,rotation,spin; int alpha; boolean crystal; }
    static class ColdSprite { float x,y,size,phase,rotation,spin; boolean face; }

    class SnowView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random random = new Random();
        private final ArrayList<Flake> flakes = new ArrayList<>();
        private final ArrayList<ColdSprite> sprites = new ArrayList<>();
        private final Handler handler = new Handler(Looper.getMainLooper());
        private int count=110, size=5, speed=5, wind=0;
        private int coldCount=2, coldSize=90, coldSpeed=5, coldWind=0;
        private boolean snowEnabled=true, coldEnabled=false, active=true;
        private final Runnable frame = new Runnable() {
            @Override public void run() { if(active) { invalidate(); handler.postDelayed(this, 32); } }
        };

        SnowView(Context c) { super(c); setLayerType(View.LAYER_TYPE_HARDWARE, null); reload(); handler.post(frame); }

        void reload() {
            android.content.SharedPreferences p=getSharedPreferences("snow", MODE_PRIVATE);
            snowEnabled=p.getBoolean("running",false);
            coldEnabled=p.getBoolean("coldMode",false);
            count=snowEnabled?p.getInt("flakes",110):0;
            size=p.getInt("size",5); speed=p.getInt("speed",5); wind=p.getInt("wind",0);
            coldCount=coldEnabled?p.getInt("coldCount",2):0;
            coldSize=p.getInt("coldSize",90); coldSpeed=p.getInt("coldSpeed",5); coldWind=p.getInt("coldWind",0);
            while(flakes.size()<count) flakes.add(makeFlake(true));
            while(flakes.size()>count) flakes.remove(flakes.size()-1);
            while(sprites.size()<coldCount) sprites.add(makeSprite(sprites.size()%2==0));
            while(sprites.size()>coldCount) sprites.remove(sprites.size()-1);
            for(ColdSprite sprite:sprites) sprite.size=dp(coldSize)*(sprite.face?1f:.94f);
            invalidate();
        }

        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w,h,oldw,oldh);
            for(Flake f:flakes) { f.x=random.nextFloat()*Math.max(1,w); f.y=random.nextFloat()*Math.max(1,h); }
            for(ColdSprite s:sprites) { s.x=random.nextFloat()*Math.max(1,w); s.y=random.nextFloat()*Math.max(1,h); }
        }

        Flake makeFlake(boolean anywhere) {
            Flake f=new Flake();
            f.x=random.nextFloat()*Math.max(1,getWidth()); f.y=anywhere?random.nextFloat()*Math.max(1,getHeight()):-20;
            float depth=0.45f+random.nextFloat()*1.15f;
            f.r=(1.0f+random.nextFloat()*1.3f)*size*depth;
            f.vy=(0.55f+random.nextFloat()*1.25f)*speed*0.30f*depth;
            f.vx=(random.nextFloat()-0.5f)*0.55f; f.phase=random.nextFloat()*6.28f;
            f.rotation=random.nextFloat()*360f; f.spin=(random.nextFloat()-0.5f)*1.5f;
            f.alpha=105+random.nextInt(145); f.crystal=random.nextFloat()>0.28f;
            return f;
        }

        ColdSprite makeSprite(boolean face) {
            ColdSprite s=new ColdSprite(); s.face=face;
            s.x=random.nextFloat()*Math.max(1,getWidth()); s.y=random.nextFloat()*Math.max(1,getHeight());
            s.size=dp(coldSize)*(face?1f:.94f); s.phase=random.nextFloat()*6.28f;
            s.rotation=random.nextFloat()*360f; s.spin=(random.nextFloat()-0.5f)*0.8f;
            return s;
        }

        private int dp(float v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }

        private void drawCrystal(Canvas canvas, Flake f) {
            float r=f.r; paint.setStyle(Paint.Style.STROKE); paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND); paint.setStrokeWidth(Math.max(0.8f,r*0.105f));
            paint.setColor(Color.WHITE); paint.setAlpha(f.alpha); canvas.save(); canvas.rotate(f.rotation);
            for(int arm=0;arm<6;arm++) {
                canvas.save(); canvas.rotate(arm*60f);
                Path p=new Path(); p.moveTo(0,0); p.lineTo(0,-r); canvas.drawPath(p,paint);
                for(int b=0;b<2;b++) {
                    float y=-r*(0.38f+b*0.25f), len=r*(0.25f-b*0.045f);
                    Path fork=new Path(); fork.moveTo(0,y); fork.lineTo(-len*0.62f,y-len*0.72f);
                    fork.moveTo(0,y); fork.lineTo(len*0.62f,y-len*0.72f); canvas.drawPath(fork,paint);
                }
                canvas.restore();
            }
            paint.setStyle(Paint.Style.FILL); paint.setAlpha(Math.min(255,f.alpha+25));
            canvas.drawCircle(0,0,Math.max(0.7f,r*0.09f),paint); canvas.restore();
        }

        private void drawFace(Canvas c,float s) {
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(-s/2,-s/2,s/2,s/2,0xFF39E4E6,0xFF008BEA,Shader.TileMode.CLAMP));
            c.drawCircle(0,0,s*0.47f,paint); paint.setShader(null);
            paint.setColor(0xFF0784D8); c.drawCircle(0,s*0.03f,s*0.47f,paint);
            paint.setColor(0xFF3CE0E4); c.drawCircle(-s*0.025f,-s*0.025f,s*0.435f,paint);
            paint.setColor(0xFFBDEBFF);
            RectF cap=new RectF(-s*.46f,-s*.47f,s*.18f,-s*.19f);
            c.drawOval(cap,paint);
            paint.setColor(0xFF56350D);
            c.drawCircle(-s*.16f,-s*.02f,s*.075f,paint); c.drawCircle(s*.16f,-s*.02f,s*.075f,paint);
            paint.setColor(0xFFB8D7E8);
            RectF mouth=new RectF(-s*.31f,s*.13f,s*.31f,s*.34f); c.drawRoundRect(mouth,s*.10f,s*.10f,paint);
            paint.setColor(Color.WHITE);
            RectF teeth=new RectF(-s*.29f,s*.15f,s*.29f,s*.32f); c.drawRoundRect(teeth,s*.08f,s*.08f,paint);
            paint.setColor(0xFFB5B5B5); paint.setStrokeWidth(s*.018f);
            for(int i=1;i<6;i++) c.drawLine(-s*.29f+i*s*.097f,s*.15f,-s*.29f+i*s*.097f,s*.32f,paint);
            c.drawLine(-s*.29f,s*.235f,s*.29f,s*.235f,paint);
            paint.setColor(0xFFBDEBFF);
            for(int k=0;k<3;k++) { float x=(k-1)*s*.34f, y=(k==0?s*.39f:-s*.29f); c.drawCircle(x,y,s*.045f,paint); }
        }

        private void drawCube(Canvas c,float s) {
            Path top=new Path(); top.moveTo(0,-s*.46f); top.lineTo(s*.46f,-s*.29f); top.lineTo(0,-s*.08f); top.lineTo(-s*.46f,-s*.29f); top.close();
            Path left=new Path(); left.moveTo(-s*.46f,-s*.29f); left.lineTo(0,-s*.08f); left.lineTo(0,s*.43f); left.lineTo(-s*.40f,s*.24f); left.close();
            Path right=new Path(); right.moveTo(s*.46f,-s*.29f); right.lineTo(0,-s*.08f); right.lineTo(0,s*.43f); right.lineTo(s*.40f,s*.24f); right.close();
            paint.setStyle(Paint.Style.FILL); paint.setColor(0xFF8FD9F5); c.drawPath(left,paint);
            paint.setColor(0xFF50BDEB); c.drawPath(right,paint);
            paint.setColor(0xFFB9EBFF); c.drawPath(top,paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(s*.055f); paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(Color.WHITE); c.drawPath(top,paint); c.drawPath(left,paint); c.drawPath(right,paint);
            paint.setStyle(Paint.Style.FILL); paint.setColor(0xFF72D3F5);
            c.drawOval(new RectF(-s*.14f,-s*.18f,s*.14f,s*.16f),paint);
            paint.setColor(0xFFD9F7FF); c.drawCircle(-s*.31f,s*.34f,s*.065f,paint);
            c.drawCircle(s*.29f,s*.42f,s*.055f,paint);
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); float w=getWidth(), h=getHeight();
            for(Flake f:flakes) {
                c.save(); c.translate(f.x,f.y);
                if(f.crystal) drawCrystal(c,f);
                else { paint.setStyle(Paint.Style.FILL); paint.setColor(Color.WHITE); paint.setAlpha(f.alpha/2);
                    c.drawCircle(0,0,f.r*1.35f,paint); paint.setAlpha(f.alpha); c.drawCircle(0,0,f.r*.62f,paint); }
                c.restore();
                f.y+=f.vy; f.x+=f.vx+wind*.20f+(float)Math.sin(f.phase+=.018f)*.42f; f.rotation+=f.spin;
                if(f.y>h+24) { f.y=-20; f.x=random.nextFloat()*Math.max(1,w); }
                if(f.x<-24) f.x=w+15; if(f.x>w+24) f.x=-15;
            }
            for(ColdSprite s:sprites) {
                c.save(); c.translate(s.x,s.y); c.rotate(s.rotation); c.scale(s.face?1f:1.04f,s.face?1f:1.04f);
                if(s.face) drawFace(c,s.size); else drawCube(c,s.size);
                c.restore();
                s.y+=(0.35f+coldSpeed*.22f)+(float)Math.sin(s.phase)*.55f;
                s.x+=coldWind*.32f+(float)Math.sin(s.phase+=.012f)*(0.45f+coldSpeed*.10f);
                s.rotation+=s.spin;
                if(s.y>h+s.size) { s.y=-s.size; s.x=random.nextFloat()*Math.max(1,w); }
                if(s.x<-s.size) s.x=w+s.size; if(s.x>w+s.size) s.x=-s.size;
            }
        }

        void stop() { active=false; handler.removeCallbacks(frame); }
    }
}
