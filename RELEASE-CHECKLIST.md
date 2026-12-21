# RELEASE-CHECKLIST — Jadwal Sholat, Kiblat & Quran (`com.quran.kiblat.salat`)

Untuk pemilik. Kerjakan berurutan. Semua perintah dijalankan dari `/WIN_D/protek/arsip/quran`.

Catatan historis bundle rilis 1.0.0 yang dibuat dan ditandatangani pada 20 Nov 2026.

| | |
|---|---|
| Berkas | `app/build/outputs/bundle/release/app-release.aab` |
| `minSdk` | 24 (Android 7.0) |
| `versionCode` / `versionName` | 1 / 1.0.0 |
| Ukuran | 17.935.063 byte (17,1 MiB) |
| SHA-256 | `b24e5743681490a46861cd3de4e3f4fceb52d8006fb7ac5d8e7838380f39d096` |
| Tanda tangan | `jarsigner -verify` → "jar verified." (kunci `mobile.release.*`) |
| Isi native | 4 ABI, segmen `LOAD` 64-bit selaras 16 KiB, tabel simbol dan `proguard.map` tersedia |
| Iklan | tidak ada (pilihan pemilik). Tidak ada berkas `admob/*.properties` untuk aplikasi ini |

Folder `app/build/` tidak ikut git. Bila berkas itu hilang atau kode berubah, buat ulang (langkah 2).

## 0. Putuskan dulu sebelum mengunggah

Dua hal dari audit sudah selesai pada 15 Nov 2026:

- **Rekaman adzan dan tarhim.** Pemilik menyatakan metadata berkas di `res/raw/` ditambahkannya
  sendiri dan rekaman itu sudah ditempatkan di domain publik oleh nama yang disebut. Aplikasi
  terbit dengan rekaman itu. Simpan buktinya (tautan atau tangkapan layar pernyataan domain
  publik tersebut) di luar repo: kalau suatu saat ada klaim hak cipta lewat Play, bukti itulah
  yang diminta dalam sanggahan.
- **Logo WhatsApp, Gmail, dan Google Maps** di kepala laci navigasi sudah dihapus bersama ketiga
  tombol kontaknya (termasuk tombol peta yang membuka koordinat rumah). Kontak pengembang tetap
  ada di listing Play dan di halaman privasi.

Yang masih terbuka, keputusannya milik pemilik:

1. **Asal teks Al-Qur'an, terjemahan, dan gambar kompas.** Terjemahan di `assets/Surat/` tampak
   sebagai terjemahan Kementerian Agama RI dan fonnya LPMQ Isep Misbah. Pastikan asal berkas dan
   syarat pemakaiannya; sesudah pasti, kalimat sumber di `play-store/listing-id.md` boleh
   diperjelas (lihat catatan di berkas itu). Pastikan juga gambar `arah.png`, `arah2.jpg`,
   `kiblat.png`, `sunrise.png`, dan `sunset.png` buatan sendiri atau berlisensi bebas.
2. **Lokasi latar belakang.** Pemilik memilih mempertahankannya. Itu izin yang paling mungkin
   membuat rilis pertama ditolak dan menambah waktu tinjauan. Bila tenggat Ramadan (sekitar
   8 Feb 2027) lebih penting, jalan cepatnya ada di `play-store/permissions.md` §1 "Kalau
   ditolak": satu baris manifest, boleh dikerjakan sebelum pengiriman pertama.
3. **Deklarasi status pedagang (trader)**, di tingkat akun. Lihat `play-store/declarations.md`
   bagian "Status pedagang". URL kebijakan privasi **bukan** isian formulir itu.

Dua hal lain yang memengaruhi jangkauan, juga di `permissions.md` §8: `uses-feature` kompas
`required="true"` (ponsel tanpa magnetometer tidak bisa memasang) dan
`installLocation="preferExternal"` (tidak disarankan untuk aplikasi alarm).

## 1. AdMob

Tidak ada. Aplikasi terbit tanpa iklan, tanpa SDK iklan, tanpa izin `AD_ID`.
Kalau suatu saat iklan ditambahkan: itu sesi kerja tersendiri (paket `iklan`, UMP,
`verifyProdAdIds`, berkas `/WIN_D/protek/arsip/.app-ideas/admob/jadwal-sholat-kiblat-quran.properties`),
dan listing, Data safety, serta halaman privasi harus diubah pada rilis yang sama.

