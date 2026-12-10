
package com.alpha.modmenu;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout root, menu;
    TextView toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.rgb(15, 15, 25));

        TextView title = new TextView(this);
        title.setText("🤖 ALPHA MENU");
        title.setTextSize(25);
        title.setTextColor(Color.CYAN);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(20, 20, 20, 20);
        menu.setBackgroundColor(Color.rgb(30, 30, 45));

        addToggle("Feature 1");
        addToggle("Feature 2");
        addToggle("Feature 3");

        Button hide = new Button(this);
        hide.setText("HIDE MENU");
        hide.setOnClickListener(v -> menu.setVisibility(View.GONE));

        Button show = new Button(this);
        show.setText("SHOW MENU");
        show.setOnClickListener(v -> menu.setVisibility(View.VISIBLE));

        root.addView(title);
        root.addView(menu);
        root.addView(hide);
        root.addView(show);

        setContentView(root);
    }

    private void addToggle(String name) {
        Switch sw = new Switch(this);
        sw.setText(name);
        sw.setTextColor(Color.WHITE);
        sw.setPadding(10, 15, 10, 15);

        sw.setOnCheckedChangeListener((button, checked) -> {
            Toast.makeText(this,
                name + (checked ? " ON" : " OFF"),
                Toast.LENGTH_SHORT).show();
        });

        menu.addView(sw);
    }
}
