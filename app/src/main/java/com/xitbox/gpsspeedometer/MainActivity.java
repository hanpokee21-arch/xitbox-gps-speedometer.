package com.xitbox.gpsspeedometer;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {
    LocationManager manager;
    TextView speed, status, max, avg, distance, accuracy;
    Button start, reset;
    boolean tracking = false;
    Location last;
    double maximum = 0, total = 0, meters = 0;
    int count = 0;

    LocationListener listener = loc -> {
        if (!tracking) return;
        if (loc.hasAccuracy() && loc.getAccuracy() > 35) {
            status.setText("GPS lemah - tunggu sinyal");
            return;
        }
        double kmh = loc.hasSpeed() ? Math.max(0, loc.getSpeed() * 3.6) : 0;
        if (kmh > 250) {
            status.setText("GPS tidak stabil");
            return;
        }
        if (last != null) {
            float segment = last.distanceTo(loc);
            if (segment < 300) meters += segment;
        }
        last = loc;
        maximum = Math.max(maximum, kmh);
        total += kmh;
        count++;
        speed.setText(String.format(Locale.US, "%.1f", kmh));
        max.setText(String.format(Locale.US, "MAX %.1f km/h", maximum));
        avg.setText(String.format(Locale.US, "RATA-RATA %.1f km/h", total / count));
        distance.setText(String.format(Locale.US, "JARAK %.2f km", meters / 1000));
        accuracy.setText(String.format(Locale.US, "Akurasi GPS: ±%.0f m", loc.getAccuracy()));
        status.setText("GPS aktif");
    };

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        manager = (LocationManager) getSystemService(LOCATION_SERVICE);
        buildUI();
    }

    TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    void buildUI() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(1);
        page.setGravity(Gravity.CENTER);
        page.setPadding(24, 25, 24, 25);
        page.setBackgroundColor(Color.rgb(10, 8, 20));

        page.addView(text("XITBOX GPS SPEEDOMETER", 20));
        status = text("Menunggu GPS", 14);
        page.addView(status);
        page.addView(text("KECEPATAN SAAT INI", 14));
        speed = text("--.-", 76);
        page.addView(speed);
        page.addView(text("km/h • GPS", 17));

        max = text("MAX --.- km/h", 18);
        avg = text("RATA-RATA --.- km/h", 18);
        distance = text("JARAK 0.00 km", 18);
        accuracy = text("Akurasi GPS: -- m", 15);
        page.addView(max);
        page.addView(avg);
        page.addView(distance);
        page.addView(accuracy);

        start = new Button(this);
        start.setText("MULAI PANTAU GPS");
        page.addView(start);
        start.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 41);
            } else if (tracking) stopGPS();
            else startGPS();
        });

        reset = new Button(this);
        reset.setText("RESET DATA");
        page.addView(reset);
        reset.setOnClickListener(v -> resetData());

        setContentView(page);
    }

    void startGPS() {
        try {
            tracking = true;
            last = null;
            start.setText("HENTIKAN PEMANTAUAN");
            status.setText("Mencari GPS...");
            manager.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                    500, 0, listener, Looper.getMainLooper());
        } catch (SecurityException e) {
            Toast.makeText(this, "Izin lokasi diperlukan", Toast.LENGTH_SHORT).show();
        }
    }

    void stopGPS() {
        tracking = false;
        manager.removeUpdates(listener);
        start.setText("MULAI PANTAU GPS");
        status.setText("Pemantauan dijeda");
    }

    void resetData() {
        maximum = total = meters = 0;
        count = 0;
        last = null;
        speed.setText("--.-");
        max.setText("MAX --.- km/h");
        avg.setText("RATA-RATA --.- km/h");
        distance.setText("JARAK 0.00 km");
        accuracy.setText("Akurasi GPS: -- m");
    }

    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        super.onRequestPermissionsResult(r, p, g);
        if (r == 41 && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED)
            startGPS();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        manager.removeUpdates(listener);
    }
}
