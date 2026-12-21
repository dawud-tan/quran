package com.quran.kiblat.salat.alarm;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;

import androidx.activity.ComponentActivity;

import com.quran.kiblat.salat.ui.JendelaQuran;


/**
 * Layar penuh di atas layar kunci saat alarm berbunyi, dengan satu tombol
 * untuk mematikannya. Dibuka lewat full-screen intent dari notifikasi kedua
 * servis, lihat {@link PembantuServis#siapkanNotifikasi}.
 */
public class AktivitasDering extends ComponentActivity {

    private static final String EKSTRA_JUDUL = "judul";
    private static final String EKSTRA_ISI = "isi";
    private static final String EKSTRA_SEPULUH_MENIT = "sepuluhMenit";

    /**
     * @param sepuluhMenit true kalau dibuka oleh {@link Servis10Menit}, false
     *                     oleh {@link ServisAdzan}
     */
    static Intent niat(Context context, String judul, String isi, boolean sepuluhMenit) {
        return new Intent(context, AktivitasDering.class)
                .putExtra(EKSTRA_JUDUL, judul)
                .putExtra(EKSTRA_ISI, isi)
                .putExtra(EKSTRA_SEPULUH_MENIT, sepuluhMenit);
    }

    @Override
    @SuppressWarnings("deprecation") // Android 7–8.0 masih memakai flag jendela.
    protected void onCreate(Bundle savedInstanceState) {
        JendelaQuran.siapkan(this);
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }

        Intent intent = getIntent();
        boolean sepuluhMenit = intent.getBooleanExtra(EKSTRA_SEPULUH_MENIT, false);
        TampilanDering.pasang(this, PembantuServis.ekstra(intent, EKSTRA_JUDUL),
                PembantuServis.ekstra(intent, EKSTRA_ISI), () -> {
                    if (sepuluhMenit) {
                        Servis10Menit.matikan(this);
                    } else {
                        ServisAdzan.matikan(this);
                    }
                    finish();
                });

        setVolumeControlStream(AudioManager.STREAM_ALARM);
    }
}