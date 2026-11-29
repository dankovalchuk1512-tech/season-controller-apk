package com.example.sitecontroller;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {
    private static final String WORKER_URL = "https://season-sync.ctrlvstudiosua.workers.dev";
    private static final String SECRET_TOKEN = "Bearer my_site_key_9842_xZ";

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(Color.parseColor("#18181B"));

        statusText = new TextView(this);
        statusText.setText("Оберіть сезон");
        statusText.setTextColor(Color.WHITE);
        statusText.setTextSize(22f);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 0, 0, 40);
        layout.addView(statusText);

        String[] seasons = {"winter", "spring", "summer", "autumn"};
        String[] labels = {"Зима (winter)", "Весна (spring)", "Літо (summer)", "Осінь (autumn)"};

        for (int i = 0; i < seasons.length; i++) {
            final String seasonValue = seasons[i];
            Button btn = new Button(this);
            btn.setText(labels[i]);
            btn.setTextSize(16f);
            btn.setAllCaps(false);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 12, 0, 12);
            btn.setLayoutParams(params);

            btn.setOnClickListener(v -> sendSeason(seasonValue));
            layout.addView(btn);
        }

        setContentView(layout);
    }

    private void sendSeason(String season) {
        statusText.setText("Відправка: " + season + "...");
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(WORKER_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", SECRET_TOKEN);

                String body = "{\"season\":\"" + season + "\"}";
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                runOnUiThread(() -> {
                    if (code >= 200 && code < 300) {
                        statusText.setText("Активний сезон: " + season);
                        Toast.makeText(this, "Оновлено: " + season, Toast.LENGTH_SHORT).show();
                    } else {
                        statusText.setText("Помилка HTTP " + code);
                        Toast.makeText(this, "Код відповіді: " + code, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    statusText.setText("Помилка з'єднання");
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                });
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }
}
