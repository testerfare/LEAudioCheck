package com.example.leaudiocheck;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothStatusCodes;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView text;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        text = new TextView(this);
        text.setTextSize(18);
        text.setPadding(48, 48, 48, 48);
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(text);
        setContentView(scroll);

        if (Build.VERSION.SDK_INT >= 31
                && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 1);
        }
    }

    // Ekrana her dönüşte yeniden kontrol eder (ör. Bluetooth açıldıktan sonra)
    @Override
    protected void onResume() {
        super.onResume();
        check();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        check();
    }

    private void check() {
        StringBuilder out = new StringBuilder();
        out.append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
           .append("\nAndroid ").append(Build.VERSION.RELEASE)
           .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n\n");

        BluetoothManager manager = getSystemService(BluetoothManager.class);
        BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();

        if (adapter == null) {
            out.append("Bu cihazda Bluetooth yok.");
        } else if (Build.VERSION.SDK_INT < 33) {
            out.append("LE Audio kontrolü için Android 13 veya üstü gerekir.");
        } else if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            out.append("'Yakındaki cihazlar' iznini verin (Ayarlar > Uygulamalar).");
        } else if (!adapter.isEnabled()) {
            out.append("Bluetooth kapalı. Açıp uygulamaya geri dönün.");
        } else {
            try {
                out.append("LE Audio: ").append(status(adapter.isLeAudioSupported()));
                out.append("\nBroadcast (Auracast) yayın: ")
                   .append(status(adapter.isLeAudioBroadcastSourceSupported()));
                out.append("\nBroadcast assistant: ")
                   .append(status(adapter.isLeAudioBroadcastAssistantSupported()));
                out.append("\n\nLE 2M PHY: ").append(yesNo(adapter.isLe2MPhySupported()));
                out.append("\nExtended advertising: ")
                   .append(yesNo(adapter.isLeExtendedAdvertisingSupported()));
                out.append("\nPeriodic advertising: ")
                   .append(yesNo(adapter.isLePeriodicAdvertisingSupported()));
            } catch (SecurityException e) {
                out.append("\nİzin hatası: ").append(e.getMessage());
            }
        }
        text.setText(out.toString());
    }

    private static String status(int code) {
        if (code == BluetoothStatusCodes.FEATURE_SUPPORTED) return "DESTEKLENİYOR ✅";
        if (code == BluetoothStatusCodes.FEATURE_NOT_SUPPORTED) return "DESTEKLENMİYOR ❌";
        return "Belirlenemedi (kod " + code + ")";
    }

    private static String yesNo(boolean value) {
        return value ? "var" : "yok";
    }
}
