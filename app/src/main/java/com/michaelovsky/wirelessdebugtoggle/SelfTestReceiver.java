package com.michaelovsky.wirelessdebugtoggle;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;

import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public final class SelfTestReceiver extends BroadcastReceiver {
    public static final String ACTION_SELF_TEST = "com.michaelovsky.wirelessdebugtoggle.SELF_TEST";
    private static final String ADB_WIFI_ENABLED = "adb_wifi_enabled";
    private static final String ADB_ENABLED = "adb_enabled";
    private static final String TAG = "WDToggleSelfTest";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !ACTION_SELF_TEST.equals(intent.getAction())) {
            return;
        }

        PendingResult result = goAsync();
        new Thread(() -> {
            try {
                runSelfTest(context);
            } finally {
                result.finish();
            }
        }, "wd-toggle-self-test").start();
    }

    private void runSelfTest(Context context) {
        StringBuilder proof = new StringBuilder();
        proof.append("permission=").append(hasWriteSecureSettings(context)).append('\n');
        proof.append("initial=").append(read(context, ADB_WIFI_ENABLED)).append('\n');

        Settings.Global.putInt(context.getContentResolver(), ADB_WIFI_ENABLED, 0);
        int afterDisable = read(context, ADB_WIFI_ENABLED);
        proof.append("after_disable=").append(afterDisable).append('\n');
        Log.i(TAG, "after_disable=" + afterDisable);

        sleep(2500);

        Settings.Global.putInt(context.getContentResolver(), ADB_ENABLED, 1);
        Settings.Global.putInt(context.getContentResolver(), ADB_WIFI_ENABLED, 1);
        int afterEnable = read(context, ADB_WIFI_ENABLED);
        proof.append("after_enable=").append(afterEnable).append('\n');
        Log.i(TAG, "after_enable=" + afterEnable);

        writeProof(context, proof.toString());
    }

    private static boolean hasWriteSecureSettings(Context context) {
        return context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED;
    }

    private static int read(Context context, String key) {
        return Settings.Global.getInt(context.getContentResolver(), key, -1);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static void writeProof(Context context, String proof) {
        try (FileOutputStream out = context.openFileOutput("self-test-proof.txt", Context.MODE_PRIVATE)) {
            out.write(proof.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            Log.e(TAG, "Failed to write proof", ex);
        }
    }
}