## 2. Membuat bundle

```bash
cd /WIN_D/protek/arsip/quran
./gradlew --console=plain :app:assembleDebug :app:lintDebug
./gradlew --offline --no-parallel --max-workers=1 :shared:testAndroidHostTest
./gradlew --console=plain :app:bundleRelease
jarsigner -verify app/build/outputs/bundle/release/app-release.aab   # harus "jar verified."
```

Hasil: `app/build/outputs/bundle/release/app-release.aab`. Penandatanganan memakai
`mobile.release.storeFile/storePassword/keyAlias/keyPassword` di `~/.gradle/gradle.properties`;
tanpa `storeFile` build tetap jalan tetapi hasilnya **tidak bertanda tangan** dan `jarsigner`
menulis "jar is unsigned". Build yang disiapkan untuk unggahan memakai `versionCode 4`
dan `versionName "1.0.3"`. Lihat [langkah pembaruan 1.0.3](play-store/rilis-1.0.3.md).

APK debug 1.0.0 sudah diuji di emulator API 24. Layar kompas, pengingat dan adzan layar penuh,
tombol Matikan, serta pemasangan ulang sesudah boot lulus. Rincian ada di [PROGRESS.md](PROGRESS.md).
**Uji bunyi dan pemulihan volume di ponsel sungguhan sebelum mengunggah:**

```bash
./gradlew --console=plain :app:assembleRelease
/WIN_D/Android-Linux/Sdk/platform-tools/adb install -r app/build/outputs/apk/release/app-release.apk
```

Lalu: buka aplikasi, izinkan lokasi, notifikasi, dan "Alarm & pengingat"; buka Arah Kiblat sampai
koordinatnya benar; ketuk ⋮ di samping ayat → Terjemahan; tunggu satu pengingat 10 menit dan satu
adzan, matikan keduanya dari notifikasi dan dari layar penuh.

## 3. Play Console (https://play.google.com/console)

1. **Halaman privasi lebih dulu** (URL-nya diminta di formulir). Perbarui uraian
   lokasi latar untuk pencarian GPS hingga 60 detik saat pengingat dan adzan mulai berbunyi:

   ```bash
   cd /WIN_D/protek/dawud-tan.github.io
   git add privacy-policy-jadwal-sholat-kiblat-quran.html
   git commit -m "Kebijakan privasi Jadwal Sholat, Kiblat & Quran"
   git push
   curl -sI https://dawud-tan.github.io/privacy-policy-jadwal-sholat-kiblat-quran.html | head -1   # HTTP/2 200
   ```
2. **Unggah video ke YouTube** dengan visibilitas **Unlisted** dan catat tautannya:
   - Rekam alur opt-in dan pencarian GPS sesuai §1 untuk deklarasi lokasi latar dan servis Location.
   - `play-store/video/video-servis-adzan.mp4` → deklarasi servis Media playback
3. **Create app**: nama "Jadwal Sholat, Kiblat & Quran", default language Indonesian (id-ID),
   App, Free. Centang kedua deklarasi.
