
package com.alpha.modmenu;

import android.app.Service;
import android.os.IBinder;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.content.Context;

public class FloatingService extends Service {

    private WindowManager wm;
    private LinearLayout menu;
    private TextView bubble;
    private WindowManager.LayoutParams menuParams;
    private WindowManager.LayoutParams bubbleParams;

    private final int CYAN = Color.rgb(0, 220, 255);
    private final int DARK = Color.rgb(18, 20, 30);

    private boolean menuAdded = false;
    private boolean bubbleAdded = false;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager)
            getSystemService(WINDOW_SERVICE);

        createBubble();
        createMenu();
    }

    private GradientDrawable bg(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(25);
        d.setStroke(2, CYAN);
        return d;
    }

    private WindowManager.LayoutParams params(
        int width, int height, int x, int y) {

        WindowManager.LayoutParams p =
            new WindowManager.LayoutParams(
                width,
                height,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        p.gravity = Gravity.TOP | Gravity.LEFT;
        p.x = x;
        p.y = y;
        return p;
    }

    private TextView label(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(CYAN);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private void createBubble() {
        bubble = label("A", 22);
        bubble.setBackground(bg(DARK));

        bubbleParams = params(65, 65, 30, 200);

        bubble.setOnClickListener(v -> showMenu());

        enableDrag(bubble, bubbleParams);

        wm.addView(bubble, bubbleParams);
        bubbleAdded = true;
    }

    private void createMenu() {
        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(18, 15, 18, 15);
        menu.setBackground(bg(DARK));

        menu.addView(label("🤖 ALPHA", 23));
        menu.addView(label("CYAN EDITION 1.1", 11));

        addDemoSwitch("FEATURE 01");
        addDemoSwitch("FEATURE 02");
        addDemoSwitch("AIMBOT (DEMO)");

        Button hide = new Button(this);
        hide.setText("HIDE MENU");
        hide.setOnClickListener(v -> hideMenu());
        menu.addView(hide);

        Button exit = new Button(this);
        exit.setText("EXIT");
        exit.setOnClickListener(v -> stopSelf());
        menu.addView(exit);

        menuParams = params(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            30, 150
        );

        enableDrag(menu.getChildAt(0), menuParams);
    }

    private void addDemoSwitch(String name) {
        Switch sw = new Switch(this);
        sw.setText(name);
        sw.setTextColor(Color.WHITE);
        sw.setPadding(8, 12, 8, 12);

        sw.setOnCheckedChangeListener((b, checked) -> {
            Toast.makeText(
                this,
                name + (checked ? " ON" : " OFF"),
                Toast.LENGTH_SHORT
            ).show();
        });

        menu.addView(sw);
    }

    private void showMenu() {
        if (!menuAdded) {
            wm.addView(menu, menuParams);
            menuAdded = true;
        }
    }

    private void hideMenu() {
        if (menuAdded) {
            wm.removeView(menu);
            menuAdded = false;
        }
    }

    private void enableDrag(
        View view,
        WindowManager.LayoutParams p) {

        final int[] start = new int[2];
        final float[] touch = new float[2];

        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    start[0] = p.x;
                    start[1] = p.y;
                    touch[0] = event.getRawX();
                    touch[1] = event.getRawY();
                    return false;

                case MotionEvent.ACTION_MOVE:
                    p.x = start[0] +
                        (int)(event.getRawX() - touch[0]);
                    p.y = start[1] +
                        (int)(event.getRawY() - touch[1]);

                    try {
                        wm.updateViewLayout(v, p);
                    } catch (Exception e) {
                        return false;
                    }
                    return true;
            }
            return false;
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (menuAdded) {
            wm.removeView(menu);
            menuAdded = false;
        }

        if (bubbleAdded) {
            wm.removeView(bubble);
            bubbleAdded = false;
        }
    }

    @Override
    public IBinder onBind(
        android.content.Intent intent) {
        return null;
    }
}
