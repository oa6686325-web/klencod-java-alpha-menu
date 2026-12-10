package com.alpha.modmenu;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.ViewGroup;

public class FloatingService extends Service {

    private WindowManager windowManager;
    private LinearLayout menu;
    private WindowManager.LayoutParams params;

    private int cyan = Color.rgb(0, 220, 255);

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        bg.setStroke(2, cyan);
        return bg;
    }

    private TextView makeText(String value, int size) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(Color.WHITE);
        text.setTextSize(size);
        text.setPadding(12, 12, 12, 12);
        return text;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(15, 15, 15, 15);
        menu.setBackground(background(Color.rgb(15, 20, 30), 25));

        // الصورة من drawable
        ImageView image = new ImageView(this);
        image.setImageResource(R.drawable.alpha);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);

        menu.addView(image, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 120
        ));

        TextView credit = makeText("made by OMRs", 13);
        credit.setTextColor(cyan);
        credit.setGravity(Gravity.CENTER);
        menu.addView(credit);

        TextView title = makeText("ALPHA MENU", 21);
        title.setTextColor(cyan);
        title.setGravity(Gravity.CENTER);
        menu.addView(title);

        addOption("Ice Wall Inverted");
        addOption("ESP Demo");
        addOption("ESP Box Demo");
        addOption("Speed Demo");
        addOption("Headshot Rate Demo");

        TextView close = makeText("CLOSE", 15);
        close.setGravity(Gravity.CENTER);
        close.setBackground(background(Color.rgb(35, 40, 50), 15));
        menu.addView(close);

        close.setOnClickListener(v -> stopSelf());

        params = new WindowManager.LayoutParams(
            300,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.CENTER;
        windowManager.addView(menu, params);
    }

    private void addOption(String name) {
        TextView option = makeText("○  " + name, 15);
        option.setBackground(background(Color.rgb(25, 30, 40), 12));

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );

        lp.setMargins(0, 6, 0, 6);
        menu.addView(option, lp);

        option.setOnClickListener(v -> {
            option.setText(
                option.getText().toString().startsWith("○")
                ? "●  " + name
                : "○  " + name
            );
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (menu != null && menu.isAttachedToWindow()) {
            windowManager.removeView(menu);
        }
    }
}