# Al-Qur'an, Adzan & Kiblat

Aplikasi Android (Kotlin Multiplatform untuk hisab dan Compose Multiplatform untuk bacaan, Java 25 untuk layanan Android, Kotlin/Jetpack Compose untuk UI, dan satu pustaka C++ kecil) yang menggabungkan:

- **pembaca Al-Qur'an** per surat atau per juz, dengan terjemahan per ayat;
- **adzan otomatis** lima waktu, dengan pengingat 10 menit sebelumnya;
- **arah kiblat** dengan kompas, ditambah **bayangan kiblat** (saat bayangan
  benda tegak jatuh tepat di garis kiblat, tanpa kompas sama sekali);
- **arah terbit dan tenggelam** matahari.

Pembacaan, terjemahan, jadwal dan arah bekerja luring. Latihan Bacaan memakai
koneksi saat pertama menyiapkan model dan saat akses perlu diperbarui. Nama desa atau kelurahan dan kecamatan di layar Arah Kiblat
dan notifikasi adzan dicari di ponsel dari data batas wilayah Badan Informasi
Geospasial (BIG), edisi Juni 2026. Tombol segarkan di samping koordinat meminta
lokasi GPS terkini dan meminta izin lokasi tepat bila belum diberikan.

Hanya Indonesia yang benar-benar didukung: arah kiblat dihitung khusus untuk
wilayah Indonesia, dan kriteria jadwalnya mengikuti Kemenag RI.

## Membangun

Sejak versi 1.0.9 (kode 10), aplikasi memerlukan **Android 8.0 Oreo (API 26)**,
sesuai batas minimum TajweedFormer. Batas ini berlaku untuk seluruh aplikasi,
termasuk pembaca dan alarm. Instalasi Android 7 tetap memakai versi sebelumnya.

Versi 1.0.10 (kode 11) menetapkan versi minimum Fragment 1.9.1 di Gradle
untuk dependensi transitif TajweedFormer melalui Play Integrity dan Google Play services.

