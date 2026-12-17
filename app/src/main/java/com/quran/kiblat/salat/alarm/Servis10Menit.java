package com.quran.kiblat.salat.alarm;

import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.quran.kiblat.salat.BuildConfig;
import com.quran.kiblat.salat.R;
import com.quran.kiblat.salat.izin.Izin;
import com.quran.kiblat.salat.umum.Pref;

/**
 * Pengingat 10 menit sebelum adzan: nada isyarat T3 dari {@link NadaT3}.
 * <p>
 * Selain subuh, nadanya berbunyi terus sampai pengguna mematikannya. Subuh:
 * satu putaran nada, lalu tarhim lewat MediaPlayer, lalu servisnya selesai.
 */
public class Servis10Menit extends Service {
    /**
     * Jeda sebelum langkah sesudah nada dikerjakan. Sisi asli mengembalikan
     * lama bunyinya persis, tapi bingkai terakhir masih harus mengalir keluar
     * dari penyangga aliran dulu.
     */
    private static final long MARGIN_HABIS = 250L;
    /**
     * Permintaan mematikan nada dari luar servis: tombol AktivitasDering, aksi
     * "Matikan" di notifikasi, dan notifikasi yang digeser. Lihat {@link #matikan}.
     */
    private static final String AKSI_MATIKAN = BuildConfig.APPLICATION_ID + ".MATIKAN_10_MENIT";
    /**
     * Batas nada kalau notifikasinya tidak tampil: 45 putaran x 4 detik =
     * 3 menit, lama nada sebelum ia dibuat berbunyi terus sampai dimatikan.
     */
    private static final int PUTARAN_TANPA_NOTIFIKASI = 45;

    private final Handler penjadwal = new Handler(Looper.getMainLooper());
    private MediaSession mediaSession;
    private MediaPlayer pemutar;
    private boolean menungguTarhim;
    private NadaT3 nada;
    private int volumeSebelumnya;
    private boolean volumeDinaikkan;
    private AudioManager audioManager;

