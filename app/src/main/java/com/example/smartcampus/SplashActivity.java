package com.example.smartcampus;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SplashActivity extends AppCompatActivity {

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private ObjectAnimator floatingAnimator;
    private ObjectAnimator progressAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Load Saved Appearance Mode
        SharedPreferences preferences =
                getSharedPreferences(
                        "smart_campus_settings",
                        MODE_PRIVATE
                );

        String savedMode =
                preferences.getString("appearance_mode", "system");

        if (savedMode.equals("light")) {

            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
            );

        } else if (savedMode.equals("dark")) {

            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
            );

        } else {

            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            );
        }

        setContentView(R.layout.activity_splash);

        FrameLayout capContainer =
                findViewById(R.id.splashCapContainer);

        TextView logo = findViewById(R.id.splashLogo);
        TextView title = findViewById(R.id.splashTitle);
        TextView quote = findViewById(R.id.splashQuote);
        TextView loading = findViewById(R.id.splashLoading);
        ProgressBar progress = findViewById(R.id.splashProgress);

        // Create Graduation Cap
        GraduationCapView cap =
                new GraduationCapView(this);

        capContainer.addView(
                cap,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                )
        );

        // Cap Bounce Animation
        cap.setAlpha(0f);
        cap.setTranslationY(-dp(110));

        cap.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(1300)
                .setInterpolator(new BounceInterpolator())
                .start();

        // Logo Zoom Animation
        logo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setStartDelay(650)
                .setDuration(900)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // App Title
        title.animate()
                .alpha(1f)
                .setStartDelay(1250)
                .setDuration(800)
                .start();

        // Tagline
        quote.animate()
                .alpha(1f)
                .setStartDelay(1750)
                .setDuration(800)
                .start();

        // Loading Text
        loading.animate()
                .alpha(1f)
                .setStartDelay(2200)
                .setDuration(600)
                .start();

        // Progress Bar
        progress.animate()
                .alpha(1f)
                .setStartDelay(2200)
                .setDuration(600)
                .start();

        progressAnimator =
                ObjectAnimator.ofInt(
                        progress,
                        "progress",
                        0,
                        100
                );

        progressAnimator.setStartDelay(2200);
        progressAnimator.setDuration(2200);

        progressAnimator.setInterpolator(
                new DecelerateInterpolator()
        );

        progressAnimator.start();

        // Gentle Cap Floating Animation
        floatingAnimator =
                ObjectAnimator.ofFloat(
                        cap,
                        "translationY",
                        0f,
                        -dp(5)
                );

        floatingAnimator.setDuration(1000);

        floatingAnimator.setRepeatMode(
                ValueAnimator.REVERSE
        );

        floatingAnimator.setRepeatCount(
                ValueAnimator.INFINITE
        );

        handler.postDelayed(() -> {
            floatingAnimator.start();
        }, 1400);

        // Open Login Automatically
        handler.postDelayed(() -> {

            startActivity(
                    new Intent(
                            SplashActivity.this,
                            LoginActivity.class
                    )
            );

            overridePendingTransition(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
            );

            finish();

        }, 4800);
    }

    private float dp(float value) {
        return value * getResources()
                .getDisplayMetrics().density;
    }

    // Custom Graduation Cap Drawing
    private static class GraduationCapView extends View {

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        public GraduationCapView(Context context) {
            super(context);
            setLayerType(
                    View.LAYER_TYPE_SOFTWARE,
                    null
            );
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();

            if (w == 0 || h == 0) {
                return;
            }

            canvas.save();

            // Cap Top Diamond
            Path top = new Path();

            top.moveTo(w * 0.50f, h * 0.12f);
            top.lineTo(w * 0.96f, h * 0.43f);
            top.lineTo(w * 0.50f, h * 0.70f);
            top.lineTo(w * 0.04f, h * 0.43f);
            top.close();

            paint.setStyle(Paint.Style.FILL);

            paint.setColor(
                    Color.parseColor("#604681")
            );

            paint.setShadowLayer(
                    8f,
                    0f,
                    4f,
                    Color.parseColor("#66513B70")
            );

            canvas.drawPath(top, paint);
            paint.clearShadowLayer();

            // Lower Cap Band
            Path band = new Path();

            band.moveTo(w * 0.29f, h * 0.53f);

            band.quadTo(
                    w * 0.50f,
                    h * 0.68f,
                    w * 0.71f,
                    h * 0.53f
            );

            band.lineTo(w * 0.68f, h * 0.82f);

            band.quadTo(
                    w * 0.50f,
                    h * 0.96f,
                    w * 0.32f,
                    h * 0.82f
            );

            band.close();

            paint.setColor(
                    Color.parseColor("#8C70B0")
            );

            canvas.drawPath(band, paint);

            // Golden Tassel
            paint.setColor(
                    Color.parseColor("#E8C58C")
            );

            paint.setStrokeWidth(4f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStyle(Paint.Style.STROKE);

            canvas.drawLine(
                    w * 0.94f,
                    h * 0.43f,
                    w * 0.84f,
                    h * 0.84f,
                    paint
            );

            paint.setStyle(Paint.Style.FILL);

            canvas.drawCircle(
                    w * 0.84f,
                    h * 0.85f,
                    w * 0.035f,
                    paint
            );

            // Cap Highlight
            paint.setColor(
                    Color.parseColor("#BCA5D8")
            );

            paint.setStrokeWidth(2f);
            paint.setStyle(Paint.Style.STROKE);

            canvas.drawLine(
                    w * 0.50f,
                    h * 0.16f,
                    w * 0.82f,
                    h * 0.39f,
                    paint
            );

            paint.setStyle(Paint.Style.FILL);

            canvas.restore();
        }
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        if (floatingAnimator != null) {
            floatingAnimator.cancel();
        }

        if (progressAnimator != null) {
            progressAnimator.cancel();
        }

        super.onDestroy();
    }
}