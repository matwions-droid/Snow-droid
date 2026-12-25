package com.matwions.snowdroid;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.*;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root, content;
    private TextView status;
    private Button snowTab, coldTab, toggle, coldToggle;
    private boolean coldPage=false;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs=getSharedPreferences("snow",MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.rgb(25,8,48));
        getWindow().setNavigationBarColor(Color.rgb(25,8,48));
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildUi();
        showIntro();
    }

    private void showIntro(){
        FrameLayout frame=new FrameLayout(this);
        frame.setBackground(new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            new int[]{0xFF10051F,0xFF542080,0xFF18072F}));
        LinearLayout splash=new LinearLayout(this); splash.setOrientation(LinearLayout.VERTICAL); splash.setGravity(Gravity.CENTER);
        frame.addView(splash,new FrameLayout.LayoutParams(-1,-1));
        TextView snow=text("❄",92,Color.WHITE); snow.setGravity(Gravity.CENTER); snow.setShadowLayer(dp(24),0,0,0xFFE16BFF);
        splash.addView(snow,new LinearLayout.LayoutParams(-1,dp(132)));
        TextView name=text("Snow-droid",36,Color.WHITE); name.setTypeface(null,1); name.setGravity(Gravity.CENTER); splash.addView(name);
        TextView line=text("WINTER IS EVERYWHERE",11,0xFFE8B8FF); line.setGravity(Gravity.CENTER); line.setLetterSpacing(.22f); line.setPadding(0,dp(8),0,dp(30)); splash.addView(line);
        TextView by=text("PRESENTED BY",12,0xFFD8B4F2); by.setGravity(Gravity.CENTER); splash.addView(by);
        TextView brand=text("PIG STUDIO",19,0xFFFF9CF2); brand.setTypeface(null,1); brand.setGravity(Gravity.CENTER); brand.setLetterSpacing(.18f); splash.addView(brand);
        ViewGroup host=(ViewGroup)findViewById(android.R.id.content); host.addView(frame,new ViewGroup.LayoutParams(-1,-1));
        snow.setScaleX(.25f); snow.setScaleY(.25f); snow.setRotation(-90f); snow.setAlpha(0f);
        name.setAlpha(0f); name.setTranslationY(dp(22)); line.setAlpha(0f); by.setAlpha(0f); brand.setAlpha(0f); brand.setTranslationY(dp(10));
        AnimatorSet iconAnim=new AnimatorSet(); iconAnim.playTogether(ObjectAnimator.ofFloat(snow,View.ALPHA,0f,1f),ObjectAnimator.ofFloat(snow,View.SCALE_X,.25f,1f),ObjectAnimator.ofFloat(snow,View.SCALE_Y,.25f,1f),ObjectAnimator.ofFloat(snow,View.ROTATION,-90f,0f)); iconAnim.setDuration(850);
        AnimatorSet titleAnim=new AnimatorSet(); titleAnim.playTogether(ObjectAnimator.ofFloat(name,View.ALPHA,0f,1f),ObjectAnimator.ofFloat(name,View.TRANSLATION_Y,dp(22),0f)); titleAnim.setDuration(550);
        ObjectAnimator lineAnim=ObjectAnimator.ofFloat(line,View.ALPHA,0f,1f); lineAnim.setDuration(450);
        ObjectAnimator byAnim=ObjectAnimator.ofFloat(by,View.ALPHA,0f,1f); byAnim.setDuration(400);
        AnimatorSet brandAnim=new AnimatorSet(); brandAnim.playTogether(ObjectAnimator.ofFloat(brand,View.ALPHA,0f,1f),ObjectAnimator.ofFloat(brand,View.TRANSLATION_Y,dp(10),0f)); brandAnim.setDuration(500);
        AnimatorSet sequence=new AnimatorSet(); sequence.playSequentially(iconAnim,titleAnim,lineAnim,byAnim,brandAnim); sequence.setInterpolator(new AccelerateDecelerateInterpolator());
        sequence.addListener(new AnimatorListenerAdapter(){ @Override public void onAnimationEnd(Animator a){
            new Handler(Looper.getMainLooper()).postDelayed(()->frame.animate().alpha(0f).setDuration(350).withEndAction(()->host.removeView(frame)).start(),650);
        }});
        sequence.start();
    }

    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String v,int size,int color){
        TextView t=new TextView(this); t.setText(v); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private android.graphics.drawable.GradientDrawable bg(int color,int radius){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private Button makeButton(int color){
        Button b=new Button(this); b.setAllCaps(false); b.setTextSize(14);
        b.setTextColor(Color.WHITE); b.setBackground(bg(color,22)); return b;
    }
    private void buildUi(){
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(24),dp(20),dp(28)); root.setBackgroundColor(Color.rgb(25,8,48));
        scroll.addView(root); setContentView(scroll);
        TextView icon=text("❄️",46,Color.WHITE); icon.setGravity(Gravity.CENTER);
        root.addView(icon,new LinearLayout.LayoutParams(-1,dp(62)));
        TextView title=text("Snow-droid",29,Color.WHITE); title.setGravity(Gravity.CENTER); title.setTypeface(null,1); root.addView(title);
        TextView sub=text("Зимові ефекти поверх екрана",14,0xFFD8C2EA); sub.setGravity(Gravity.CENTER);
        sub.setPadding(0,dp(4),0,dp(18)); root.addView(sub);
        status=text("",13,0xFFD8C2EA); status.setGravity(Gravity.CENTER); root.addView(status);
        LinearLayout actions=new LinearLayout(this); actions.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2); ap.setMargins(0,dp(12),0,dp(10)); root.addView(actions,ap);
        toggle=makeButton(0xFF8B35D6); actions.addView(toggle,new LinearLayout.LayoutParams(-1,dp(50)));
        toggle.setOnClickListener(v->toggleSnow());
        coldToggle=makeButton(0xFFB04BEA); LinearLayout.LayoutParams ctp=new LinearLayout.LayoutParams(-1,dp(50)); ctp.topMargin=dp(8); actions.addView(coldToggle,ctp);
        coldToggle.setOnClickListener(v->toggleCold());
        LinearLayout tabs=new LinearLayout(this); tabs.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,dp(48)); tp.setMargins(0,dp(12),0,dp(12)); root.addView(tabs,tp);
        snowTab=makeButton(0xFF8B35D6); coldTab=makeButton(0xFFB04BEA);
        tabs.addView(snowTab,new LinearLayout.LayoutParams(0,-1,1));
        LinearLayout.LayoutParams ctab=new LinearLayout.LayoutParams(0,-1,1); ctab.leftMargin=dp(8); tabs.addView(coldTab,ctab);
        snowTab.setOnClickListener(v->{coldPage=false;renderTab();});
        coldTab.setOnClickListener(v->{coldPage=true;renderTab();});
        content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); root.addView(content);
        refreshStatus(); renderTab();
    }
    private void renderTab(){
        content.removeAllViews();
        snowTab.setAlpha(coldPage?.58f:1f); coldTab.setAlpha(coldPage?1f:.58f);
        if(coldPage){
            section("🥶 НАЛАШТУВАННЯ РЕЖИМУ COLD");
            addSeek("Кількість смайликів","coldCount",0,12,2);
            addSeek("Швидкість польоту","coldSpeed",1,10,5);
            addSeek("Розмір смайликів","coldSize",40,160,90);
            addSeek("Сила вітру","coldWind",-10,10,0);
            TextView hint=text("Керуй кількістю, швидкістю, розміром і напрямком польоту смайликів незалежно від снігопаду.",13,0xFFD8C2EA);
            hint.setPadding(dp(4),dp(14),dp(4),0); content.addView(hint);
        }else{
            section("❄ НАЛАШТУВАННЯ СНІГОПАДУ");
            addSeek("Кількість сніжинок","flakes",0,250,110);
            addSeek("Швидкість падіння","speed",1,10,5);
            addSeek("Розмір сніжинок","size",2,12,5);
            addSeek("Сила вітру","wind",-5,5,0);
        }
    }
    private void section(String s){
        TextView t=text(s,13,0xFFD69AF2); t.setTypeface(null,1);
        t.setPadding(dp(4),dp(8),0,dp(8)); content.addView(t);
    }
    private void addSeek(String label,String key,int min,int max,int def){
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16),dp(12),dp(16),dp(8)); card.setBackground(bg(0xFF32134F,20));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.setMargins(0,dp(6),0,dp(6)); content.addView(card,cp);
        TextView heading=text("",15,Color.WHITE); card.addView(heading);
        SeekBar bar=new SeekBar(this); bar.setMax(max-min);
        if(android.os.Build.VERSION.SDK_INT>=21){bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFD45BFF));bar.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFFFFA6F2));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF68417D));}
        int value=prefs.getInt(key,def); value=Math.max(min,Math.min(max,value)); bar.setProgress(value-min);
        heading.setText(label+" · "+value); card.addView(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int p,boolean user){
                int v=p+min; heading.setText(label+" · "+v);
                if(user){prefs.edit().putInt(key,v).apply();updateService();}
            }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
    }
    private boolean running(){return prefs.getBoolean("running",false);}
    private boolean coldRunning(){return prefs.getBoolean("coldMode",false);}
    private void refreshStatus(){
        status.setText((running()?"❄ Сніг увімкнено":"Сніг вимкнено")+"   ·   "+(coldRunning()?"🥶 Cold увімкнено":"Cold вимкнено"));
        toggle.setText(running()?"Вимкнути снігопад":"Увімкнути снігопад");
        coldToggle.setText(coldRunning()?"Вимкнути режим Cold":"Увімкнути режим Cold");
    }
    private boolean overlayAllowed(){
        if(!Settings.canDrawOverlays(this)){
            Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()));
            startActivity(i); return false;
        } return true;
    }
    private void toggleSnow(){if(!overlayAllowed())return; prefs.edit().putBoolean("running",!running()).apply();syncService();refreshStatus();}
    private void toggleCold(){if(!overlayAllowed())return; prefs.edit().putBoolean("coldMode",!coldRunning()).apply();syncService();refreshStatus();}
    private void syncService(){
        if(running()||coldRunning()){
            Intent i=new Intent(this,SnowService.class); i.setAction(SnowService.ACTION_UPDATE);
            if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);
        }else stopService(new Intent(this,SnowService.class));
    }
    private void updateService(){
        if(running()||coldRunning()){
            Intent i=new Intent(this,SnowService.class).setAction(SnowService.ACTION_UPDATE);
            if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);
        }
    }
    @Override protected void onResume(){super.onResume();if(toggle!=null)refreshStatus();}
}
