package com.michaelovsky.wirelessdebugtoggle;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final String ADB_ENABLED = "adb_enabled";
    private static final String ADB_WIFI_ENABLED = "adb_wifi_enabled";

    private TextView status;
    private TextView detail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildUi());
        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private LinearLayout buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(22), dp(22), dp(22), dp(22));
        root.setBackgroundColor(Color.rgb(16, 24, 32));

        TextView title = text("Wireless Debug Toggle", 28, Color.rgb(244, 248, 247), true);
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());

        TextView subtitle = text("One tap enable or disable for this device.", 15, Color.rgb(157, 178, 175), false);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, matchWrap());

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(20), dp(20), dp(20));
        panel.setBackgroundResource(getResources().getIdentifier("panel", "drawable", getPackageName()));
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.setMargins(0, dp(28), 0, dp(24));
        root.addView(panel, panelParams);

        status = text("", 22, Color.rgb(244, 248, 247), true);
        panel.addView(status, matchWrap());

        detail = text("", 14, Color.rgb(157, 178, 175), false);
        LinearLayout.LayoutParams detailParams = matchWrap();
        detailParams.setMargins(0, dp(10), 0, 0);
        panel.addView(detail, detailParams);

        Button enable = button("Enable Wireless Debugging", true);
        enable.setOnClickListener(v -> setWirelessDebugging(true));
        root.addView(enable, buttonParams());

        Button disable = button("Disable Wireless Debugging", false);
        disable.setOnClickListener(v -> setWirelessDebugging(false));
        root.addView(disable, buttonParams());

        Button settings = button("Open Developer Options", true);
        settings.setAlpha(0.78f);
        settings.setOnClickListener(v -> openDeveloperOptions());
        root.addView(settings, buttonParams());

        return root;
    }

    private void setWirelessDebugging(boolean enabled) {
        if (!hasWriteSecureSettings()) {
            showMissingGrant();
            return;
        }

        try {
            if (enabled) {
                Settings.Global.putInt(getContentResolver(), ADB_ENABLED, 1);
                Settings.Global.putInt(getContentResolver(), ADB_WIFI_ENABLED, 1);
            } else {
                Settings.Global.putInt(getContentResolver(), ADB_WIFI_ENABLED, 0);
            }
            refreshStatus();
            Toast.makeText(this, enabled ? "Wireless debugging enabled" : "Wireless debugging disabled", Toast.LENGTH_SHORT).show();
        } catch (SecurityException ex) {
            showMissingGrant();
        } catch (RuntimeException ex) {
            detail.setText("Toggle failed: " + ex.getMessage());
            Toast.makeText(this, "Toggle failed", Toast.LENGTH_LONG).show();
        }
    }

    private boolean hasWriteSecureSettings() {
        return checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED;
    }

    private void refreshStatus() {
        boolean wifi = readGlobal(ADB_WIFI_ENABLED) == 1;
        boolean adb = readGlobal(ADB_ENABLED) == 1;
        boolean grant = hasWriteSecureSettings();
        status.setText(wifi ? "Wireless debugging is ON" : "Wireless debugging is OFF");
        detail.setText("ADB: " + onOff(adb) + "\nWireless ADB: " + onOff(wifi) + "\nPrivileged grant: " + (grant ? "ready" : "missing"));
    }

    private int readGlobal(String key) {
        try {
            return Settings.Global.getInt(getContentResolver(), key, 0);
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    private void showMissingGrant() {
        refreshStatus();
        Toast.makeText(this, "Missing ADB-granted WRITE_SECURE_SETTINGS permission", Toast.LENGTH_LONG).show();
    }

    private void openDeveloperOptions() {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (RuntimeException ex) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private static String onOff(boolean value) {
        return value ? "on" : "off";
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        }
        return view;
    }

    private Button button(String label, boolean enableStyle) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(enableStyle ? Color.rgb(16, 24, 32) : Color.WHITE);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setBackgroundResource(getResources().getIdentifier(enableStyle ? "button_enable" : "button_disable", "drawable", getPackageName()));
        return button;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, dp(10), 0, 0);
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
