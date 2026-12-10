
package com.alpha.modmenu;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.SeekBar;
import android.widget.Toast;

public class FloatingService extends Service {

    private WindowManager windowManager;
    private WindowManager.LayoutParams params;
    private LinearLayout menuLayout;
    private TextView bubble;

    private final int cyan = Color.rgb(0, 220, 255);
    private final int white = Color.WHITE;
    private final int dark = Color.rgb(15, 22, 32);

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager)
                getSystemService(WINDOW_SERVICE);

        showMenu();
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        bg.setStroke(2, cyan);
        return bg;
    }

    private TextView makeText(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(white);
        view.setTextSize(size);
        view.setTypeface(null, Typeface.BOLD);
        view.setPadding(16, 12, 16, 12);
        return view;
    }

    private int getOverlayType() {
        if (Build.VERSION.SDK_INT >= 26) {
            return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        }
        return WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void addToggle(String feature) {
        Switch toggle = new Switch(this);
        toggle.setText(feature);
        toggle.setTextColor(white);
        toggle.setPadding(12, 12, 12, 12);

        toggle.setOnCheckedChangeListener((button, enabled) -> {
            Toast.makeText(
                this,
                feature + (enabled ? " ON" : " OFF"),
                Toast.LENGTH_SHORT
            ).show();
        });

        menuLayout.addView(toggle);
    }

    private void addSlider(String title, int max, int initial) {

        TextView label = makeText(title + ": " + initial, 14);
        label.setTextColor(cyan);
        menuLayout.addView(label);

        SeekBar slider = new SeekBar(this);
        slider.setMax(max);
        slider.setProgress(initial);

        if (Build.VERSION.SDK_INT >= 21) {
            slider.setProgressTintList(
                android.content.res.ColorStateList.valueOf(cyan)
            );
            slider.setThumbTintList(
                android.content.res.ColorStateList.valueOf(cyan)
            );
        }

        slider.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                @Override
                public void onProgressChanged(
                    SeekBar seekBar, int progress, boolean fromUser) {

                    label.setText(title + ": " + progress);
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            }
        );

        menuLayout.addView(slider);
    }

    private void showMenu() {

        menuLayout = new LinearLayout(this);
        menuLayout.setOrientation(LinearLayout.VERTICAL);
        menuLayout.setPadding(12, 12, 12, 12);
        menuLayout.setBackground(background(dark, 20));

        TextView creator = makeText("made by OMRs", 13);
        creator.setTextColor(cyan);
        creator.setGravity(Gravity.CENTER);
        menuLayout.addView(creator);

        TextView title = makeText("ALPHA MENU", 20);
        title.setTextColor(cyan);
        title.setGravity(Gravity.CENTER);
        menuLayout.addView(title);

        addDrag(title);

        addToggle("Ice Wall Inverted");
        addToggle("ESP");
        addToggle("ESP Box");

        addSlider("Speed", 100, 0);
        addSlider("Headshot Rate", 100, 0);

        TextView hide = makeText("HIDE MENU", 14);
        hide.setGravity(Gravity.CENTER);
        hide.setTextColor(cyan);
        hide.setOnClickListener(v -> hideMenu());
        menuLayout.addView(hide);

        TextView close = makeText("CLOSE", 14);
        close.setGravity(Gravity.CENTER);
        close.setOnClickListener(v -> stopSelf());
        menuLayout.addView(close);

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            getOverlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = 30;
        params.y = 150;

        windowManager.addView(menuLayout, params);
    }

    private void addDrag(View view) {

        view.setOnTouchListener(new View.OnTouchListener() {

            int startX, startY;
            float touchX, touchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {

                switch (event.getAction()) {

                    case MotionEvent.ACTION_DOWN:
                        startX = params.x;
                        startY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        params.x = startX +
                            (int)(event.getRawX() - touchX);

                        params.y = startY +
                            (int)(event.getRawY() - touchY);

                        windowManager.updateViewLayout(
                            menuLayout, params
                        );
                        return true;
                }

                return false;
            }
        });
    }

    private void hideMenu() {

        if (menuLayout != null) {
            windowManager.removeView(menuLayout);
            menuLayout = null;
        }

        bubble = makeText("A", 20);
        bubble.setGravity(Gravity.CENTER);
        bubble.setTextColor(cyan);
        bubble.setBackground(background(dark, 50));

        WindowManager.LayoutParams bubbleParams =
            new WindowManager.LayoutParams(
                120, 120,
                getOverlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        bubbleParams.gravity = Gravity.TOP | Gravity.LEFT;
        bubbleParams.x = 20;
        bubbleParams.y = 200;

        windowManager.addView(bubble, bubbleParams);

        bubble.setOnClickListener(v -> {
            windowManager.removeView(bubble);
            bubble = null;
            showMenu();
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (menuLayout != null) {
            windowManager.removeView(menuLayout);
            menuLayout = null;
        }

        if (bubble != null) {
            windowManager.removeView(bubble);
            bubble = null;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
