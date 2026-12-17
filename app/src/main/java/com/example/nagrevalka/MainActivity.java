package com.example.nagrevalka;

import android.app.Activity;
import android.os.Bundle;
import android.os.BatteryManager;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView status, temp, timer, explanation;
    private Button start;
    private boolean running = false;
    private long startedAt = 0;
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (!running) return;
            updateTemperature();
            long seconds = (System.currentTimeMillis() - startedAt) / 1000;
            timer.setText(String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60));
            handler.postDelayed(this, 2000);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        updateTemperature();
    }

    private TextView text(String value, int size, int color) {
        TextView v = new TextView(this);
        v.setText(value); v.setTextSize(size); v.setTextColor(color);
        v.setGravity(Gravity.CENTER);
        return v;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 36, 28, 30);
        root.setBackgroundColor(Color.rgb(15, 19, 30));

        TextView flame = text("🔥", 52, Color.WHITE);
        root.addView(flame, new LinearLayout.LayoutParams(-1, -2));

        TextView title = text("НАГРЕВАЛКА", 28, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = text("Режим контроля температуры", 14, Color.rgb(174,184,202));
        root.addView(subtitle);

        TextView label = text("ТЕМПЕРАТУРА АККУМУЛЯТОРА", 12, Color.rgb(174,184,202));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = 42; root.addView(label, lp);

        temp = text("-- °C", 38, Color.rgb(255,145,91));
        temp.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(temp);

        status = text("Готово к запуску", 16, Color.WHITE);
        lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = 12; root.addView(status, lp);

        timer = text("00:00", 24, Color.WHITE);
        lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = 20; root.addView(timer, lp);

        start = new Button(this);
        start.setText("🔥  ВКЛЮЧИТЬ МОНИТОРИНГ");
        start.setTextSize(15);
        lp = new LinearLayout.LayoutParams(-1, 58); lp.topMargin = 32; root.addView(start, lp);
        start.setOnClickListener(v -> toggle());

        explanation = text("Приложение измеряет температуру аккумулятора.\nОно не нагружает процессор и не нагревает корпус искусственно.", 13, Color.rgb(174,184,202));
        lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = 22; root.addView(explanation, lp);

        setContentView(root);
    }

    private void toggle() {
        running = !running;
        if (running) {
            startedAt = System.currentTimeMillis();
            start.setText("ОСТАНОВИТЬ");
            status.setText("Мониторинг включён");
            handler.post(ticker);
        } else {
            handler.removeCallbacks(ticker);
            start.setText("🔥  ВКЛЮЧИТЬ МОНИТОРИНГ");
            status.setText("Мониторинг остановлен");
        }
    }

    private void updateTemperature() {
        try {
            Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int tenths = battery == null ? 0 : battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            if (tenths > 0) {
                float c = tenths / 10.0f;
                temp.setText(String.format(Locale.getDefault(), "%.1f °C", c));
                if (c >= 45.0f) {
                    status.setText("Высокая температура — остановите работу");
                    status.setTextColor(Color.rgb(255, 90, 75));
                    if (running) toggle();
                } else {
                    status.setText(running ? "Мониторинг включён" : "Готово к запуску");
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
