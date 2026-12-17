# Hisab lintas platform

Mesin produksi berada di `src/commonMain/kotlin/com/quran/kiblat/salat/hisab/`.
Gunakan Kotlin bersama untuk perhitungan. `src/androidMain` mengadaptasi
`java.time`, tanggal dan zona pemanggil, serta nama hari untuk layar Android.

## Kontrak perhitungan

- `MasukanSpa.buat` merakit masukan SPA. Pertahankan delta T, tekanan 1000 mbar,
  suhu 27,7 °C, refraksi 0,5667° dan elevasi dalam meter MSL. `Lokasi.simpan`
  menormalkan tinggi sebelum menyimpan lokasi.
- Pertahankan tabel `SUKU2_*` dan urutan operasi SPA NREL di `SolarPosition`.
  Terbit, transit dan terbenam berasal dari SPA. Subuh (−20°), ashar dan isya
  (−18°) memakai sudut jam PrayTimes. Maghrib memakai saat terbenam.
- `PrayTime.hitung` menghasilkan detik sejak tengah malam pada tanggal setempat.
  Urutan slotnya subuh, terbit, dzuhur, ashar, terbenam, maghrib, isya.
  Layar dan alarm Android memakai `JadwalSalat.hitung` untuk koordinat, tinggi
  MSL, ihtiyati dan faktor ashar yang sama. Ihtiyati berlaku pada lima waktu
  salat. Faktor ashar bawaan 1 (jumhur), pilihan Hanafi 2.
- Tambatkan hari Julian sudut jam ke 0h UT tanggal setempat dikurangi bujur/15
  jam. Perata waktu dari `SolarPosition.eot` dalam menit, sehingga
  `PrayTime.posisiMatahari` membaginya dengan 60. Kerendahan ufuk tetap
  `0.0347 * sqrt(h)`.
- Periksa `SolarPosition.rtsSah` sesudah menghitung terbit/transit/terbenam.
  Nilai −99999 di lintang tinggi menghasilkan jadwal dan arah matahari kosong.
- `BayanganKiblat` mencari azimut kiblat dan kebalikannya. Pindai per menit,
  tolak lompatan ±180°, persempit sampai satu detik dan pertahankan rentang
  tinggi 5°–75°. `cariBerikutnya` juga memeriksa hari terakhir batas pencarian.
  Konversi detik epoch ke jam setempat memakai aturan zona pada saat tersebut.
  Layar tetap memakai `Latar.kerjakan` dengan kunci tanggal dan lokasi sekitar 100 m.

## Uji luring

Dari root dengan JDK 25 dan dependensi di tembolok Gradle:

```bash
./gradlew --offline --no-parallel --max-workers=1 '-Dorg.gradle.jvmargs=-Xmx1536m -XX:ActiveProcessorCount=2 -XX:+HeapDumpOnOutOfMemoryError -Dfile.encoding=UTF-8' :shared:testAndroidHostTest
```

Tugas ini menjalankan `UjiWeton`, `UjiArah`, `UjiJadwal` di `commonTest`
dan `UjiHisab` di `androidHostTest`. Patokan Java berasal dari revisi
`7597a54`. Pertahankan masukan dan toleransinya. Jakarta 2026 memiliki 299
hari bayangan dengan galat azimut maksimum 0,006°. Saat 27 Mei ialah 16:18:16
WIB dan tinggi sekitar 18,7°. Pencarian sejak 28 September menemukan
26 Oktober 10:40:02. Tambahkan patokan dari revisi acuan untuk kasus baru.