4. **Dashboard → Set up your app**, isi dari berkas berikut:

   | Formulir | Jawaban ada di |
   |---|---|
   | Privacy policy | `https://dawud-tan.github.io/privacy-policy-jadwal-sholat-kiblat-quran.html` |
   | App access | `play-store/declarations.md` (tanpa login) |
   | Ads | `play-store/declarations.md` (**No**) |
   | Content rating | `play-store/content-rating.md` |
   | Target audience | `play-store/declarations.md` (18 tahun ke atas, Restrict minor access) |
   | Data safety | `play-store/data-safety.md` (sesuai versi yang masih didistribusikan) |
   | Advertising ID | `play-store/declarations.md` (**No**) |
   | Government, Financial, Health, News | `play-store/declarations.md` (semua "tidak") |
   | Store settings: category, contact, website | `play-store/declarations.md` (Lifestyle; website **https://dawud-tan.github.io**) |

5. **Deklarasi izin**, muncul di App content sesudah bundle diunggah (langkah 7 sampai tahap
   "Save", belum "Send for review"). Kerjakan dalam urutan ini; teks tempelnya di
   `play-store/permissions.md`:

   | # | Formulir | Bagian di permissions.md | Butuh video |
   |---|---|---|---|
   | 1 | Sensitive app permissions → Location → **background location** | §1 | ya, video 1 |
   | 2 | Sensitive app permissions → Location → **precise location** (kalau sudah muncul; wajib sebelum 27 Jan 2027) | §2 | tidak |
   | 3 | **Foreground service permissions** → Media playback | §3 | ya, video 2 |
   | 3a | **Foreground service permissions** → Location | §3 | ya, video GPS |
   | 4 | **Full-screen intent** → Alarm | §4 | tidak |
   | – | Exact alarm | §5: tidak ada formulir untuk `SCHEDULE_EXACT_ALARM` | – |

6. **Main store listing** (Grow → Store presence): judul, deskripsi singkat, dan deskripsi lengkap
   dari `play-store/listing-id.md` (cek panjang: `python3 play-store/cek_listing.py`).
   App icon `play-store/icon-512.png`; feature graphic `play-store/feature-1024x500.png`;
   unggah kedelapan tangkapan layar ponsel di `play-store/screenshots/` sesuai urutan nama berkas
   (1080×1920).
7. **Production → Countries/regions**: Indonesia. **Create new release**: unggah
   `app-release.aab`, isi Release name sesuai `versionName` di `app/build.gradle`,
   lalu salin bagian [Yang baru](play-store/listing-id.md#yang-baru) sebagai catatan rilis.
   Bila akun mewajibkan uji tertutup lebih dahulu (akun perorangan baru: 12 penguji, 14 hari),
   unggah bundle yang sama ke track Closed testing.
8. **Send for review.** Dengan lokasi latar, tinjauan pertama bisa makan waktu jauh lebih lama
   dari biasanya (hitung dalam minggu, bukan hari).

Bila sebuah deklarasi ditolak, surel penolakan menyebut formulirnya. Jalan mundur untuk masing-
masing ada di `permissions.md` ("Kalau ditolak" di §1 dan §2, "Risiko" di §3).

## 4. Setelah disetujui

1. Pasang dari Play di ponsel sendiri. Ulangi uji singkat di langkah 2, ditambah: nyalakan
   "Perbarui lokasi sebelum adzan" dan pastikan dialog penjelasannya muncul sebelum dialog sistem.
2. Di listing, pastikan website tetap `https://dawud-tan.github.io` dan tautan kebijakan privasi
   terbuka. `app-ads.txt` tidak berperan selama aplikasi tanpa iklan.
3. Commit repo ini bila ada perubahan sesudah S1. Jangan pernah meng-commit kunci.
4. Catat di kalender: **27 Januari 2027**, deklarasi lokasi presisi wajib (`permissions.md` §2).

## 5. Yang dipantau 30 hari pertama

- **Ulasan "jadwal salah" / "adzan telat"**: balas dalam 24 jam dan minta nama kotanya.
  Bandingkan dengan `PrayTime.hitung` pada uji host modul `:shared` untuk koordinat kota itu. Selisih 1–2
  menit dari jadwal Kemenag itu wajar (ihtiyati bawaan 2 menit bisa diatur pengguna). Selisih
  puluhan menit hampir pasti karena lokasi belum pernah terbaca (aplikasi memakai titik tengah
  Indonesia sampai ada lokasi). Minta pengguna membuka layar Arah Kiblat sekali di tempat
  terbuka: begitu koordinatnya muncul, alarm ikut dihitung ulang.
- **Ulasan "adzan tidak bunyi"**: hampir selalu izin "Alarm & pengingat" yang belum diberikan
  (mati sejak pemasangan di Android 14+), atau merek ponsel yang menutup paksa aplikasi. Arahkan
  ke menu Izin Aplikasi. Kalau keluhan ini banyak, pertimbangkan `USE_EXACT_ALARM`
  (`permissions.md` §5).
- **Android vitals**: crash dan ANR, terutama di `Servis10Menit`, `ServisAdzan`, dan
  `libnada_t3.so`. Bundle memuat `proguard.map` untuk jejak tumpukan Java. Simpan simbol native
  dari build rilis yang cocok jika jejak tumpukan C++ perlu diterjemahkan.
- **Pre-launch report** (Release → Testing): periksa tangkapan layar di ponsel kecil dan
  peringatan aksesibilitas. Tombol ⋮ di samping ayat lebarnya hanya sekitar 8 dp dan akan
  ditandai "touch target too small".
- **Rating menjelang Ramadan**: minggu pertama Februari 2027 adalah puncak pencarian. Rilis
  perbaikan terakhir sebaiknya masuk sebelum 25 Januari 2027.
