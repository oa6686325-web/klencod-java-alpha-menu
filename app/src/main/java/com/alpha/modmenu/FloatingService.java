
package com.alpha.modmenu;

import android.app.Service;
import android.os.IBinder;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public class FloatingService extends Service {

    WindowManager wm;
    View floating;
    WindowManager.LayoutParams params;

    int cyan = Color.rgb(0, 220, 255);

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager)
            getSystemService(WINDOW_SERVICE);

        createMenu();
    }

    GradientDrawable background(int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(28);
        bg.setStroke(2, cyan);
        return bg;
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(cyan);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void createMenu() {

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18, 14, 18, 14);
        box.setBackground(background(
            Color.rgb(18, 20, 30)
        ));

        TextView header = text("🤖 ALPHA", 22);
        box.addView(header);

        TextView subtitle = text("VERSION 1.0", 11);
        box.addView(subtitle);

        addSwitch(box, "Feature 01");
        addSwitch(box, "Feature 02");
        addSwitch(box, "Feature 03");

        Button close = new Button(this);
        close.setText("CLOSE");
        close.setOnClickListener(v -> stopSelf());
        box.addView(close);

        floating = box;

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = 40;
        params.y = 150;

        enableDrag(header);

        wm.addView(floating, params);
    }

    void addSwitch(LinearLayout box, String name) {
        Switch sw = new Switch(this);
        sw.setText(name);
        sw.setTextColor(Color.WHITE);
        sw.setPadding(8, 12, 8, 12);
        box.addView(sw);

        sw.setOnCheckedChangeListener((b, checked) -> {
            Toast.makeText(
                this,
                name + (checked ? " ON" : " OFF"),
                Toast.LENGTH_SHORT
            ).show();
        });
    }

    void enableDrag(View view) {

        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {

                case MotionEvent.ACTION_DOWN:
                    return true;

                case MotionEvent.ACTION_MOVE:
                    params.x += (int) event.getX();
                    params.y += (int) event.getY();
                    wm.updateViewLayout(floating, params);
                    return true;
            }

            return false;
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (floating != null) {
            wm.removeView(floating);
            floating = null;
        }
    }

    @Override
    public IBinder onBind(android.content.Intent intent) {
        return null;
    }
}
