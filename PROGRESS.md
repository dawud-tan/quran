# PROGRESS

Catatan sesi persiapan terbit ke Google Play. Satu bagian per sesi. Perintah sesi boleh
dijalankan ulang kapan saja: lanjutkan dari butir pertama yang belum dicentang.
Konfigurasi untuk rilis pertama ada di [S2](#s2--android-70-dan-bundle-100-20-nov-2026).

## S1 — Siap terbit di Play (14–15 Nov 2026)

### Jawaban pemilik (AskUserQuestion, 14 Nov 2026)

| pertanyaan | jawaban | akibatnya di sesi ini |
| --- | --- | --- |
| Iklan? | **Tanpa iklan** | Butir 3 tidak dikerjakan: tidak ada SDK iklan, UMP, `verifyProdAdIds`, izin `AD_ID`, atau berkas `admob/*.properties`. |
| Lokasi latar belakang? | **Pertahankan** `ACCESS_BACKGROUND_LOCATION` | Manifest tidak diubah. Formulir deklarasi, pengungkapan di aplikasi, dan video demo wajib; semuanya ada di `play-store/permissions.md` dan `RELEASE-CHECKLIST.md`. |
| Judul Play? | **Jadwal Sholat, Kiblat & Quran** (29 karakter) | Dipakai di `play-store/listing-id.md`. `app_name` di perangkat tetap "Quran". |

### Daftar kerja

- [x] 1. Baseline awal — assembleDebug + lintDebug lulus (0 error, 108 peringatan), UjiHisab
      "semua pemeriksaan lolos". Keluaran di bawah.
- [x] 2. Audit izin → `play-store/permissions.md`. Manifest tidak berubah. Temuan baru: deklarasi
      lokasi presisi untuk `targetSdk 37` (wajib 27 Jan 2027).
- [x] 3. Iklan — **dilewati**, pemilik memilih tanpa iklan.
- [x] 4. Nominatim — identitas sudah benar (`User-Agent: com.quran.kiblat.salat/1.0.30` + surel).
      Yang belum memenuhi syarat adalah tembolok; ditambahkan di `lokasi/Alamat.java`
      (`perluCari`, jeda 24 jam). Dideklarasikan di `play-store/data-safety.md`, halaman privasi,
      dan dua teks di aplikasi.
- [x] 5. Penandatanganan dari `mobile.release.*` (`app/build.gradle`), assembleRelease lulus dan
      tertandatangani, `.so` 64-bit rata 16 KB, **bundle dibuat dan terverifikasi**.
- [x] 6. Aset toko di `play-store/` (listing, ikon, grafik fitur, 9 tangkapan layar, 2 video
      deklarasi, data-safety, content-rating, declarations), halaman privasi
      `/WIN_D/protek/dawud-tan.github.io/privacy-policy-jadwal-sholat-kiblat-quran.html`
      (belum di-commit di repo itu, sesuai aturan), `RELEASE-CHECKLIST.md`.
- [x] 7. Baseline akhir sama dengan awal (lint 0/108, UjiHisab identik baris demi baris). Commit.

### Perubahan kode (semuanya kecil; `hisab/` dan nama kelas rantai alarm tidak disentuh)

| Berkas | Apa | Mengapa |
| --- | --- | --- |
| `app/build.gradle` | `signingConfigs.release` dari `mobile.release.*`, hanya kalau `storeFile` ada; `ndk.debugSymbolLevel` | aturan rilis; simbol native di bundle |
| `lokasi/Alamat.java` | tembolok titik pencarian (2 km), jeda 24 jam sesudah ditolak, koma menggantung dibuang | syarat pemakaian Nominatim; notifikasi dulu tertulis "Pasar Manggis," |
| `alarm/PenjadwalAdzan.java` | satu pemeriksaan `Alamat.perluCari` sebelum tugas jaringan | idem; `setAlarmClock` tetap dipanggil lebih dulu, tidak ada yang lain berubah |
| `umum/Pref.java` | javadoc kunci `alamat_*` | pemilik kunci |
| `AktivitasUtama.java`, `izin/PengaturanIzin.java` | satu kalimat: koordinat dikirim ke OpenStreetMap (Nominatim), + atribusi | pengungkapan menurut kebijakan Data Pengguna; atribusi OSM |
| `res/layout/satuan_ayat.xml` | baris teks Arab `match_parent` → `0dp` | **bug**: tombol ⋮ tertutup teks, menu Terjemahan tidak bisa dibuka dengan sentuhan |
| `res/layout/aktivitas_dering.xml` | "Dismiss" → "Matikan" | sama dengan nama tombol di notifikasi dan di semua teks |

### Decisions

1. **Tembolok Nominatim ditambahkan walaupun butir 4 hanya meminta "periksa identitas".** Syarat
   pemakaiannya menghitung permintaan semua pengguna bersama-sama (maks. 1/detik), mewajibkan
   hasil disimpan, dan memblokir klien yang mengulang pertanyaan yang sama. Sebelum ini setiap
   `cekJadwal` (belasan kali sehari per pengguna, serentak sekota saat adzan) mengirim permintaan.
   Dengan beberapa ribu pengguna aplikasi akan diblokir. Perubahannya satu syarat di depan tugas
   jaringan; kalau dilewati, perilakunya sama dengan cabang "alamat tidak berubah" yang sudah ada.
2. **`satuan_ayat.xml` diperbaiki walaupun sesi ini bukan sesi perbaikan fitur.** Terjemahan per
   ayat adalah fitur yang diiklankan di listing; di emulator API 37 menunya hanya terbuka dari
   papan ketik. Satu atribut, diuji sebelum dan sesudah.
3. **Manifest tidak diubah sama sekali.** `uses-feature` kompas, `installLocation`, dan
   `allowBackup` dicatat sebagai keputusan pemilik (`permissions.md` §8).
4. **`SCHEDULE_EXACT_ALARM` tetap**, bukan `USE_EXACT_ALARM`: perubahan perilaku rantai alarm dan
   formulir tambahan; dicatat sebagai pilihan versi berikutnya (`permissions.md` §5).
5. **Data safety: "Precise location", collected + shared, optional.** Koordinat yang dikirim
   penuh; pengguna bisa menolak izin lokasi dan aplikasi tetap jalan.
6. **Listing tidak menyebut Kemenag sebagai sumber terjemahan** sampai pemilik memastikan asal
   berkasnya; kalimat non-afiliasi dan tautan jadwal Kemenag tetap ada.
7. **Kategori Lifestyle, umur 13+**, satu bahasa listing (id-ID).
8. **`org.gradle.jvmargs` dibiarkan 5 GB** (berkas proyek yang sudah ada; build tidak pernah
   kehabisan memori walaupun sesi lain berjalan).
9. **Tangkapan layar memakai locale aplikasi id-ID** (`cmd locale set-app-locales`), supaya jam
   dan desimal tampil cara Indonesia; locale sistem emulator tidak diubah.

### Blocked

Tidak ada yang menghalangi unggahan. Satu gerbang tidak selesai:

- ~~Uji emulator untuk APK rilis (R8): pending~~ — **lulus di lanjutan S1 (bawah).** Catatan aslinya: Build debug diuji penuh di `adsdbg` (di bawah).
  Ketika APK rilis mau diuji, `/tmp/emu-lock` sudah dipegang sesi lain dan emulatornya
  (`adsdbg -port 5570`) masih hidup sampai sesi ini berakhir. Gantinya: uji di ponsel
  sungguhan, langkahnya di `RELEASE-CHECKLIST.md` §2.
- Uji API 24 (`tiket24`) tidak berlaku: `minSdk` aplikasi ini 29. Tidak ada AVD API 29–36 di
  mesin ini, jadi yang teruji hanya API 37.

### Left over (untuk pemilik atau sesi berikutnya)

1. ~~Alarm pertama bisa memakai titik tengah Indonesia~~ — **selesai di lanjutan S1 (bawah).**
   Catatan aslinya: Kalau saat pertama dibuka ponsel belum
   punya lokasi terakhir, alarm dipasang untuk titik bawaan (Jakarta: 37–52 menit meleset).
   Layar kompas lalu menyimpan lokasi yang benar, tetapi tidak memasang ulang alarm; alarm baru
   benar sesudah aplikasi dibuka dari awal lagi atau sesudah alarm yang salah itu berbunyi sekali.
   Terlihat di emulator (alarm 03:16 padahal Subuh Jakarta 04:05). Perbaikan kecil yang diusulkan:
   di `FragmenKompas`, panggil `PenjadwalAdzan.cekJadwal` ketika lokasi tersimpan bergeser lebih
   dari sekitar 1 km. Tidak dikerjakan karena menyentuh rantai alarm.
2. **Asal konten (terjemahan, gambar kompas)** — `RELEASE-CHECKLIST.md` §0. Hak rekaman dan logo
   pihak ketiga sudah selesai di lanjutan S1.
3. **Deklarasi lokasi presisi** wajib 27 Jan 2027 — `permissions.md` §2.
4. **Tombol ⋮ di samping ayat hanya selebar ±8 dp** (sekarang bisa disentuh, tetapi di bawah
   48 dp; pre-launch report akan menandainya).
5. `uses-feature` kompas `required="true"` dan `installLocation="preferExternal"` —
   `permissions.md` §8.
6. ~~`AktivitasUtama.pasangTombolKontak`~~ — tombolnya sudah dihapus di lanjutan S1. Catatan aslinya: tombol peta memakai `setPackage` Google Maps tanpa
   menangkap `ActivityNotFoundException`; tombol surel memakai `resolveActivity` tanpa
   `<queries>` sehingga di Android 11+ tidak berbuat apa-apa (lint `QueryPermissionsNeeded`).
7. Nada pengingat Subuh: jadwal baru dihitung ulang sesudah tarhim habis (±5 menit). Kalau
   servisnya dibunuh sistem di tengah tarhim tanpa `onDestroy`, adzan Subuh hari itu tidak
   terpasang. Perilaku lama, dicatat saja.
8. Koordinat ke Nominatim dikirim dengan presisi penuh. Membulatkannya ke 2 desimal tidak
   mengubah nama tempat setingkat kelurahan dan membuat Data safety lebih ringan; bukan
   pekerjaan sesi ini.

### Uji di emulator (`adsdbg`, API 37, build debug dari pohon akhir)

- Pemasangan baru: dialog "Izin untuk Adzan" (dengan kalimat Nominatim yang baru) → izin lokasi →
  izin notifikasi → Izin Aplikasi → "Alarm & pengingat" lewat layar setelan → alarm terpasang.
- Arah Kiblat (Jakarta: 295,02°, jadwal 04:05 / 11:39 / 15:01 / 17:52 / 19:04 WIB, bayangan
  kiblat 09:36:52), Arah Terbit, Arah Tenggelam, Pengaturan Adzan, Ketepatan Kompas, pembaca,
  dialog Terjemahan (sesudah perbaikan, dengan sentuhan).
- Rantai alarm dengan jam emulator dimajukan: pengingat 10 menit Subuh 03:55 → `Servis10Menit`
  latar depan tipe `0x2` (mediaPlayback), pemutar `USAGE_ALARM` AAudio lalu tarhim → Matikan →
  alarm adzan 04:05 terpasang → `ServisAdzan` + layar penuh `AktivitasDering` saat layar mati →
  Matikan → pengingat Dzuhur 11:29 terpasang.
- Nominatim: titik bawaan → "Sulawesi Barat"; Jakarta → "Gambir"; `alamat_lintang`/`alamat_bujur`
  tersimpan; pembukaan ulang tidak mengubahnya.
- Lokasi latar: sakelar → pengungkapan → "Allow all the time" → `lokasi_latar=true`, sakelar
  "hidup" (terekam di video 1).
- `logcat`: 0 `FATAL EXCEPTION`, 0 ANR dari `com.quran.kiblat.salat`. Yang ada hanya SIGABRT
  berulang dari proses HAL emulator dan ANR `com.android.phone` (akibat `-feature
  -ModemSimulator`), bukan dari aplikasi.

### Keluaran gerbang

**Baseline awal** (HEAD `19287df`, sebelum ada perubahan):

```
$ ./gradlew --console=plain :app:assembleDebug :app:lintDebug
> Task :app:lintDebug

BUILD SUCCESSFUL in 3m 56s
57 actionable tasks: 57 executed

$ tail -1 app/build/reports/lint-results-debug.txt
0 errors, 108 warnings

$ java -cp build/uji-hisab UjiHisab
  ok    azimut kiblat Jakarta: 295.024718
  ok    di luar Indonesia NaN
  ok    jadwal Jakarta 27 Mei 2026: 04:35 05:56 11:52 15:14 17:44 17:46 18:59
  ok    Ashar Hanafi 27 Mei 2026: 16:07
  ok    maghrib Bandung 768 m: 17:46
  ok    maghrib Bandung 0 m: 17:41
  ok    jam terbit 27 Mei 2026: 05:55:35
  ok    azimut terbit 27 Mei 2026: 68.716475
  ok    jam terbenam 27 Mei 2026: 17:44:03
  ok    azimut terbenam 27 Mei 2026: 291.361207
  ok    weton 10 Okt 2026: Sabtu Kliwon
  ok    bayangan 27 Mei 2026: 2026-05-27 16:18:16 searah
  ok    bayangan 16 Juli 2026: 2026-07-16 16:27:14 searah
  ok    bayangan 28 Sep 2026 (celah ekuinoks): 2026-10-26 10:40:02 lawan
  ok    hari bayangan kiblat 2026 = 299 (dapat 299)
  ok    galat azimut bayangan <= 0.006 (dapat 0.0057)
semua pemeriksaan lolos
EXIT=0
```

108, bukan 107 seperti di CLAUDE.md lama: satu pemberitahuan versi pustaka bertambah sejak angka
itu dicatat (4 pemberitahuan `AndroidGradlePluginVersion`/`GradleDependency`).

**Baseline akhir** (pohon yang di-commit):

```
$ ./gradlew --console=plain :app:assembleDebug :app:lintDebug
BUILD SUCCESSFUL in 53s
57 actionable tasks: 17 executed, 40 up-to-date

$ tail -1 app/build/reports/lint-results-debug.txt
0 errors, 108 warnings

$ diff baseline-awal-ujihisab.txt baseline-akhir-ujihisab.txt && echo IDENTIK
IDENTIK
```

Selisih SARIF awal ↔ akhir: satu temuan berganti teks, tidak ada yang bertambah.

```
BARU:   HardcodedText aktivitas_dering.xml  Hardcoded string "Matikan", should use @string resource
HILANG: HardcodedText aktivitas_dering.xml  Hardcoded string "Dismiss", should use @string resource
```

`./gradlew :app:compileDebugJavaWithJavac --rerun`: tanpa peringatan javac.
`:app:testDebugUnitTest` tidak dijalankan: proyek ini tidak punya `src/test` (lihat CLAUDE.md).

**Rilis:**

```
$ ./gradlew --console=plain :app:assembleRelease
BUILD SUCCESSFUL in 2m
60 actionable tasks: 27 executed, 33 up-to-date

$ apksigner verify --print-certs app-release.apk
V2 Signer: certificate DN: C=ID, ST=Jawa Tengah, L=Boyolali, O=…, OU=seller, CN=Dawud Tan

$ zipalign -c -P 16 -v 4 app-release.apk        (12 baris .so, semuanya "(OK)")
Verification successful

$ llvm-readelf -lW lib/<abi>/*.so               (perataan segmen LOAD)
arm64-v8a  libc++_shared.so 0x4000   libnada_t3.so 0x4000   liboboe.so 0x4000
x86_64     libc++_shared.so 0x4000   libnada_t3.so 0x4000   liboboe.so 0x4000
armeabi-v7a, x86: 0x1000 untuk libc++_shared dan libnada_t3 (32-bit, tidak terkena syarat 16 KB)

$ ./gradlew --console=plain :app:bundleRelease
BUILD SUCCESSFUL in 10s
59 actionable tasks: 16 executed, 43 up-to-date

$ jarsigner -verify app/build/outputs/bundle/release/app-release.aab
jar verified.

$ sha256sum app/build/outputs/bundle/release/app-release.aab
e5cd2714cf81a2818f31dd84125e0775a7ee890aa9924af50929cdd8a634ed77   (17.926.375 byte, versionCode 30)
```

**Listing:**

```
$ python3 play-store/cek_listing.py
ok     Judul: 29 / 30 karakter
ok     Deskripsi singkat: 78 / 80 karakter
ok     Deskripsi lengkap: 3988 / 4000 karakter
```


## S1 lanjutan — jawaban pemilik atas temuan (15 Nov 2026)

Pemilik membalas di sesi yang sama. Semua butir di bawah selesai dan di-commit.

- [x] **Alarm mengikuti lokasi dari layar kompas.** `ui/kompas/FragmenKompas.java`:
      `pasangUlangAlarmKalauPindah` memanggil `PenjadwalAdzan.cekJadwal` ketika lokasi tersimpan
      berjarak lebih dari 1 km (`JARAK_PASANG_ULANG`) dari lokasi alarm terpasang. Diuji di
      emulator pada pemasangan baru tanpa lokasi terakhir: alarm 10:44 (titik tengah Indonesia)
      → 11:29 begitu GPS Jakarta masuk; tidak berubah ketika digeser 700 m.
- [x] **Tombol kontak di kepala laci dihapus** (permintaan pemilik: "jika tidak diperlukan, hapus
      saja"). Tiga tombol di `res/layout/daftar_menu.xml`, `pasangTombolKontak` di
      `AktivitasUtama`, dan 51 berkas ikon `whatsapp*`, `gmail*`, `pinku*` beserta tiga warna
      latarnya. Tombol peta yang membuka koordinat rumah ikut hilang. Ikon `arah*` (mawar angin,
      bukan merek) dibiarkan.
- [x] **Rekaman adzan dan tarhim tetap.** Pemilik menyatakan metadata berkasnya ia tambahkan
      sendiri dan rekamannya sudah di domain publik. `RELEASE-CHECKLIST.md` §0 mencatat itu dan
      menyarankan buktinya disimpan.
- [x] **APK rilis diuji di emulator** (`/tmp/emu-lock` sudah bebas): lulus, keluaran di bawah.
- [x] **Status pedagang**: dijawab di `play-store/declarations.md` ("Status pedagang"). URL
      kebijakan privasi bukan isian formulir itu. Draf syarat layanan ditulis di
      `/WIN_D/protek/dawud-tan.github.io/syarat-layanan.html` (belum di-commit di repo itu).

### Decisions (lanjutan)

10. **Baseline lint berubah dengan sengaja: 108 → 89 peringatan, 0 error.** Ke-19 yang hilang
    semuanya milik ikon dan kode yang dihapus atas permintaan pemilik (`IconDuplicates`,
    `UnusedResources`, `IconLocation`, `QueryPermissionsNeeded`); tidak ada temuan baru selain
    pergantian teks "Dismiss" → "Matikan". UjiHisab tetap identik.
11. **Ambang 1 km** untuk pemasangan ulang alarm: jarak sebesar itu belum menggeser jadwal satu
    detik pun, jadi alarm tidak dipasang ulang karena derau GPS, sedangkan pemasangan baru
    (ribuan km dari titik bawaan) pasti tertangkap.
12. **`versionCode` tetap 30**: belum ada bundle yang pernah diunggah.

### Keluaran gerbang (pohon yang di-commit)

```
$ ./gradlew --console=plain :app:assembleDebug :app:lintDebug
BUILD SUCCESSFUL in 21s
$ tail -1 app/build/reports/lint-results-debug.txt
0 errors, 89 warnings

$ java -cp build/uji-hisab UjiHisab | diff baseline-awal-ujihisab.txt -   →  identik

$ ./gradlew --console=plain :app:assembleRelease :app:bundleRelease
BUILD SUCCESSFUL in 1m 4s
$ jarsigner -verify app/build/outputs/bundle/release/app-release.aab
jar verified.
$ sha256sum app/build/outputs/bundle/release/app-release.aab
151276764c35046892934d3875baff6bfb057f0e2f0acb79817162aad61ae4cf   (17.689.937 byte, versionCode 30)
$ zipalign -c -P 16 4 app-release.apk   →  lulus;  14 izin di APK, sama dengan sebelumnya
```

Uji emulator `adsdbg` (API 37), 15 Nov 2026 05.06–05.09 WIB:

```
=== A. debug: alarm mengikuti lokasi dari layar kompas
lokasi terakhir emulator sebelum mulai: last location=null
lokasi tersimpan: alamat "Sulawesi Barat"
alarm sebelum ada lokasi : SiaranSepuluhMenitLalu 2026-11-15 10:44:00
lokasi tersimpan: latitude -6.175398  alamat "Gambir"
alarm sesudah GPS Jakarta: SiaranSepuluhMenitLalu 2026-11-15 11:29:00
alarm sesudah geser 700 m: SiaranSepuluhMenitLalu 2026-11-15 11:29:00
FATAL debug: 0
=== B. APK rilis (R8)
Status: ok TotalTime: 754
alarm: SiaranSepuluhMenitLalu 2026-11-15 11:29:00
servis nada: Servis10Menit isForeground=true types=0x00000002
audio: type:AAudio usage=USAGE_ALARM                      (nada T3 lewat JNI)
sesudah Matikan: servis=0 alarm: SiaranNotifikasiAdzan 2026-11-15 11:39:00
servis adzan: ServisAdzan                                 (layar penuh "Waktu dzuhur 11:39:00 / Gambir / Matikan")
sesudah Matikan di layar penuh: servis=0 alarm: SiaranSepuluhMenitLalu 2026-11-15 14:51:00
FATAL/ANR/JNI rilis: 0
```

Layar yang dilihat dari APK rilis: laci (tanpa tombol kontak), Arah Kiblat, Arah Terbit,
Pengaturan Adzan, dialog Terjemahan, layar dering. Emulator dimatikan dan `/tmp/emu-lock` dilepas.

### Left over (yang masih berlaku)

Butir 2 (asal konten), 3 (deklarasi lokasi presisi, 27 Jan 2027), 4 (tombol ⋮ sempit), 5
(`uses-feature`, `installLocation`), 7 (jadwal Subuh dihitung ulang sesudah tarhim), dan 8
(presisi koordinat ke Nominatim) dari daftar S1 di atas, ditambah deklarasi status pedagang
(tenggat 1 Feb 2027) dan dua halaman di repo `dawud-tan.github.io` yang belum di-push.

## S2 — Android 7.0 dan bundle 1.0.0 (20 Nov 2026)

- Rilis pertama memakai `minSdk 24`, `versionCode 1`, dan `versionName "1.0.0"`.
  Kode versi 30 pada catatan S1 dipakai untuk build lokal dan belum pernah diunggah ke Play.
- `assembleDebug`, `assembleRelease`, dan `UjiHisab` lulus. Lint mencatat 0 error dan
  82 peringatan, tanpa temuan baru dibandingkan dengan `HEAD`.
- Di emulator API 24, pembaca Al-Qur'an dan tiga layar kompas tampil. Sakelar lokasi latar
  mati pada awalnya dan bisa diubah. Pengingat dan adzan membangunkan layar, tombol Matikan
  menghentikan servis, dan alarm terpasang ulang sesudah boot. Mematikan Ashar mengganti
  alarm yang tertunda dan mematikan kelima waktu membatalkan alarm.
- `./gradlew :app:bundleRelease` membuat bundle 1.0.0. `bundletool validate` lulus. Manifest,
  tanda tangan, dan pustaka native keempat ABI diperiksa. Ukuran dan SHA-256 tercatat di
  [RELEASE-CHECKLIST.md](RELEASE-CHECKLIST.md).
- APK `androidTest` lama di folder keluaran Gradle dihapus. Uji bunyi, pemulihan volume,
  dan perilaku Jangan Ganggu di ponsel sungguhan masih perlu dilakukan.
