package org.levimc.launcher.core.mods.inbuilt.overlay;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.media.AudioManager;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

/** Small lifecycle-bound device/game-session HUD readouts for AetherPvP Gold. */
final class AetherUtilityOverlay {
    private static final int REFRESH_MS = 1000;
    private final Activity activity;
    private final String id;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final long sessionStart = SystemClock.elapsedRealtime();
    private TextView view;
    private ViewGroup root;
    private boolean showing;

    AetherUtilityOverlay(Activity activity, String id) {
        this.activity = activity;
        this.id = id;
    }

    void show(int x, int y) {
        if (showing || activity.isFinishing() || activity.isDestroyed()) return;
        root = activity.findViewById(android.R.id.content);
        if (root == null) return;
        TextView label = new TextView(activity);
        label.setTextColor(Color.WHITE);
        label.setTextSize(12);
        label.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        label.setPadding(dp(9), dp(6), dp(9), dp(6));
        label.setBackgroundColor(0xB8000000);
        label.setGravity(Gravity.CENTER_VERTICAL);
        label.setElevation(dp(8));
        label.setClickable(false);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = Math.max(0, x);
        params.topMargin = Math.max(0, y);
        root.addView(label, params);
        view = label;
        showing = true;
        refresh();
        handler.postDelayed(tick, REFRESH_MS);
    }

    void hide() {
        showing = false;
        handler.removeCallbacks(tick);
        if (root != null && view != null) root.removeView(view);
        view = null;
        root = null;
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!showing || view == null || activity.isFinishing() || activity.isDestroyed()) return;
            refresh();
            handler.postDelayed(this, REFRESH_MS);
        }
    };

    private void refresh() {
        if (view != null) view.setText(readValue());
    }

    private String readValue() {
        try {
            switch (id) {
                case "device_clock":
                    return "TIME  " + DateFormat.getTimeInstance(DateFormat.MEDIUM).format(new Date());
                case "session_timer":
                    return "SESSION  " + duration(SystemClock.elapsedRealtime() - sessionStart);
                case "battery_level": {
                    Intent b = battery();
                    int level = b == null ? -1 : b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = b == null ? 100 : b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    return "BATTERY  " + (level < 0 ? "N/A" : Math.round(level * 100f / Math.max(1, scale)) + "%");
                }
                case "battery_temperature": {
                    Intent b = battery();
                    int t = b == null ? -1 : b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
                    return "BATTERY TEMP  " + (t < 0 ? "N/A" : String.format(Locale.US, "%.1f°C", t / 10f));
                }
                case "charging_status": {
                    Intent b = battery();
                    int s = b == null ? -1 : b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                    return "POWER  " + (s == BatteryManager.BATTERY_STATUS_CHARGING ? "CHARGING"
                            : s == BatteryManager.BATTERY_STATUS_FULL ? "FULL"
                            : s == BatteryManager.BATTERY_STATUS_DISCHARGING ? "DISCHARGING" : "NOT CHARGING");
                }
                case "memory_usage": {
                    ActivityManager am = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
                    ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                    am.getMemoryInfo(mi);
                    long used = mi.totalMem - mi.availMem;
                    return "RAM  " + bytes(used) + " / " + bytes(mi.totalMem);
                }
                case "storage_free": {
                    StatFs fs = new StatFs(activity.getFilesDir().getAbsolutePath());
                    return "FREE STORAGE  " + bytes(fs.getAvailableBytes());
                }
                case "network_type": return "NETWORK  " + networkType();
                case "wifi_signal": return "WI-FI  " + wifiSignal();
                case "screen_resolution": {
                    android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
                    activity.getWindowManager().getDefaultDisplay().getRealMetrics(dm);
                    return "DISPLAY  " + dm.widthPixels + "×" + dm.heightPixels;
                }
                case "screen_refresh": {
                    float hz = activity.getWindowManager().getDefaultDisplay().getRefreshRate();
                    return String.format(Locale.US, "REFRESH  %.0f Hz", hz);
                }
                case "device_orientation": {
                    int o = activity.getResources().getConfiguration().orientation;
                    return "ORIENTATION  " + (o == Configuration.ORIENTATION_LANDSCAPE ? "LANDSCAPE"
                            : o == Configuration.ORIENTATION_PORTRAIT ? "PORTRAIT" : "UNDEFINED");
                }
                case "android_version": return "ANDROID  " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
                case "device_model": return "DEVICE  " + Build.MANUFACTURER + " " + Build.MODEL;
                case "device_uptime": return "UPTIME  " + duration(SystemClock.elapsedRealtime());
                case "date_display": return "DATE  " + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date());
                case "media_volume": {
                    AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
                    int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    int current = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                    return "MEDIA VOL  " + current + " / " + max;
                }
                case "screen_brightness": {
                    int value = Settings.System.getInt(activity.getContentResolver(),
                            Settings.System.SCREEN_BRIGHTNESS, -1);
                    return "BRIGHTNESS  " + (value < 0 ? "N/A" : Math.round(value * 100f / 255f) + "%");
                }
                case "thermal_status":
                    if (Build.VERSION.SDK_INT >= 29) {
                        int t = activity.getSystemService(android.os.PowerManager.class).getCurrentThermalStatus();
                        String[] names = {"NONE", "LIGHT", "MODERATE", "SEVERE", "CRITICAL", "EMERGENCY", "SHUTDOWN"};
                        return "THERMAL  " + (t >= 0 && t < names.length ? names[t] : "UNKNOWN");
                    }
                    return "THERMAL  UNSUPPORTED";
                case "network_status": return "INTERNET  " + (isConnected() ? "CONNECTED" : "OFFLINE");
                default: return "";
            }
        } catch (Exception e) {
            return labelFor(id) + "  N/A";
        }
    }

    private String labelFor(String value) {
        return value.replace('_', ' ').toUpperCase(Locale.US);
    }

    private Intent battery() {
        return activity.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    private String networkType() {
        ConnectivityManager cm = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return "UNKNOWN";
        Network n = cm.getActiveNetwork();
        NetworkCapabilities c = n == null ? null : cm.getNetworkCapabilities(n);
        if (c == null) return "OFFLINE";
        if (c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return "WI-FI";
        if (c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return "CELLULAR";
        if (c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return "ETHERNET";
        if (c.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH)) return "BLUETOOTH";
        return "OTHER";
    }

    private boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network n = cm == null ? null : cm.getActiveNetwork();
        return n != null && cm.getNetworkCapabilities(n) != null
                && cm.getNetworkCapabilities(n).hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private String wifiSignal() {
        if (Build.VERSION.SDK_INT >= 31) return "PERMISSION RESTRICTED";
        try {
            android.net.wifi.WifiManager wm = (android.net.wifi.WifiManager)
                    activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm == null || !wm.isWifiEnabled()) return "OFF";
            int rssi = wm.getConnectionInfo().getRssi();
            if (rssi <= -100 || rssi == 0) return "N/A";
            return rssi + " dBm";
        } catch (SecurityException e) {
            return "PERMISSION RESTRICTED";
        }
    }

    private static String duration(long ms) {
        long seconds = Math.max(0, ms / 1000);
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s);
    }

    private static String bytes(long count) {
        if (count < 0) return "N/A";
        if (count >= 1024L * 1024 * 1024) return String.format(Locale.US, "%.1f GB", count / (1024d * 1024 * 1024));
        return String.format(Locale.US, "%.0f MB", count / (1024d * 1024));
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
