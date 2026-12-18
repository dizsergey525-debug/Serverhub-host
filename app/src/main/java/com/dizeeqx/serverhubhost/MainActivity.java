
package com.dizeeqx.serverhubhost;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.ComponentName;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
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
        status.setTextSize(16);
        status.setTextColor(Color.LTGRAY);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 24, 0, 24);

        Button diagnose = new Button(this);
        diagnose.setText("Проверить Termux");
        diagnose.setOnClickListener(v -> checkTermux());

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
        layout.addView(diagnose);
        layout.addView(start);
        layout.addView(stop);

        setContentView(layout);
    }

    private void checkTermux() {
        StringBuilder report = new StringBuilder();
        PackageManager pm = getPackageManager();

        try {
            PackageInfo info = pm.getPackageInfo("com.termux", 0);
            report.append("Termux: установлен\n");
            report.append("Версия: ")
                    .append(info.versionName == null ? "неизвестна" : info.versionName)
                    .append("\n");
        } catch (PackageManager.NameNotFoundException e) {
            report.append("Termux: НЕ НАЙДЕН\n");
        }

        int permission = checkSelfPermission("com.termux.permission.RUN_COMMAND");
        report.append("RUN_COMMAND: ")
                .append(permission == PackageManager.PERMISSION_GRANTED
                        ? "разрешено" : "не предоставлено")
                .append("\n");

        ComponentName component = new ComponentName(
                "com.termux",
                "com.termux.app.RunCommandService"
        );

        try {
            ServiceInfo service = pm.getServiceInfo(
                    component, PackageManager.GET_META_DATA);
            report.append("RunCommandService: НАЙДЕН\n");
            report.append("Включена: ")
                    .append(service.enabled ? "да" : "нет").append("\n");
            report.append("Экспортирована: ")
                    .append(service.exported ? "да" : "нет");
        } catch (PackageManager.NameNotFoundException e) {
            report.append("RunCommandService: НЕ НАЙДЕНА");
        } catch (Exception e) {
            report.append("Ошибка проверки: ")
                    .append(e.getClass().getSimpleName());
        }

        status.setText(report.toString());
    }
}