Repositori ini saat ini hanya membangun aplikasi Android. Untuk port iOS,
**iOS 15.0** adalah versi minimum dengan setelan bawaan Kotlin/Native dan
target penerapan Xcode saat ini. Compose Multiplatform 1.13.0 mendukung iOS 14.
iOS 14.8.1 berada di bawah batas toolchain tersebut. Port iOS masih
memerlukan target di `:shared`, aplikasi iOS, dan pengujian.
[Kotlin/Native](https://kotlinlang.org/docs/native-target-support.html#supporting-lower-apple-target-versions),
[Compose Multiplatform](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html#supported-platforms),
[Xcode](https://developer.apple.com/xcode/system-requirements/)

Di Android 8–9, izin lokasi biasa juga mencakup akses latar. Aplikasi memakai akses latar setelah pengguna menyalakan sakelar di Izin
Aplikasi.
Mawar angin kiblat memakai `res/drawable/arah.xml`, vektor 32 arah dengan skala
360°. Bitmap kompas lain disimpan di `drawable-nodpi` agar Android tidak
memperbesarnya saat memuat pada layar berkerapatan tinggi.

Butuh JDK 25, Android SDK (jalurnya di `local.properties`, tidak ikut repo),
serta NDK dan CMake dengan versi yang dipatok di `app/build.gradle`.

```bash
./gradlew :app:assembleDebug     # gerbang utama; ikut membangun kode C++
./gradlew :app:buildCMakeDebug   # C++ saja, keempat ABI — lebih cepat kalau hanya mengubah cpp/
./gradlew :app:assembleRelease   # R8 + shrinkResources + lintVital; bertanda tangan kalau kunci mobile.release.* ada
./gradlew :app:bundleRelease     # .aab untuk Play, di app/build/outputs/bundle/release/
./gradlew :app:lintDebug         # laporan di app/build/reports/lint-results-debug.sarif
./gradlew :app:installDebug      # pasang ke ponsel yang tersambung
```

Selalu pakai `./gradlew`, bukan `gradle` yang terpasang global.

UI memakai Compose Material 3. Modul Android memakai Navigation Compose dan menyimpan penanda di berkas preferensi `pref`.
Kode di `shared/src/commonMain` menampilkan daftar surat dan juz, ayat dan terjemahan,
Tahlil, Yasin Fadlilah, dan Shalawat. JSON luring dan fon LPMQ berada di
`shared/src/commonMain/composeResources/` dan dikemas bersama aplikasi.
`TemaQuran.kt` mengatur warna dan tipografi. `JendelaQuran.kt` menerapkan tema
jendela Android untuk layar peluncur dan alarm. Java memanggil Compose melalui
`TampilanUtama.pasang` dan `TampilanDering.pasang`.

Baca membuka ayat terakhir yang ditandai, dengan Al-Fatihah sebagai bacaan awal.
Di Daftar, pilih tab Surat atau Juz lalu ketuk nama untuk membaca dari awal.
Kembali atau Baca mengembalikan posisi gulir pembaca jika belum memilih baris.
Daftar mengingat tab dan gulir masing-masing indeks. Untuk menyimpan ayat bagi
peluncuran berikutnya, pilih **Tandai terakhir dibaca** dari menu ayat.

### Latihan Bacaan (Android)

Di pembaca Surat maupun Juz, pilih **⋮ → Latihan Bacaan** pada satu ayat.
Basmalah sisipan tidak mempunyai nomor ayat. Saat pertama kali membuka latihan, baca penjelasan lalu pilih
**Setuju dan siapkan** untuk membuka klien Quran Lab dan mengunduh model
terenkripsi beserta acuannya. **Mulai** meminta izin mikrofon. **Selesai**
menutup rekaman dan menghitung hasil. Kembali membaca atau meninggalkan
aplikasi membatalkan sesi. Pembaca, penanda, jadwal dan alarm tetap dapat
dipakai luring tanpa konfigurasi latihan.

Dependensi Android adalah `ai.quranlab:tajweedformer:4.1.2`. Simpan kunci
pengembangan untuk `com.quran.kiblat.salat.debug` sebagai `QURANLAB_KEY` dan
kunci produksi untuk `com.quran.kiblat.salat` sebagai `QURANLAB_PRODUCTION_KEY`
di `local.properties` yang diabaikan Git. Variabel lingkungan dengan nama yang
sama didahulukan bila ada. Gradle memasukkan setiap kunci ke varian terkait.
APK debug berkunci hanya untuk pengujian pribadi. Gradle memakai JKS pemilik
untuk menandatangani APK rilis. Model mendukung ARM64 dan ARMv7.
x86_64 memerlukan kunci pengembangan. Mikrofon bersifat opsional untuk
pemasangan. SDK menambahkan izin internet, status jaringan dan rekam audio.

Inferensi berjalan di perangkat. Persiapan memerlukan akses ke Quran Lab
untuk memeriksa kunci, aplikasi, perangkat dan hak akses model. Pembukaan
luring bergantung pada berkas terverifikasi dan masa berlaku akses. SDK
mengirim statistik pemakaian (termasuk hitungan ayat), kinerja, versi
aplikasi/model, informasi perangkat dan laporan gangguan. Donasi bersifat
terpisah. Sesudah pengguna menyetujuinya, SDK dapat mengunggah audio dan
metadata rekaman ke Quran Lab di latar belakang. Setelah penyiapan dimulai,
buka **Pengaturan donasi → Bagikan bacaan saya** untuk memilih berbagi. Menu
ini juga menyediakan pilihan berhenti, hapus donasi dan kode pemulihan.
Persetujuan penyiapan disimpan di `noBackupFilesDir` setelah pengguna memilih
**Setuju dan siapkan**. Menutup dialog tanpa menyetujui tidak menyimpan pilihan.
Latihan berikutnya membuka model lokal secara otomatis untuk surat atau juz mana pun.
SDK menangani pembaruan di latar belakang. Jika penyiapan gagal, pilih **Coba lagi**
tanpa mengulangi persetujuan. Menghapus data aplikasi atau memasang ulang aplikasi
menghapus persetujuan. Pengguna versi lama perlu menyetujui sekali karena pilihan
sebelumnya hanya tersimpan selama dialog terbuka.
Persetujuan donasi dikelola SDK pada instalasi.

Rilis memakai kunci produksi dan menyasar pengguna **18 tahun ke atas**.
Pembatasan usia mengandalkan **Restrict minor access** di Google Play.
Aplikasi tidak meminta tanggal lahir. Pengguna yang sudah memasang aplikasi
tetap dapat memakainya. Verifikasi pembatasan distribusi dan jalur
donasi pada paket yang ditandatangani Google Play sebelum peluncuran.

Garis bawah menandai kata yang sudah terikuti sementara. Hasil akhir
membandingkan bacaan dengan acuan Hafs untuk ayat tersebut. Jika model
mengembalikan seluruh ayat tanpa pemisah kata, aplikasi memakai batas kata
dari acuan ketika semua bunyinya cocok persis. Pemeriksaan
substitusi, penghilangan, sisipan vokal, dan penyimpangan per kata memakai
perbandingan CTC seluruh rekaman dan ambang
`strict` berstatus `validated`. Pemeriksaan mad menggunakan rentang bunyi pada bingkai
20 ms dan kalibrasi konteks yang sama. Batas kata yang berbeda, bentuk
yang ambigu dan bukti yang belum cukup dibiarkan tanpa nilai. Hasil
otomatis bisa keliru dan tidak menggantikan bimbingan guru.
[SDK Android](https://sdk.quranlab.ai/docs/quickstart/android)
· [Metode penilaian](https://sdk.quranlab.ai/docs/engine)

**Salat & Arah** berisi Arah Kiblat, Arah Terbit, Arah Tenggelam,
Pengaturan Adzan dan Ketepatan Kompas. Ketiga layar arah kembali ke
Salat & Arah, lalu Kembali memulihkan posisi di Baca. Sensor dan pencarian
GPS layar arah dimulai saat layar arah dibuka. Kedua dialog kembali ke
Salat & Arah saat ditutup. Menu aplikasi hanya memuat **Izin Aplikasi**.
Dialog izin juga bisa dibuka lewat **Atur** pada pemberitahuan izin alarm.

Pilih **Tahlil & Yasin** pada bilah bawah. Tab **Tahlil** dan **Yasin Fadlilah**
menyimpan posisi gulir masing-masing selama lembar ini dibuka. Keduanya bisa
dibaca luring. Kembali memulihkan posisi gulir di **Baca**.

- **Tahlil** dibuka dalam edisi **Ringkas** yang memuat bagian 1–14 dan 26–39.
  Pilih **Lengkap** untuk membaca seluruh 39 bagian, dari pengantar hadiah
  Al-Fatihah hingga doa penutup. Garis memisahkan setiap bagian. Lafaz Arab di
  `files/tahlil.json` mengikuti NU Online 2.29.0. [Quran NU Online](https://quran.nu.or.id/tahlil) ·
  [Aplikasi NU Online](https://play.google.com/store/apps/details?id=id.or.nu.app)
- **Yasin Fadlilah** memakai 83 ayat dari `files/Surat/36.json` dan sisipan
  dari `files/yasin_fadlilah.json`. Urutan Arab dari taawuz hingga doa penutup
  mengikuti edisi H. Fachrurazi, *Terjemahan Yāsīn Faḍilah Berikut Doa-doa*,
  Sinar Baru Algensindo, hlm. 7–72. Setiap penyebutan Nabi Muhammad dalam
  sisipan memakai lafaz *sayyidinā*.
  Ayat 1, penutup ayat 38, dan ayat 58 terbaca total 7, 12, dan 11 kali.
  Penutup ayat 38 dibaca lagi sesudah kedua doa, dan doa sesudah ayat 58
  bertanda ×٣. Dua bacaan yang diawali petikan ayat 81 tampil sesudah ayat 80.
  Garis memisahkan setiap bagian. Sisipan memakai warna #767676 dengan latar
  putih atau hitam sesuai tema. [Pindaian edisi Sinar Baru Algensindo](https://repository.uinjkt.ac.id/dspace/bitstream/123456789/42310/1/Fulltext.pdf#page=158)

Pilih **Shalawat** pada bilah bawah untuk membaca **Shalawat Munjiyat**
atau **Shalawat Nariyah**, dalam urutan itu. Teks Arab lengkap tersimpan
luring. Kembali dari bacaan membuka daftar Shalawat. Kembali sekali lagi
memulihkan posisi gulir di **Baca**.

- **Shalawat Munjiyat** memakai tajuk Arab dan lafaz lengkap edisi
  Quran NU Online di `files/shalawat-munjiyat.json`. [Shalawat Munjiyat](https://quran.nu.or.id/wirid/shalawat/shalawat-munjiyat)
- **Shalawat Nariyah** memakai tajuk Arab dan lafaz lengkap edisi
  Quran NU Online di `files/shalawat-nariyah.json`. [Shalawat Nariyah](https://quran.nu.or.id/wirid/shalawat/shalawat-nariyah)

Judul, tajuk Arab, baris pembuka, dan seluruh lafaz cocok persis dengan
layar bacaan NU Online 2.29.0 (`id.or.nu.app`). Di daftar Shalawat NU
Online, Munjiyat berada di urutan 21 dan Nariyah di urutan 23. Perbandingan
langsung dilakukan pada AVD SDK 37.2 dengan GPU host. [APK NU Online](https://apkpure.net/nu-online-quran-sholat-tahlil/id.or.nu.app/download)

Ketiga layar arah menampilkan kompas dan azimut di bagian atas. Arah Terbit dan
Arah Tenggelam juga menampilkan waktu kejadian di bagian itu. Layar Arah Kiblat
memuat kartu bayangan kiblat dan jadwal salat. Rincian lokasi dan medan magnet
bisa dilihat dengan menggulir ke bawah.

Arah Kiblat dibuka pada jadwal hari ini. Di atas jadwal ada hari dan pasaran Jawa,
tanggal Masehi, serta tanggal kamariah. Ketuk ‹ atau › untuk memindahkan jadwal
satu hari. Pilihan bertahan saat layar direkreasi. Menelusuri jadwal hanya mengubah
tanggal dan jam salat yang ditampilkan. Alarm dan bayangan kiblat tetap mengikuti
hari berjalan.

Tanggal kamariah memakai kalender sipil tabular Android ICU secara luring.
Metode ini memakai siklus 30 tahun dan mengikuti batas hari
tanggal Masehi yang ditampilkan. Hasil diberi label **perkiraan** karena awal
bulan dapat berbeda dari penetapan resmi. Misalnya, tabular menghasilkan
1 Ramadan 1445 H pada 11 Maret 2024, sedangkan sidang isbat Kemenag
menetapkannya pada 12 Maret 2024.
[Rujukan Android ICU](https://developer.android.com/reference/android/icu/util/IslamicCalendar.CalculationType#ISLAMIC_CIVIL) ·
[Penetapan Kemenag](https://kemenag.go.id/pers-rilis/pemerintah-tetapkan-1-ramadan-1445-h-jatuh-pada-12-maret-2024-6LqLP)

Agar PC tetap responsif, `gradle.properties` membatasi heap Gradle ke 2 GiB,
prosesor yang dilihat JVM ke dua, dan pekerja build ke satu. Paralelisme proyek
dimatikan dan Kotlin dikompilasi di proses Gradle. Jalankan satu pekerjaan berat
pada satu waktu; untuk CMake atur `CMAKE_BUILD_PARALLEL_LEVEL=1`. Build lebih lambat,
tetapi tidak lagi meminta heap 5 GiB atau memakai seluruh prosesor.

Contoh PowerShell (kutip argumen properti yang mengandung titik):
```powershell
$env:CMAKE_BUILD_PARALLEL_LEVEL = '1'
./gradlew :app:assembleDebug --max-workers=1 --no-parallel '-Pkotlin.compiler.execution.strategy=in-process'
./gradlew --stop
```

## Memeriksa tanpa ponsel

Sumber uji instrumentasi ada di `app/src/androidTest/kotlin/`: menu terjemahan lewat sentuhan,
pemulihan dialog sesudah rekreasi, kompatibilitas penanda baca, dan `UjiAsetQuran`
yang membandingkan 114 surat serta 30 juz dengan patokan SHA-256 sebelum pemangkasan.
UjiNavigasiBaca menjalankan aktivitas utama, memilih surat dan juz, lalu memeriksa
gulir saat kembali serta pemulihan tab setelah rekreasi aktivitas. Uji penanda
memakai berkas preferensi tersendiri.
`UjiTahlilYasin` memeriksa 83 nomor dan teks ayat terhadap aset, letak dan
jumlah baca sisipan, serta patokan isi kedua bacaan. Uji aktivitas menelusuri
mode Ringkas dan Lengkap serta kedua tab, memeriksa lafaz dan warna pengulangan,
membuka Izin Aplikasi dari bacaan, dan memeriksa pemulihan posisi gulir.
`UjiShalawat` memeriksa dua entri sesuai urutan, judul dan pembuka dari
pembaca luring, navigasi Kembali, pemulihan gulir, serta kelima tujuan utama
dengan layar pendek dan huruf besar.
Jalankan `./gradlew :app:connectedDebugAndroidTest --max-workers=1 --no-parallel`
hanya dengan perangkat uji tersambung. `:app:assembleDebugAndroidTest` bisa
memeriksa kompilasi APK uji tanpa ponsel.

Verifikasi Tahlil & Yasin pada 29 November 2026 mencakup APK debug dan
instrumentasi, APK rilis, serta lint debug dengan 0 galat dan 0 peringatan.
Di AVD API 24 dengan mode pesawat, 11 uji terarah lulus, termasuk dua uji
`UjiTahlilYasin` dan patokan isi seluruh surat serta juz.

Verifikasi migrasi 26 November 2026: compileDebugJavaWithJavac, assembleDebug,
assembleDebugAndroidTest, assembleRelease, bundleRelease dan lintDebug berhasil.
Setelah optimasi aset: lint 0 galat dan 0 peringatan. Dari 19 temuan lama,
18 diperbaiki; saran mengganti listenablefuture:1.0 dengan artefak kosong
9999.0 dikecualikan secara sempit di app/lint.xml. Versi 1.0 tetap dipakai.
UjiHisab: semua pemeriksaan lolos. Ketiga pustaka audio native ada untuk seluruh
empat ABI. Belum ada perangkat tersambung: uji instrumentasi baru dikompilasi;
tampilan Arab, pemulihan layar, GPS/kompas, alur izin dan alarm di layar kunci
masih perlu diperiksa pada perangkat.

Kesetaraan aset sebelum/sesudah pemangkasan juga diperiksa luring: 6.236 ayat,
114 surat dan 30 juz identik, termasuk urutan, teks Arab, terjemahan serta basmalah.
Patokan untuk pemeriksaan ulang pada perangkat tersimpan di
`app/src/androidTest/assets/patokan_quran.json`.

Pratinjau vektor dapat dirender tanpa emulator, memakai Java2D:
```powershell
java -Xmx256m -XX:ActiveProcessorCount=2 alat/RenderVektor.java app/src/main/res/drawable/arah.xml build/arah-vektor-220.png 220
```
Pemeriksa ini hanya mendukung elemen dan perintah jalur yang dipakai aset tersebut.
Pratinjau 220 px dan 1.600 px sudah diperiksa secara visual; pemeriksaan langsung
pada Android tetap diperlukan untuk rotasi sensor dan ikon bertema peluncur.

Dua pemeriksa angka berikut berjalan di luar Android:

**Hisab (jadwal salat, matahari, kiblat, weton)** berjalan di Kotlin
Multiplatform. Modul `:shared` dan `:app` memakai core library desugaring
agar `java.time` tersedia sejak Android API 24.
Dari root jalankan uji host dengan JDK 25 dan dependensi yang
sudah tersedia di tembolok Gradle.

```bash
./gradlew --offline --no-parallel --max-workers=1 '-Dorg.gradle.jvmargs=-Xmx1536m -XX:ActiveProcessorCount=2 -XX:+HeapDumpOnOutOfMemoryError -Dfile.encoding=UTF-8' :shared:testAndroidHostTest
```

Patokan revisi Java `7597a54` mencakup jadwal hingga detik, perubahan tanggal
WIB/WITA/WIT, ashar Hanafi, tinggi Bandung, lintang tinggi, arah terbit dan
terbenam, weton, deklinasi magnetik dan bayangan Jakarta setahun. Perintah ini
juga menguji adapter tanggal dan zona Android pada JVM. Lihat [panduan hisab](shared/AGENTS.md).

**Nada alarm** — `app/src/main/cpp/gelombang_t3.{h,cpp}` bebas Oboe/JNI/Android
dan bisa dikompilasi `g++ -std=c++17`. Cara merender dan angka patokannya ada
di `.claude/agents/build-verifier.md`.

Yang **tidak** bisa diperiksa tanpa ponsel: seluruh rantai alarm (alarm tepat
waktu, servis latar depan, layar penuh di atas layar kunci, tembus Jangan
Ganggu, pemasangan ulang sesudah boot), bunyi nada yang benar-benar keluar
dari pengeras suara, dan GPS.

## Struktur kode

Mesin hisab ada di `shared/src/commonMain/kotlin/com/quran/kiblat/salat/hisab/`.
Adapter `java.time` ada di `shared/src/androidMain`. Pohon berikut menggabungkan paket menurut tugasnya. Akar paket
Java ada di `app/src/main/java/com/quran/kiblat/salat/` dan akar paket Kotlin di
`app/src/main/kotlin/com/quran/kiblat/salat/`. Di Android Studio, pilih tampilan
**Project** lalu buka `app/src/main/kotlin` dan `app/src/androidTest/kotlin` untuk
memeriksa letak fisiknya. Gradle memakai akar baku AGP. Pada checkout ini,
periksa daftar berkas sumber Kotlin di log `:app:compileDebugKotlin --info`
dan `:app:compileDebugAndroidTestKotlin --info`.

```
AktivitasUtama.java      aktivitas ComponentActivity: memasang TampilanUtama Compose
│
├── hisab/               mesin Kotlin di modul :shared
│   ├── SolarPosition    port Kotlin algoritma SPA NREL (Reda & Andreas 2004)
│   ├── PrayTime         jadwal salat, turunan praytimes.org
│   ├── MasukanSpa       satu-satunya tempat masukan SPA dirakit
│   ├── ArahMatahari     jam dan azimut terbit/terbenam
│   ├── BayanganKiblat   saat bayangan jatuh di garis kiblat
│   ├── Geodesic         azimut kiblat, geodesi Karney di elipsoid WGS84
│   ├── MedanMagnetBumi  deklinasi magnet (koreksi kompas ke utara sejati)
│   └── Weton            hari + pasaran Jawa
│
├── jadwal/              jadwal salat + setelannya
│   ├── JadwalSalat      lima waktu, ihtiyati, cara Ashar; memanggil PrayTime.hitung
│   └── PengaturanAdzan  dialog "Pengaturan Adzan"
│
├── alarm/               rantai adzan
│   ├── PenjadwalAdzan   memasang satu-satunya alarm yang tertunda
│   ├── SiaranAlarm      dasar dua penerima alarm di bawah
│   ├── SiaranSepuluhMenitLalu → Servis10Menit   nada T3 / tarhim subuh
│   ├── SiaranNotifikasiAdzan  → ServisAdzan     adzan
│   ├── PembantuServis   bagian yang sama di kedua servis (pemutar, notifikasi)
│   ├── NadaT3           pembungkus JNI mesin nada di cpp/
│   ├── AktivitasDering  layar penuh saat alarm berbunyi
│   ├── SiaranMatikan    tombol "Matikan" dan notifikasi yang digeser
│   └── SiaranSehabisNyala  pasang ulang sesudah boot / izin / pembaruan aplikasi
│
├── izin/                Izin (satu-satunya penjawab "boleh atau tidak") + dialog Izin Aplikasi
├── lokasi/              Lokasi (baca, simpan, baca balik) + Alamat (batas wilayah luring)
├── umum/                Pref (berkas SharedPreferences) + Latar (utas latar bersama)
│
└── ui/
    ├── TampilanUtama.kt bilah Baca/Daftar/Salat & Arah/Tahlil & Yasin/Shalawat, NavHost dan izin awal
    ├── TemaQuran.kt     warna, tipografi dan ukuran bersama di :shared
    ├── ayat/            LayarAyat, LayarDaftar, SumberQuran (:shared), PosisiBaca (Android)
    ├── wirid/           LayarWirid untuk Tahlil, Yasin Fadlilah dan Shalawat di :shared
    └── kompas/          LayarKompas untuk kiblat/terbit/tenggelam,
                         PengendaliKompas (siklus hidup GPS/sensor), Kompas,
                         PeringatanKompas
```

Lainnya:

- `app/src/main/cpp/` — `libnada_t3.so`, pembangkit nada alarm 520 Hz (C++17 + Oboe).
- `shared/src/commonMain/composeResources/files/` — `daftar_surat.json` dan `Surat/<id>.json` (114 berkas).
  Setiap berkas surat menyimpan `data[]` berisi hanya `juz`, `ayah`, `arabic`, dan
  `translation`, diurutkan menurut `ayah`. ID surat berasal dari nama berkas; kolom
  API yang tidak dibaca tidak ikut APK. Data berasal dari [API Qur'an Kemenag](https://web-api.qurankemenag.net/quran-ayah?start=0&limit=6236).
- `shared/src/commonMain/composeResources/font/lpmq.ttf` — huruf mushaf LPMQ untuk teks Arab.

### Konvensi penamaan

Nama kelas, variabel, komentar, dan teks layar berbahasa Indonesia. Teks layar
sengaja ditulis langsung di tata letak/kode, bukan di `strings.xml`.

| awalan | artinya | contoh |
| --- | --- | --- |
| `Aktivitas*` | Activity | `AktivitasUtama`, `AktivitasDering` |
| `Layar*` | layar Compose | `LayarAyat`, `LayarKompas` |
| `Servis*` | Service | `ServisAdzan` |
| `Siaran*` | BroadcastReceiver | `SiaranMatikan` |
| `Pengaturan*` | dialog setelan | `PengaturanAdzan`, `PengaturanIzin` |

Pengecualian: `SolarPosition`, `PrayTime`, dan `Geodesic` memakai nama dan
istilah aslinya, karena masing-masing port dari rujukan berbahasa Inggris
(NREL SPA, praytimes.org, Karney) dan harus tetap mudah dicocokkan dengannya.

## Alur jadwal salat

```
Lokasi.terakhir() ──► JadwalSalat.hitung()
                          │  jadwalSetempat() → PrayTime.hitung(ihtiyati, faktor Ashar)
                          │  MasukanSpa.buat() → SolarPosition.SPAData
                          ▼
         7 slot, urutannya tetap (pakai konstanta JadwalSalat.SUBUH … ISYA):
         {subuh, terbit, dzuhur, ashar, terbenam, maghrib, isya}
            0      1       2       3       4         5        6
```

- Terbit, transit, dan terbenam dari SPA; subuh (−20°), ashar, dan isya (−18°)
  dari metode sudut waktu klasik. Maghrib tepat saat terbenam. Ini konvensi
  Kemenag RI.
- **Ihtiyati** (bawaan 2 menit, 0–10) ditambahkan ke kelima waktu salat, tetapi
  **tidak** ke terbit dan terbenam: keduanya patokan astronomis.
- Waktu dibulatkan ke detik terdekat. Layar arah kiblat, notifikasi dan pemicu
  adzan memakai hasil hitung dengan detik yang sama.
- Rujukan yang dicocokkan adalah **praytimes.org**. Kerendahan ufuk dihitung dari
  ketinggian, jadi ketinggian harus terhadap **permukaan laut (MSL)**, bukan
  elipsoid WGS84 — `Lokasi.simpan` yang menormalkannya.

## Rantai alarm

Hanya **satu** alarm yang tertunda pada satu waktu; setiap alarm yang berbunyi
memasang alarm berikutnya.

```
PenjadwalAdzan.cekJadwal()
  ├─ waktu aktif berikutnya: hari ini, kalau tidak ada besok
  ├─ masih > 10 menit → SiaranSepuluhMenitLalu → Servis10Menit  (nada T3, tarhim kalau subuh)
  └─ ≤ 10 menit       → SiaranNotifikasiAdzan  → ServisAdzan    (adzan)
                                 │
     setiap jalan keluar kedua servis berakhir di onDestroy, yang memanggil
     PenjadwalAdzan.segarkanJadwal() → cekJadwal() lagi
```

Rekaman di `res/raw` memakai Ogg Opus mono VBR. Saat mengode ulang WAV, campur
kanal kiri dan kanan dengan bobot sama (`pan=mono|c0=0.5*c0+0.5*c1`), lalu gunakan
`aresample=<Hz>:resampler=soxr:precision=28` (precision=28: mengatur ketepatan perhitungan
internal yang menawarkan rentang dinamis ~168 dB) dan filter volume sesuai tabel.
Opsi bersama adalah `-c:a libopus -application audio -vbr on -compression_level 10`.

| Sumber WAV | Aset Ogg di `res/raw` | Laju sampel masukan (Hz) | Opsi batas frekuensi | Target VBR | Filter volume |
| --- | --- | ---: | ---: | ---: | ---: |
| `adzanfull.wav` | `adzan_reguler_syech.ogg` | 24000 | `-cutoff 8000` | `-b:a 24k` | `volume=-1.0dB` |
| `adzansubuh.wav` | `adzan_subuh_syech.ogg` | 24000 | `-cutoff 8000` | `-b:a 24k` | `volume=-1.1dB` |
| `tarhim.wav` | `tarhim_khalil_hussary.ogg` | 12000 | `-cutoff 6000` | `-b:a 20k` | `volume=-1.9dB` |

Resampling tarhim ke 12 kHz membatasi isi frekuensi hingga sekitar 6 kHz.
Filter volume mengatur kenyaringan setinggi mungkin dengan penguatan tetap
dan puncak sejati setelah dekode paling tinggi −1 dBTP. Saat mengode ulang,
ukur `input_tp` pada Ogg dengan `loudnorm=print_format=json` dan pertahankan
tag judul, pembaca, dan tahun.

`MediaPlayer` memutarnya di aliran alarm. `MediaSession` dan `Notification.MediaStyle`
menyediakan kendali pemutaran di sistem. Nada T3 tetap dibangkitkan oleh Oboe.

Nada 10 menit (selain subuh) berbunyi **terus sampai dimatikan** lewat tombol di
layar penuh, tombol "Matikan" di notifikasi, atau notifikasi yang digeser.
Notifikasi pengingat memakai saluran dengan suara dan getaran bawaan nonaktif
agar keduanya tidak menimpa nada T3. Saat pemutakhiran, saluran baru mewarisi
tingkat kepentingan saluran lama. Saluran yang diblokir atau diatur ke tingkat
minimum tetap dipakai agar pilihan pengguna dihormati.

## Aturan yang jangan dilanggar

Setiap aturan di bawah pernah menjadi bug. Alasan lengkapnya ada di komentar
kode dan di `CLAUDE.md`.

1. **Ambil jadwal Android melalui `JadwalSalat.hitung()`.** Layar dan alarm
   meneruskan ihtiyati dan cara Ashar yang sama ke mesin bersama.
2. **Periksa `SolarPosition.rtsSah()` sesudah menghitung jadwal.** Di lintang
   tinggi SPA mengisi −99999 dan hasilnya jadi jam ngawur. `JadwalSalat.hitung()`
   dan `ArahMatahari.hitung()` sudah mengembalikan `null` untuk itu.
3. **Gunakan API Kotlin bersama di `commonMain`.** Tanggal berzona dan format
   nama hari Android diadaptasi di `androidMain`.
4. **Jangan "merapikan" `SolarPosition`.** Ia port setia dari rujukan NREL; tabel
   suku-sukunya yang besar adalah data.
5. **Jebakan satuan:** `SolarPosition.eot()` dalam **menit**, rumus `PrayTime`
   dalam **jam** — karena itu `posisiMatahari()` membagi 60. Hapus pembagi itu dan
   semua waktu meleset 60 kali lipat.
6. **Kedua servis bunyi tetap bertipe `mediaPlayback`.** Tipe `location` ada di
   servis GPS terpisah agar alarm tetap berbunyi bagi pengguna yang menolak izin lokasi.
7. **Build debug** (`com.quran.kiblat.salat.debug`) memakai penguatan 1% untuk nada T3,
   tarhim, dan adzan tanpa mengubah volume alarm perangkat. Notifikasi alarm
   debug tidak membunyikan suara sistem. Build rilis memakai penguatan 100%.
   Saat pengingat rilis diputar, volume alarm dinaikkan sesudah
   `startForeground` dan dikembalikan sebelum servis turun dari latar depan
   (aturan audio latar Android 17). Karena itu nada dimatikan lewat
   `Servis10Menit.matikan()`, bukan `stopService`.
8. **Pasang alarm sebelum mencari alamat.** `Alamat` mencari nama secara asinkron
   saat koordinat tersimpan berubah, termasuk untuk perpindahan di bawah 1 km.
   Penerima hanya membaca alamat luring tersimpan saat alarm berbunyi. Titik di luar
   cakupan memakai teks “Dimanapun Anda berada”.
9. **Kedua penerima alarm tetap dua kelas.** Kode permintaan `PendingIntent`-nya
   sama, hanya komponennya yang membedakan, dan `cekJadwal` memasang yang satu
   sambil mencabut yang lain.
10. **Pengecualian baterai opsional.** Sakelar di Izin Aplikasi menampilkan
    status pengecualian Android dan membuka setelan optimasi baterai untuk
    menambah atau mencabutnya. Status dibaca ulang saat kembali ke aplikasi.
    `setAlarmClock` tetap menangani Doze standar. Lihat
    [panduan Play Store](play-store/permissions.md#6-izin-tanpa-formulir).
11. **Pengingat dan adzan memasang alarm berikutnya dari lokasi terakhir dulu.**
    Bila lokasi latar dan izin lokasi tepat aktif, keduanya memulai
    `ServisLokasiAdzan` untuk mencari satu fix GPS hingga 60 detik per percobaan.
    Pencarian bisa dihentikan dari notifikasinya. Fix dari pengingat menyesuaikan
    waktu adzan, sedangkan fix dari adzan menyesuaikan pengingat salat berikutnya.
    Pencarian alamat luring berjalan di utas latar. Pengingat dan adzan yang
    sudah berbunyi untuk salat dan tanggal yang sama tidak diulang saat jadwal bergeser.
12. **C++: `-ffast-math` jangan dinyalakan**, dan bangun untuk **keempat ABI**
    (armeabi-v7a yang 32-bit menangkap salah tipe `size_t`/`int64_t`).
13. **Alarm berbunyi ke nama kelas.** Mengganti nama atau memindahkan kelas
    `Siaran*` membuat alarm yang sudah terpasang di ponsel pengguna menuju
    komponen yang tidak ada. `SiaranSehabisNyala` memasang ulang lewat
    `MY_PACKAGE_REPLACED` sesudah aplikasi diperbarui, jadi pastikan aksi itu
    tetap terdaftar.

## Setelan tersimpan

Satu berkas SharedPreferences, `Pref.dari(context)` (nama berkasnya `"pref"`,
jangan diganti). Setiap kunci hanya dibaca dan ditulis kelas pemiliknya:

| kunci | pemilik | isi |
| --- | --- | --- |
| `latitude`, `longitude`, `altitude`, `accuracy` | `lokasi.Lokasi` | lokasi terakhir; ketinggian MSL |
| `alamat_luring` | `lokasi.Alamat` | alamat terakhir dari data BIG atau teks bawaan |
| `adzan_subuh` … `adzan_isya` | `jadwal.JadwalSalat` | waktu yang dibunyikan, bawaan semua hidup |
| `ihtiyati` | `jadwal.JadwalSalat` | 0–10 menit, bawaan 2 |
| `bayangan_ashar` | `jadwal.JadwalSalat` | 1 = jumhur (bawaan), 2 = Hanafi |
| `lokasi_latar`, `sudah_tanya_izin` | `izin.Izin` | sakelar lokasi latar; penjelasan izin sudah tampil |
| `pengingat_*`, `bunyi_adzan_*` | `alarm.PenjadwalAdzan` | tanggal terakhir pengingat dan adzan berbunyi untuk masing-masing salat |
| `sudah_baca_kompas` | `ui.kompas.PeringatanKompas` | spanduk kompas sudah dibaca |
| `mode`, `suratke`, `juzke`, `judul`, `bindingAdapterPosition` | `ui.ayat.PosisiBaca` | posisi baca terakhir |

## Izin

`izin.Izin` satu-satunya tempat yang memeriksa izin; dialog "Izin Aplikasi"
(`izin.PengaturanIzin`) menampilkan semuanya beserta akibatnya kalau ditolak.

| izin | kalau ditolak |
| --- | --- |
| Alarm & pengingat (`SCHEDULE_EXACT_ALARM`) | tidak ada adzan sama sekali — satu-satunya yang wajib |
| Notifikasi | adzan tetap berbunyi; nada 10 menit dibatasi 3 menit karena tidak ada tombol Matikan |
| Layar penuh | muncul sebagai notifikasi biasa |
| Lokasi saat dipakai | dipakai lokasi tersimpan, atau titik tengah Indonesia |
| Lokasi latar (pilihan, mati bawaan) | jadwal memakai lokasi saat aplikasi terakhir dibuka |

## Ukuran rilis

Pengukuran 26 November 2026: optimasi aset menurunkan `app-release.aab`
dari 10.802.765 menjadi **9.684.589 byte** (10,30 menjadi **9,24 MiB**).
Penghematan arsip sebesar 1.118.176 byte, sekitar **10,4%**.

Patokan sebelum migrasi Compose adalah 9.794.459 byte; hasil akhir sesudah
migrasi dan optimasi aset juga sedikit lebih kecil dari patokan itu.
Ukuran berikut adalah isi ZIP terkompresi, bukan ukuran APK yang diterima
satu perangkat:

| Bagian | Sebelum optimasi aset (byte) | Sesudah optimasi aset (byte) |
| --- | ---: | ---: |
| Rekaman Opus (3 berkas) | 2.219.322 | 2.219.322 |
| Pustaka native, seluruh 4 ABI | 2.383.074 | 2.383.075 |
| Aset JSON Qur'an | 1.382.806 | 817.330 |
| Mawar angin (WebP → vektor) | 612.873 | 42.268 |
| DEX | 1.270.589 | 1.270.589 |
| Seluruh isi base/ | 8.292.433 | 7.167.024 |
| Metadata dan entri di luar base/ | 2.471.462 | 2.474.123 |

Isi base/ turun sekitar 1,07 MiB. Aset uji serta patokan SHA-256 berada
di APK instrumentasi tersendiri dan tidak ikut AAB rilis. Ukur APK khusus
perangkat untuk menyimpulkan perubahan ukuran unduhan.

Optimasi aset yang diterapkan sesudah migrasi:

- Seluruh 114 berkas Qur'an hanya menyimpan `juz`, `ayah`, `arabic` dan
  `translation`. Metadata API, `kitabah`, daftar kata dan objek surat berulang
  dibuang. Semua isi pembaca surat/juz dibandingkan dengan patokan sebelum edit.
- `arah.webp` (612.956 byte sumber) diganti `res/drawable/arah.xml`.
  Mawar angin 32 arah, 360 garis derajat, penomoran dan pecahan sudut digambar
  ulang sebagai jalur. Huruf juga berupa jalur sehingga tidak bergantung font
  sistem. Geometri digambar ulang, bukan hasil penelusuran piksel yang identik.
- Ikon percobaan yang tidak dipakai dibuang, ikon monokrom buku terbuka
  ditambahkan untuk peluncur bertema, dan dua bitmap arah dipindah ke drawable-nodpi.

`libc++_shared.so`, Oboe, mesin nada, rekaman dan keempat ABI dipertahankan.
Pemisahan ABI dikerjakan Google Play sesuai perangkat pengguna.

Play mengirim APK sesuai konfigurasi perangkat. Menghapus ABI hanya untuk
mengecilkan arsip AAB tidak menghemat unduhan perangkat yang memang menerima
ABI lain. Metadata pemetaan R8 (sekitar 1,18 MiB terkompresi pada patokan)
tidak dipasang di perangkat dan sebaiknya dipertahankan untuk diagnosis.
Gunakan Play Console atau bundletool untuk membandingkan unduhan perangkat.
Rujukan: [pengurangan ukuran aplikasi](https://developer.android.com/topic/performance/reduce-apk-size).

## Rilis ke Google Play

Aplikasi terbit **tanpa iklan** dan **dengan** izin lokasi latar belakang (keputusan 14 Nov 2026).

- `RELEASE-CHECKLIST.md` — langkah pemilik dari awal sampai terbit, termasuk keputusan yang
  masih terbuka (sumber konten, lokasi latar, deklarasi status pedagang di akun).
- `play-store/permissions.md` — setiap izin, formulir Play Console yang dipicunya, dan teks
  bahasa Inggris yang ditempel. Empat formulir: lokasi latar, lokasi presisi (wajib 27 Jan 2027
  untuk `targetSdk 37`), servis latar depan (`mediaPlayback` dan `location`), layar penuh.
- `play-store/` lainnya — listing (`listing-id.md`, cek panjang dengan `cek_listing.py`),
  `data-safety.md`, `content-rating.md`, `declarations.md`, ikon, grafik fitur
  (`skrip/buat_grafis.py` menggambar ulang keduanya), tangkapan layar, dan dua video deklarasi.
- Kunci rilis dibaca dari `mobile.release.*` di `~/.gradle/gradle.properties`, tidak pernah dari
  repo ini.
- APK debug mempertahankan simbol pustaka native. AAB rilis membawa pemetaan R8 untuk
  menelusuri galat Java. Simbol native untuk galat rilis perlu disimpan dari build rilis
  yang sama jika dibutuhkan.
- Teks tentang lokasi di listing, halaman privasi, Data safety, dan tiga dialog di aplikasi harus
  selalu sama isinya. Mengubah satu berarti mengubah semuanya.

## Memperbarui aset batas wilayah

Sumbernya adalah [layer desa/kelurahan BIG edisi Juni 2026](https://geoservices.big.go.id/rbi/rest/services/BATASWILAYAH/BATAS_DESAKEL_AR/MapServer/0).
Ambil JSON dari operasi `query` dalam halaman 1.000 fitur, dengan
`where=1=1`, `outFields=OBJECTID,WADMKD,WADMKC,KDEPUM`, `orderByFields=OBJECTID`,
`outSR=4326`, `returnZ=false`, `maxAllowableOffset=0.000225`, `geometryPrecision=5`
dan `f=json`. Gunakan `resultOffset` 0, 1000, dan seterusnya. Simpan halaman sebagai
`00000.json`, `01000.json`, dan seterusnya di satu direktori, lalu jalankan:

```sh
python3 alat/KemasWilayah.py DIREKTORI_JSON app/src/main/assets/wilayah_202606.sqlite
```

Aset hanya menyimpan nama, geometri yang dikodekan sebagai selisih koordinat, dan
indeks sel. Poligon edisi ini mencakup 83.529 kode desa/kelurahan. Batas bersifat
perkiraan untuk label notifikasi. Saat edisi berubah, perbarui nama aset di
`Alamat` agar pemasangan lama menyalin data baru.

## Rencana (todo)

1. menu juz, satu ruqu
2. terjemahan quran yg bisa diexpand
3. ukuran ruku diperbesar, U+08D6
4. background gambar kompas di fragment terbit/tenggelam, bisa dibikin bundar?
5. Tombol icon speaker untuk hilang suara?
6. Penjelasan waktu matahari tergelincir/40/tenggelam/-18/-20 di setContentText?