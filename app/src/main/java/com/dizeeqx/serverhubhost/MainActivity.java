
package com.dizeeqx.serverhubhost;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28, 28, 28, 28);
        layout.setBackgroundColor(Color.rgb(15, 18, 28));

        TextView title = new TextView(this);
        title.setText("SERVERHUB HOST");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("HOST выключен");
        status.setTextSize(18);
        status.setTextColor(Color.LTGRAY);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 30, 0, 30);

        Button start = new Button(this);
        start.setText("Включить HOST");
        start.setOnClickListener(v -> {
            Intent intent = new Intent(this, HostService.class);
            startForegroundService(intent);
            status.setText("HOST работает");
        });

        Button stop = new Button(this);
        stop.setText("Выключить HOST");
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, HostService.class));
            status.setText("HOST выключен");
        });

        layout.addView(title);
        layout.addView(status);
        layout.addView(start);
        layout.addView(stop);

        setContentView(layout);
    }
}
