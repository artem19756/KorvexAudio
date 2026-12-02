package com.korvex.audio;

import android.app.Activity;
import android.media.audiofx.Equalizer;
import android.media.audiofx.BassBoost;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private Equalizer equalizer;
    private BassBoost bassBoost;
    private LoudnessEnhancer loudnessEnhancer;
    private LinearLayout root, bandsBox;
    private TextView status, bassValue, volumeValue, boosterState;
    private SeekBar volumeSeek;
    private Switch boosterSwitch;
    private int volumePercent = 100;
    private final int accent = Color.rgb(145, 255, 75);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        buildUi();
        initEffects();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(44), dp(22), dp(24));
        root.setBackgroundColor(Color.rgb(9, 10, 12));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);

        root.addView(text("KORVEX", 13, accent, true));
        TextView title = text("Audio", 34, Color.WHITE, true);
        title.setPadding(0, dp(4), 0, dp(4));
        root.addView(title);
        root.addView(text("Усилитель и системные аудиоэффекты", 14, 0xFF9A9DA5, false));

        status = text("Подключение аудиоэффектов…", 13, 0xFFFFC46B, false);
        status.setPadding(0, dp(16), 0, dp(10));
        root.addView(status);

        section("VOLUME BOOSTER");
        volumeValue = text("100%", 30, Color.WHITE, true);
        volumeValue.setPadding(0, dp(2), 0, dp(4));
        root.addView(volumeValue);
        volumeSeek = new SeekBar(this);
        volumeSeek.setMax(400);
        volumeSeek.setProgress(0);
        root.addView(volumeSeek);
        volumeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                volumePercent = 100 + p;
                volumeValue.setText(volumePercent + "%");
                applyVolumeGain();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        boosterSwitch = new Switch(this);
        boosterSwitch.setText("Включить усилитель");
        boosterSwitch.setTextColor(Color.WHITE);
        boosterSwitch.setPadding(0, dp(8), 0, dp(8));
        boosterSwitch.setOnCheckedChangeListener((button, checked) -> {
            boosterState.setText(checked ? "Усилитель включён" : "Усилитель выключен");
            boosterState.setTextColor(checked ? accent : 0xFF9A9DA5);
            applyVolumeGain();
        });
        root.addView(boosterSwitch);
        boosterState = text("Усилитель выключен", 12, 0xFF9A9DA5, false);
        root.addView(boosterState);

        section("ЭКВАЛАЙЗЕР");
        bandsBox = new LinearLayout(this);
        bandsBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(bandsBox);

        section("BASS BOOST");
        bassValue = text("0%", 13, accent, true);
        root.addView(bassValue);
        SeekBar bassSeek = new SeekBar(this);
        bassSeek.setMax(1000);
        root.addView(bassSeek);
        bassSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                bassValue.setText((p / 10) + "%");
                if (u && bassBoost != null) {
                    try { bassBoost.setStrength((short)(p * 10)); } catch (Exception ignored) {}
                }
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        section("ПРЕСЕТЫ");
        LinearLayout presets = new LinearLayout(this);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        String[] names = {"Flat", "Bass", "Pop", "Rock"};
        for (String name : names) {
            Button b = new Button(this);
            b.setText(name);
            b.setTextColor(Color.WHITE);
            b.setAllCaps(false);
            b.setOnClickListener(v -> applyPreset(name));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1);
            lp.setMargins(dp(2), 0, dp(2), 0);
            presets.addView(b, lp);
        }
        root.addView(presets);

        TextView note = text("Усиление 100–500% — цифровой прирост сигнала, а не гарантированное увеличение громкости на каждом телефоне. Android может запрещать сторонним приложениям обработку звука других приложений. На высокой громкости возможны искажения и риск для слуха.", 12, 0xFF777C86, false);
        note.setPadding(0, dp(22), 0, 0);
        root.addView(note);
    }

    private void section(String name) {
        TextView t = text(name, 11, 0xFF858B95, true);
        t.setPadding(0, dp(24), 0, dp(10));
        root.addView(t);
    }

    private void applyVolumeGain() {
        if (loudnessEnhancer == null) return;
        try {
            // 100% = 0 dB; 500% amplitude is approximately +14 dB (1400 mB).
            float gainMb = (float)(Math.log(volumePercent / 100.0) / Math.log(10.0) * 2000.0);
            loudnessEnhancer.setTargetGain((int)Math.round(gainMb));
            loudnessEnhancer.setEnabled(boosterSwitch != null && boosterSwitch.isChecked());
        } catch (Exception ignored) {}
    }

    private void initEffects() {
        int available = 0;
        try {
            equalizer = new Equalizer(0, 0);
            equalizer.setEnabled(true);
            short count = equalizer.getNumberOfBands();
            short[] range = equalizer.getBandLevelRange();
            short min = range[0], max = range[1];
            bandsBox.removeAllViews();
            for (short i = 0; i < count; i++) {
                final short band = i;
                int hz = equalizer.getCenterFreq(i) / 1000;
                String label = hz >= 1000 ? String.format(Locale.US, "%.1f kHz", hz / 1000f) : hz + " Hz";
                bandsBox.addView(text(label, 12, Color.WHITE, true));
                SeekBar seek = new SeekBar(this);
                seek.setMax(max - min);
                seek.setProgress(equalizer.getBandLevel(i) - min);
                bandsBox.addView(seek);
                seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    public void onProgressChanged(SeekBar s, int p, boolean user) {
                        if (user && equalizer != null) {
                            try { equalizer.setBandLevel(band, (short)(p + min)); } catch (Exception ignored) {}
                        }
                    }
                    public void onStartTrackingTouch(SeekBar s) {}
                    public void onStopTrackingTouch(SeekBar s) {}
                });
            }
            available++;
        } catch (Exception ignored) {
            status.setText("Некоторые эффекты недоступны на этом устройстве.");
        }

        try {
            bassBoost = new BassBoost(0, 0);
            bassBoost.setEnabled(true);
            available++;
        } catch (Exception ignored) { bassBoost = null; }

        try {
            loudnessEnhancer = new LoudnessEnhancer(0);
            loudnessEnhancer.setTargetGain(0);
            loudnessEnhancer.setEnabled(false);
            available++;
        } catch (Exception ignored) { loudnessEnhancer = null; }

        if (loudnessEnhancer != null) {
            status.setText("Усилитель готов · настройка 100–500%");
            status.setTextColor(accent);
        } else {
            status.setText("Усилитель недоступен: прошивка не разрешила LoudnessEnhancer для системного звука.");
            status.setTextColor(0xFFFFC46B);
            boosterSwitch.setEnabled(false);
            volumeSeek.setEnabled(false);
        }
    }

    private void applyPreset(String preset) {
        if (equalizer == null) {
            Toast.makeText(this, "Эквалайзер недоступен на устройстве", Toast.LENGTH_SHORT).show();
            return;
        }
        short count = equalizer.getNumberOfBands();
        short[] range = equalizer.getBandLevelRange();
        short min = range[0], max = range[1];
        for (short i = 0; i < count; i++) {
            float x = count <= 1 ? 0 : (float)i / (count - 1);
            float db;
            switch (preset) {
                case "Bass": db = (1f - x) * 650f - 180f; break;
                case "Pop": db = (float)(Math.sin(x * Math.PI) * 420f - 100f); break;
                case "Rock": db = (float)(Math.cos(x * Math.PI * 2) * 260f); break;
                default: db = 0f;
            }
            short value = (short)Math.max(min, Math.min(max, db));
            try { equalizer.setBandLevel(i, value); } catch (Exception ignored) {}
        }
        Toast.makeText(this, preset + " preset", Toast.LENGTH_SHORT).show();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        try { if (equalizer != null) { equalizer.setEnabled(false); equalizer.release(); } } catch (Exception ignored) {}
        try { if (bassBoost != null) { bassBoost.setEnabled(false); bassBoost.release(); } } catch (Exception ignored) {}
        try { if (loudnessEnhancer != null) { loudnessEnhancer.setEnabled(false); loudnessEnhancer.release(); } } catch (Exception ignored) {}
    }
}
