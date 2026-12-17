package com.example.nagrevalka;

import android.app.Activity;
import android.os.Bundle;
import android.os.BatteryManager;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView status, temp, timer;
    private Button start;
    private boolean running = false;
    private long startedAt = 0;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (!running) return;
            updateTemperature();
            long seconds = (System.currentTimeMillis() - startedAt) / 1000;
            timer.setText(String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60));
            if (running) handler.postDelayed(this, 2000);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(13, 14, 22));
        getWindow().setNavigationBarColor(Color.rgb(13, 14, 22));
        buildUi();
        updateTemperature();
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        return v;
    }

    private void buildUi() {
        int bg = Color.rgb(13, 14, 22);
        int panel = Color.rgb(27, 29, 42);
        int muted = Color.rgb(165, 170, 190);
        int orange = Color.rgb(255, 112, 55);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(24));
        root.setBackgroundColor(bg);

        TextView logo = text("♨", 42, orange);
        root.addView(logo, new LinearLayout.LayoutParams(-1, dp(58)));

        TextView title = text("НАГРЕВАЛКА", 27, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = text("Контроль температуры телефона", 14, muted);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(5);
        root.addView(subtitle, lp);

        LinearLayout panelView = new LinearLayout(this);
        panelView.setOrientation(LinearLayout.VERTICAL);
        panelView.setGravity(Gravity.CENTER);
        panelView.setPadding(dp(18), dp(22), dp(18), dp(22));
        panelView.setBackground(shape(panel, 24));
        lp = new LinearLayout.LayoutParams(-1, dp(210));
        lp.topMargin = dp(34);
        root.addView(panelView, lp);

        TextView caption = text("ТЕМПЕРАТУРА АККУМУЛЯТОРА", 12, muted);
        panelView.addView(caption);

        temp = text("--.-°", 54, orange);
        temp.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        panelView.addView(temp, lp);

        status = text("Готов к измерению", 14, Color.WHITE);
        lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(8);
        panelView.addView(status, lp);

        TextView timeLabel = text("ВРЕМЯ МОНИТОРИНГА", 11, muted);
        lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(26);
        root.addView(timeLabel, lp);

        timer = text("00:00", 25, Color.WHITE);
        timer.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(5);
        root.addView(timer, lp);

        start = new Button(this);
        start.setText("ЗАПУСТИТЬ МОНИТОРИНГ");
        start.setTextSize(14);
        start.setAllCaps(false);
        start.setTextColor(Color.WHITE);
        start.setBackground(shape(orange, 18));
        lp = new LinearLayout.LayoutParams(-1, dp(58));
        lp.topMargin = dp(28);
        root.addView(start, lp);
        start.setOnClickListener(v -> toggle());

        TextView note = text("Приложение показывает реальную температуру аккумулятора. Оно не разгоняет процессор и не нагревает телефон искусственно.", 12, muted);
        note.setLineSpacing(dp(3), 1f);
        lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(20);
        root.addView(note, lp);

        setContentView(root);
    }

    private void toggle() {
        running = !running;
        if (running) {
            startedAt = System.currentTimeMillis();
            start.setText("ОСТАНОВИТЬ");
            status.setText("Мониторинг активен");
            handler.post(ticker);
        } else {
            handler.removeCallbacks(ticker);
            start.setText("ЗАПУСТИТЬ МОНИТОРИНГ");
            status.setText("Мониторинг остановлен");
        }
    }

    private void updateTemperature() {
        try {
            Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int tenths = battery == null ? 0 : battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            if (tenths > 0) {
                float c = tenths / 10.0f;
                temp.setText(String.format(Locale.getDefault(), "%.1f°", c));
                if (c >= 45.0f) {
                    status.setText("Высокая температура — остановите работу");
                    status.setTextColor(Color.rgb(255, 90, 75));
                    if (running) toggle();
                } else {
                    status.setText(running ? "Мониторинг активен" : "Готов к измерению");
                    status.setTextColor(Color.WHITE);
                }
            } else {
                temp.setText("Нет данных");
            }
        } catch (Exception e) {
            temp.setText("Недоступно");
        }
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(ticker);
        super.onDestroy();
    }
}