    /**
     * Mematikan nada lewat servisnya sendiri, bukan stopService.
     * <p>
     * Volume alarm harus dikembalikan selagi servisnya masih di latar depan.
     * Mulai Android 17, setStreamVolume dari aplikasi yang tidak punya layar
     * terlihat maupun servis latar depan diabaikan diam-diam — dan di onDestroy
     * servisnya sudah turun dari latar depan, jadi volumenya akan tertinggal
     * di maksimum.
     */
    public static void matikan(Context context) {
        try {
            context.startService(new Intent(context, Servis10Menit.class).setAction(AKSI_MATIKAN));
        } catch (IllegalStateException ex) {
            // servisnya sudah tidak jalan dan aplikasi di latar: tidak ada yang perlu dimatikan
            context.stopService(new Intent(context, Servis10Menit.class));
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        audioManager = getSystemService(AudioManager.class);

        mediaSession = PembantuServis.buatSesi(this, "Servis10Menit", this::panggil10Menit);
        nada = new NadaT3();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && AKSI_MATIKAN.equals(intent.getAction())) {
            panggil10Menit();
            return START_NOT_STICKY;
        }

        String nama = PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_NAMA);
        String waktu = PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_WAKTU);
        String lokasitks = PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_LOKASI);

        String saluran = "10menitlagi" + nama;
        Notification notifikasi = PembantuServis.siapkanNotifikasi(this, saluran,
                "10 menit lagi " + nama, "10 menit lagi " + nama + " " + waktu, lokasitks, true, mediaSession);

        PembantuServis.mulaiLatarDepan(this, notifikasi);
        PenjadwalAdzan.catatBunyi(Pref.dari(this), nama,
                PembantuServis.ekstra(intent, PenjadwalAdzan.EKSTRA_TANGGAL), true);
        PenjadwalAdzan.segarkanJadwal(this, true);
        ServisLokasiAdzan.mulai(this);

        // Sesudah startForeground, tidak sebelumnya: mulai Android 17 volume
        // dari latar belakang hanya boleh diubah oleh servis yang sudah di
        // latar depan (dan, untuk targetSdk 37, memegang izin alarm tepat
        // dengan aliran USAGE_ALARM). Sebelum itu panggilannya diabaikan.
        if (!BuildConfig.DEBUG) {
            naikkanVolume();
        }

        // onStartCommand bisa dipanggil lagi selagi servisnya masih hidup,
        // jadi tugas lama dibuang dulu — kalau tidak, sisa tugas dari
        // panggilan sebelumnya akan memutus nada yang baru saja dimulai.
        penjadwal.removeCallbacksAndMessages(null);
        menungguTarhim = false;
        lepasPemutar();
        boolean subuh = nama.equals("subuh");
        // Tanpa notifikasi yang tampil (izinnya ditolak atau salurannya
        // dimatikan) tidak ada tombol Matikan dan layar penuhnya pun tidak
        // muncul, jadi nada tanpa batas cuma bisa dihentikan dengan paksa-
        // berhenti. Di situ nadanya dibatasi.
        String idSaluran = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? notifikasi.getChannelId() : saluran;
        boolean bisaDimatikan = Izin.notifikasiTampil(this, idSaluran);
        long durasi = nada.mulai(subuh ? 1 : bisaDimatikan ? NadaT3.TANPA_BATAS : PUTARAN_TANPA_NOTIFIKASI);
        if (durasi >= 0) {
            PembantuServis.keadaanSesi(mediaSession, PlaybackState.STATE_PLAYING);
        }

        if (subuh) {
            menungguTarhim = true;
            Runnable sesudahNada = () -> {
                menungguTarhim = false;
                nada.berhenti();
                pemutar = PembantuServis.putar(this, R.raw.tarhim_khalil_hussary, mediaSession, this::panggil10Menit);
                if (pemutar == null) {
                    panggil10Menit();
                }
            };
            if (durasi > 0) {
                penjadwal.postDelayed(sesudahNada, durasi + MARGIN_HABIS);
            } else {
                // Alirannya gagal dibuka. Jangan sampai tarhimnya ikut batal.
                sesudahNada.run();
            }
        } else if (durasi < 0) {
            // Tidak ada nada sama sekali, jadi tidak akan pernah ada yang
            // mematikannya. Tutup sekarang supaya rantai alarmnya tetap jalan.
            panggil10Menit();
        } else {
            if (durasi > 0) {
                // nadanya dibatasi karena notifikasinya tidak tampil, lihat di atas
                penjadwal.postDelayed(this::panggil10Menit, durasi + MARGIN_HABIS);
            }
        }

        return START_NOT_STICKY;
    }

    /**
     * Menutup servis. Jadwal berikutnya dihitung ulang di onDestroy, yang
     * dilewati semua jalan keluar.
     */
    private void panggil10Menit() {
        penjadwal.removeCallbacksAndMessages(null);
        menungguTarhim = false;
        lepasPemutar();
        pulihkanVolume();
        stopSelf();
    }

    private void lepasPemutar() {
        if (pemutar != null) {
            pemutar.release();
            pemutar = null;
        }
    }

    private void naikkanVolume() {
        // dipanggil lagi kalau onStartCommand datang dua kali: yang diingat
        // tetap volume sebelum alarm, bukan volume maksimum yang baru dipasang
        if (!volumeDinaikkan) {
            volumeSebelumnya = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);
            volumeDinaikkan = true;
        }
        audioManager.setStreamVolume(AudioManager.STREAM_ALARM,
                audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0);
    }

    /**
     * Harus dipanggil selagi servisnya masih di latar depan, lihat {@link #matikan}.
     */
    private void pulihkanVolume() {
        if (volumeDinaikkan) {
            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, volumeSebelumnya, 0);
            volumeDinaikkan = false;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onTaskRemoved(@Nullable Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        // Jeda antara nada T3 dan tarhim juga bagian dari alarm yang sedang berjalan.
        if (!menungguTarhim && pemutar == null && (nada == null || !nada.sedangMain())) {
            panggil10Menit();
        }
    }

    @Override
    public void onDestroy() {
        penjadwal.removeCallbacksAndMessages(null);
        if (nada != null) {
            nada.lepas();
            nada = null;
        }

        // Jalan terakhir. Biasanya volumenya sudah dikembalikan sebelum ini;
        // kalau belum (servisnya dihentikan sistem), di Android 17 panggilan
        // ini bisa diabaikan karena servisnya sudah turun dari latar depan.
        pulihkanVolume();
        lepasPemutar();
        mediaSession.release();
        PenjadwalAdzan.segarkanJadwal(this, true);
        super.onDestroy();
    }

}