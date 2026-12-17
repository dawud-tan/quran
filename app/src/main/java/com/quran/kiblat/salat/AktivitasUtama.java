package com.quran.kiblat.salat;

import android.media.AudioManager;
import android.os.Bundle;

import androidx.activity.ComponentActivity;

import com.quran.kiblat.salat.ui.TampilanUtama;
import com.quran.kiblat.salat.ui.JendelaQuran;

/**
 * Aktivitas peluncur; seluruh tampilan dan navigasi dikelola Compose.
 */
public class AktivitasUtama extends ComponentActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        JendelaQuran.siapkan(this);
        super.onCreate(savedInstanceState);
        setVolumeControlStream(AudioManager.STREAM_ALARM);
        TampilanUtama.pasang(this, savedInstanceState == null);
    }
}