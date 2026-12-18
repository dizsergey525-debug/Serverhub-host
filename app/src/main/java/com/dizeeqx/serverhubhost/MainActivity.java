
package com.dizeeqx.serverhubhost;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private EditText tokenInput;
    private TextView status;
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private SharedPreferences prefs;

    private static final String API =
            "http://127.0.0.1:8765/api";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("serverhub", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.rgb(15, 18, 28));

        TextView title = new TextView(this);
        title.setText("SERVERHUB HOST");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        tokenInput = new EditText(this);
        tokenInput.setSingleLine(true);
        tokenInput.setHint("Токен сервера");
        tokenInput.setHintTextColor(Color.GRAY);
        tokenInput.setTextColor(Color.WHITE);
        tokenInput.setInputType(
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        tokenInput.setText(prefs.getString("token", ""));

        status = new TextView(this);
        status.setText("Ожидание подключения");
        status.setTextSize(16);
        status.setTextColor(Color.LTGRAY);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 24, 0, 24);

        Button check = button("ПРОВЕРИТЬ СЕРВЕР");
        check.setOnClickListener(v -> request("status"));

        Button start = button("ЗАПУСТИТЬ СЕРВЕР");
        start.setOnClickListener(v -> request("start"));

        Button stop = button("ОСТАНОВИТЬ СЕРВЕР");
        stop.setOnClickListener(v -> request("stop"));

        Button restart = button("ПЕРЕЗАПУСТИТЬ СЕРВЕР");
        restart.setOnClickListener(v -> request("restart"));

        layout.addView(title);
        layout.addView(tokenInput);
        layout.addView(status);
        layout.addView(check);
        layout.addView(start);
        layout.addView(stop);
        layout.addView(restart);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        return b;
    }

    private void request(String action) {
        String token = tokenInput.getText().toString().trim();

        if (token.isEmpty()) {
            status.setText("Сначала введи токен сервера");
            return;
        }

        prefs.edit().putString("token", token).apply();
        status.setText("Подключение...");

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(API + "/" + action);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(10000);
                connection.setRequestProperty(
                        "Authorization", "Bearer " + token
                );

                int code = connection.getResponseCode();

                InputStream stream = code >= 400
                        ? connection.getErrorStream()
                        : connection.getInputStream();

                StringBuilder result = new StringBuilder();

                if (stream != null) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(stream)
                    );

                    String line;
                    while ((line = reader.readLine()) != null) {
                        result.append(line);
                    }
                    reader.close();
                }

                String response = result.toString();
                String message;

                if (code == 401) {
                    message = "Ошибка 401: неверный токен";
                } else if (code >= 400) {
                    message = "Ошибка HTTP " + code + "\n" + response;
                } else {
                    try {
                        JSONObject json = new JSONObject(response);

                        if (action.equals("status")) {
                            message =
                                    "Сервер: " +
                                    (json.optBoolean("running")
                                            ? "РАБОТАЕТ" : "ВЫКЛЮЧЕН") +
                                    "\nИгроков: " +
                                    json.optInt("players") +
                                    "/" + json.optInt("maxPlayers") +
                                    "\nНазвание: " +
                                    json.optString("name") +
                                    "\nВерсия: " +
                                    json.optString("version") +
                                    "\nКарта: " +
                                    json.optString("map");
                        } else {
                            message = "Ответ сервера:\n" + response;
                        }
                    } catch (Exception e) {
                        message = "Ответ сервера:\n" + response;
                    }
                }

                final String output = message;
                runOnUiThread(() -> status.setText(output));

            } catch (Exception e) {
                runOnUiThread(() ->
                        status.setText(
                                "Нет соединения с API\n" +
                                e.getClass().getSimpleName() +
                                "\nПроверь, запущен ли controller.php"
                        )
                );
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
