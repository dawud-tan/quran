package com.quran.kiblat.salat.alarm;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.MediaMetadata;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ServiceCompat;

import com.quran.kiblat.salat.BuildConfig;
import com.quran.kiblat.salat.R;
import com.quran.kiblat.salat.izin.Izin;

import java.io.IOException;

/**
 * Bagian yang sama persis di {@link Servis10Menit} dan {@link ServisAdzan}:
 * pemutar di aliran alarm, saluran notifikasi, dan notifikasinya sendiri
 * beserta layar penuhnya. Dulu disalin di kedua servis.
 */
final class PembantuServis {

    static final float PENGUATAN_ALARM = BuildConfig.DEBUG ? 0.01f : 1f;

    private static final long[] POLA_GETAR = {0, 1000, 200, 1000};
    /**
     * Kode yang sama dipakai kedua servis untuk layar penuhnya: hanya satu
     * AktivitasDering yang tampil, dan yang terbaru menimpa ekstranya.
     */
    private static final int KODE_LAYAR_PENUH = 1;
    private static final int KODE_MATIKAN = 1;
    private static final String AKSI_SESI_MATIKAN = BuildConfig.APPLICATION_ID + ".SESI_MATIKAN";
    private static final AudioAttributes ATRIBUT_ALARM = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build();

    private PembantuServis() {
    }

    /**
     * Panggil sesudah startForeground. Pemutar baru mencegah callback putaran lama
     * menghentikan alarm yang baru dimulai saat servis menerima perintah ulang.
     */
    static MediaPlayer putar(Context context, int idBerkas, MediaSession sesi, Runnable selesai) {
        MediaPlayer pemutar = null;
        try {
            pemutar = new MediaPlayer();
            pemutar.setAudioAttributes(ATRIBUT_ALARM);
            pemutar.setOnPreparedListener(siap -> {
                try {
                    siap.setVolume(PENGUATAN_ALARM, PENGUATAN_ALARM);
                    siap.start();
                    keadaanSesi(sesi, PlaybackState.STATE_PLAYING);
                } catch (IllegalStateException ex) {
                    Log.w("PembantuServis", "Gagal memulai suara alarm", ex);
                    selesai.run();
                }
            });
            pemutar.setOnCompletionListener(habis -> selesai.run());
            pemutar.setOnErrorListener((gagal, kode, rincian) -> {
                Log.w("PembantuServis", "Gagal memutar suara alarm: " + kode + "/" + rincian);
                selesai.run();
                return true;
            });
            pemutar.setDataSource(context, uriRaw(idBerkas));
            keadaanSesi(sesi, PlaybackState.STATE_BUFFERING);
            pemutar.prepareAsync();
            return pemutar;
        } catch (IOException | RuntimeException ex) {
            if (pemutar != null) {
                pemutar.release();
            }
            Log.w("PembantuServis", "Gagal menyiapkan suara alarm", ex);
            return null;
        }
    }

    /**
     * Kedua servis bisa hidup bersamaan. Masing-masing menggunakan tag sesinya sendiri.
     */
    static MediaSession buatSesi(Context context, String tag, Runnable matikan) {
        MediaSession sesi = new MediaSession(context, tag);
        sesi.setPlaybackToLocal(ATRIBUT_ALARM);
        sesi.setCallback(new MediaSession.Callback() {
            @Override
            public void onPause() {
                matikan.run();
            }

            @Override
            public void onStop() {
                matikan.run();
            }

            @Override
            public void onCustomAction(@NonNull String aksi, Bundle tambahan) {
                if (AKSI_SESI_MATIKAN.equals(aksi)) {
                    matikan.run();
                }
            }
        });
        return sesi;
    }

    static void keadaanSesi(MediaSession sesi, int keadaan) {
        sesi.setPlaybackState(new PlaybackState.Builder()
                .setState(keadaan, PlaybackState.PLAYBACK_POSITION_UNKNOWN,
                        keadaan == PlaybackState.STATE_PLAYING ? 1f : 0f)
                .setActions(PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_STOP)
                .addCustomAction(AKSI_SESI_MATIKAN, "Matikan", R.drawable.ic_matikan)
                .build());
    }

