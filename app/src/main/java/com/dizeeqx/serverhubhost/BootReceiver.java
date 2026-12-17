
package com.dizeeqx.serverhubhost;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "SERVERHUB_HOST";

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent == null ||
            !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        try {
            Intent serviceIntent =
                new Intent(context, HostService.class);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }

            Log.i(TAG, "HOST запрошен после загрузки устройства");

        } catch (Exception e) {
            Log.e(TAG, "Не удалось запустить HOST после загрузки", e);
        }
    }
}
