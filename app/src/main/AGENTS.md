# Android application code and resources

Akar paket Java ada di `java/com/quran/kiblat/salat/` dan akar paket Kotlin di `kotlin/com/quran/kiblat/salat/`. Jalur berkas berikut relatif terhadap akar paket bahasanya. `AktivitasUtama` memasang `ui/TampilanUtama.kt`, pemilik bilah Baca, Daftar, Salat & Arah, Tahlil & Yasin dan Shalawat, menu, dan Navigation Compose. Mesin hisab ada di `:shared/commonMain`. Paket `jadwal` meneruskan setelan waktu salat ke mesin bersama. `alarm` owns scheduling and playback. `izin` owns permission decisions and settings routes. `lokasi` owns cached location and place names. `umum` provides preferences and the process-wide executor/handler in `Latar`. Pembaca Compose, daftar bacaan, model dan parser ada di paket `ui` pada `shared/src/commonMain/kotlin`. Aset bacaan dan fon ada di `shared/src/commonMain/composeResources/`. Ketiga layar arah memakai `ui/kompas/LayarKompas.kt` dan `PengendaliKompas.java`.

## Preferences and schedule settings

Use `Pref.dari(context)` and preserve the file name `pref` for existing installs. Each key is read and written only by its owner, as listed in `umum/Pref.java`.

| Owner | Keys and behavior |
| --- | --- |
| `Lokasi` | `latitude`, `longitude`, `altitude`, `accuracy` are strings. Store altitude above mean sea level via `LocationCompat`. Keep the previous altitude if a fix has none. Zero changes highland prayer times by several minutes. |
| `Alamat` | `alamat_luring` menyimpan nama tempat atau teks bawaan dari pencarian batas wilayah BIG. |
| `JadwalSalat` | `adzan_subuh` through `adzan_isya` default to enabled. `ihtiyati` is 0–10 minutes, default 2. `bayangan_ashar` is 1 by default or 2 for Hanafi. |
| `Izin` | Read `lokasi_latar` through `lokasiLatarAktif`. Without a saved choice, Android 7–9 defaults to off and Android 10+ follows the existing background permission grant. `sudah_tanya_izin` records the one-time permission explanation. |
| `PeringatanKompas` | `sudah_baca_kompas` tracks the shared first-run compass explanation. |
| `PosisiBaca` | `mode`, `suratke`, `juzke`, `judul` and `bindingAdapterPosition` store reading position. |

- Use `JadwalSalat.adzanAktif`, `ihtiyati`, `bayanganAshar`, `simpanSetelan`, `jumlahAdzan`, `namaAdzan` and `indeksAdzan` for prayer settings. `PengaturanAdzan` calls `cekJadwal` on save. `LayarKompas` membaca ulang setelan setelah dialog disimpan dan saat kembali ke layar.
- `PengaturanAdzan` builds its checkboxes from `JadwalSalat.namaAdzan()`. For a new prayer slot, examine `NAMA_ADZAN`, `INDEKS_ADZAN`, and pengulangan baris jadwal di `LayarKompas`. The Claude tone section also says a sixth prayer only requires editing native `POLA`/`FREKUENSI`, which conflicts with this settings/layout guidance. Confirm the intended schedule and tone scope before changing the prayer count.

## UI and compass