    private static Uri uriRaw(int idBerkas) {
        return Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://"
                + BuildConfig.APPLICATION_ID + "/" + idBerkas);
    }

    /**
     * Membuat saluran notifikasinya (atau memakai yang sudah ada), lalu
     * menyiapkan notifikasi alarm lengkap dengan layar penuh kalau diizinkan.
     *
     * @param saluran      id dasar saluran
     * @param sepuluhMenit true dari Servis10Menit; menentukan servis mana
     *                     yang dimatikan tombol di layar penuh
     */
    @SuppressLint("FullScreenIntentPolicy")
    @SuppressWarnings("deprecation") // Prioritas diatur per notifikasi sebelum Android 8.
    static Notification siapkanNotifikasi(Service servis, String saluran,
                                          String keteranganSaluran, String judul,
                                          String isi, boolean sepuluhMenit, MediaSession sesi) {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager pengelola = servis.getSystemService(NotificationManager.class);
            // Suara dan getaran saluran yang sudah terdaftar tidak bisa diubah oleh aplikasi.
            String idSaluran = sepuluhMenit ? saluran + "_hening" : saluran;
            if (!sepuluhMenit || pengelola.getNotificationChannel(idSaluran) == null) {
                NotificationChannel lama = sepuluhMenit ? pengelola.getNotificationChannel(saluran) : null;
                int kepentingan = lama == null ? NotificationManager.IMPORTANCE_HIGH : lama.getImportance();
                if (kepentingan <= NotificationManager.IMPORTANCE_MIN) {
                    // Android bisa menaikkan kepentingan saluran baru saat servis mulai.
                    idSaluran = saluran;
                } else {
                    String namaSaluran = sepuluhMenit ? keteranganSaluran : saluran;
                    NotificationChannel channel = new NotificationChannel(idSaluran, namaSaluran, kepentingan);
                    channel.setDescription(keteranganSaluran);
                    channel.enableLights(lama == null || lama.shouldShowLights());
                    channel.setLightColor(lama == null ? 0xff00ff00 : lama.getLightColor());
                    channel.setBypassDnd(lama == null || lama.canBypassDnd());
                    channel.setShowBadge(lama == null || lama.canShowBadge());
                    if (!sepuluhMenit) {
                        channel.setVibrationPattern(POLA_GETAR);
                        channel.enableVibration(true);
                    }
                    if (sepuluhMenit || BuildConfig.DEBUG) {
                        channel.setSound(null, null);
                    }
                    pengelola.createNotificationChannel(channel);
                }
            }
            builder = new Notification.Builder(servis, idSaluran);
        } else {
            builder = new Notification.Builder(servis)
                    .setPriority(Notification.PRIORITY_HIGH)
                    .setVibrate(sepuluhMenit ? null : POLA_GETAR)
                    .setLights(0xff00ff00, 1000, 1000);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        }

        sesi.setMetadata(new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE, judul).build());
        keadaanSesi(sesi, PlaybackState.STATE_BUFFERING);
        sesi.setActive(true);
        PendingIntent matikan = niatMatikan(servis, sepuluhMenit ? SiaranMatikan.AKSI_10_MENIT : SiaranMatikan.AKSI_ADZAN);
        builder.setSmallIcon(R.mipmap.ic_launcher)
                .setLargeIcon(BitmapFactory.decodeResource(servis.getResources(), R.mipmap.ic_launcher))
                .setContentTitle(judul)
                .setContentText(isi)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_ALARM)
                .setStyle(new Notification.MediaStyle().setMediaSession(sesi.getSessionToken())
                        .setShowActionsInCompactView(0))
                .setDeleteIntent(matikan)
                .addAction(new Notification.Action.Builder(
                        Icon.createWithResource(servis, R.drawable.ic_matikan), "Matikan", matikan).build());

        if (Izin.layarPenuh(servis)) {
            Intent fsi = AktivitasDering.niat(servis, judul, isi, sepuluhMenit)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            builder.setFullScreenIntent(PendingIntent.getActivity(servis, KODE_LAYAR_PENUH, fsi,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT), true);
        }
        return builder.build();
    }

    static void mulaiLatarDepan(Service servis, Notification notifikasi) {
        int tipe = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK : 0;
        ServiceCompat.startForeground(servis, 1, notifikasi, tipe);
    }

    /**
     * Untuk tombol "Matikan" dan untuk notifikasi yang digeser.
     *
     * @param aksi {@link SiaranMatikan#AKSI_10_MENIT} atau
     *             {@link SiaranMatikan#AKSI_ADZAN}. Aksinya beda, jadi kedua
     *             servis mendapat PendingIntent yang terpisah.
     */
    static PendingIntent niatMatikan(Context context, String aksi) {
        return PendingIntent.getBroadcast(context, KODE_MATIKAN,
                new Intent(context, SiaranMatikan.class).setAction(aksi),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /**
     * Ekstra Intent yang tidak pernah null: kosong kalau tidak dibawa.
     */
    static String ekstra(Intent intent, String nama) {
        String nilai = intent == null ? null : intent.getStringExtra(nama);
        return nilai == null ? "" : nilai;
    }
}