- `TampilanUtama` memakai NavHost Compose dengan satu pembaca `ayat/{surat}/{juz}/{posisi}` di dasar tumpukan. Tujuan `daftar` menampilkan 114 surat dari files/daftar_surat.json dan 30 juz. Pemilihan baris mengganti pembaca dan mengingat tab serta gulir indeks. Simpan mode dan posisi penanda bersama hanya saat pengguna memilih “Tandai terakhir dibaca”.
- Tujuan `salat` menampilkan tiga layar arah dan dua dialog, Pengaturan Adzan serta Ketepatan Kompas. Sensor dan GPS milik layar arah aktif pada detail. Back dan Up mengembalikan detail ke Salat & Arah, lalu pembaca pulih beserta gulirnya. Dialog kembali ke pemanggil. Menu aplikasi hanya memuat Izin Aplikasi, yang juga dibuka lewat Atur pada snackbar alarm.
- Pembaca memakai 114 berkas files/Surat/ dan font/lpmq.ttf. SelectionContainer teks Arab harus memakai bobot dalam Row agar tidak menutupi tombol menu terjemahan. Pertahankan penomoran Arab, basmalah sisipan dan kunci bookmark lama.
- Tahlil & Yasin membuka dua bacaan luring di `ui/wirid/LayarWirid.kt`. Sisipan Yasin Fadlilah dikelompokkan menurut nomor ayat pendahulu dalam `files/yasin_fadlilah.json`. Jaga warna opak #767676 untuk semua teks sisipan dan latar putih atau hitam untuk kontras. Gunakan `UjiTahlilYasin` saat teks, letak sisipan atau navigasi berubah. Rujukan edisi ada di README.
- Tujuan `shalawat` membuka Munjiyat lalu Nariyah. Aset Arab berupa larik JSON seperti Tahlil dan dibaca oleh `LayarBacaanWirid`. Gunakan `UjiShalawat` untuk memeriksa daftar, pembaca, pemulihan gulir dan label kelima tujuan utama pada layar pendek.
- LayarKompas dipakai bersama oleh kiblat, terbit dan tenggelam. PengendaliKompas mengurus GPS, lokasi tersimpan, deklinasi sekali per lokasi, dan peringatan akurasi. Mulai sensor/GPS pada ON_RESUME dan hentikan pada ON_PAUSE serta disposal; gunakan Kompas untuk kompensasi kemiringan.
- PengendaliKompas menyimpan lokasi di luar PenjadwalAdzan.segarkanJadwal. Pertahankan cekJadwal bila fix bergeser lebih dari 1 km dari lokasi alarm terpasang.
- Ketiga layar arah harus bisa digulir seluruhnya pada layar pendek. Pertahankan Column.verticalScroll, tinggi jarum 220 dp dan tinggi konten yang tidak memakai bobot di dalam area gulir. Jadwal dan arah diperbarui saat lokasi berubah, resume, setelan disimpan, dan tanggal berganti.
- Di Arah Kiblat, simpan tanggal pilihan sebagai hari absolut di state layar. Pilihan kosong mengikuti hari ini. Teruskan tanggal pilihan hanya ke `JadwalSalat.hitung` bersama koordinat, zona waktu dan setelan yang sama. Sensor, GPS, bayangan dan alarm memakai alur hari berjalan. Tanggal kamariah perkiraan memakai kalender sipil tabular Android ICU. Lihat metode dan contoh penetapan resmi di [README](../../../README.md).
- The Indonesian compass explanation compares the Karney/WGS84 bearing (a few metres of GPS error moves it about 0.00001°) to the magnetometer's typical 5–15° error. Preserve the estimate of about 138 km at the Kaaba per degree. The qibla screen shows the first-run spanduk Compose dalam LayarKompas. Baris Ketepatan Kompas di Salat & Arah membuka penjelasan kiblat yang sama. Opening or dismissing the banner sets the shared preference. Keep the banner as the first-run surface. Low/unreliable accuracy triggers the warning once per visit with an extra opening line. The sunrise/sunset screen uses that trigger with `kiblat = false` and explains SPA accuracy in place of the Kaaba estimate.

## Permissions and location

Use `Izin` for all permission checks and settings routes. `PengaturanIzin` shows state, consequences, fallback and the relevant action in “Izin Aplikasi”. `AktivitasUtama.mulai()` explains missing permissions once. Later reminders are limited to the Snackbar when adzan is enabled and exact alarms are denied. The settings screen also explains unused-app hibernation (Android 12+ resets permissions and stops alarms, and a ringing adzan does not count as app usage).

| Permission | Flow | Fallback |
| --- | --- | --- |
| `SCHEDULE_EXACT_ALARM` | Settings only. Also gates the Android 17 alarm audio waiver. | No scheduling. |
| `POST_NOTIFICATIONS` | Asked once. | Adzan still plays. The non-subuh reminder is capped at three minutes without visible stop controls. |
| `USE_FULL_SCREEN_INTENT` | Settings only, subject to Play's alarm-app grant rules. | Heads-up notification. |
| Battery optimization exemption | The switch in Izin Aplikasi reflects Android's current exemption status and opens the system battery optimization list in either state. | Keep the exact alarm schedule. Use App info when the system screen is unavailable. |
| Fine/coarse location | Asked once. | Use the last saved fix or the centre of Indonesia. |
| `ACCESS_BACKGROUND_LOCATION` | Opt-in switch, off for new installs, with prominent disclosure. | Use the location from the last time the app was opened. |

- `setAlarmClock` continues to handle ordinary Doze. Keep the optional battery exception out of first-run prompts and use the system settings flow described in `play-store/permissions.md`.
- Read through `Lokasi.terkini(context, dariLatar)` or `Lokasi.perbarui` (which saves and reads back). Pass `true` from services and receivers, where background access is needed, and `false` from screens. Keep background reads on `getLastKnownLocation`. Use `PrayTime.hitung` in the shared host tests to measure how much position affects the schedule before proposing an active fix.
- `Izin.lokasiLatarTersedia` checks the manifest and hides the switch if background location is absent. Keeping the permission is the current release decision. Keep the first-run explanation and `PengaturanIzin` disclosures synchronized with the Play materials when changing location behavior.

## Nama wilayah luring

Pasang alarm segera, lalu cari nama desa atau kelurahan dan kecamatan lewat `Alamat.perbarui`. Pakai `Latar.jalankan` untuk membaca aset BIG dan memperbarui tembolok. Penerima alarm membaca hasil yang sudah tersimpan. Perubahan nama tempat tidak boleh memasang ulang alarm.

Untuk memperbarui aset, ikuti petunjuk sumber dan pengemasan batas wilayah di README.
