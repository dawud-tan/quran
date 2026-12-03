#!/usr/bin/env python3
"""Kemas poligon BIG dan indeks sel menjadi basis data baca-saja untuk Android."""

import argparse
import json
import sqlite3
from contextlib import closing
from pathlib import Path
from tempfile import TemporaryDirectory

SKALA = 100_000
LEBAR_SEL = SKALA // 10


def tulis_varint(hasil, nilai):
    while nilai >= 128:
        hasil.append((nilai & 127) | 128)
        nilai >>= 7
    hasil.append(nilai)


def kemas_batas(cincin):
    hasil = bytearray()
    tulis_varint(hasil, len(cincin))
    for ring in cincin:
        tulis_varint(hasil, len(ring))
        lama_x = lama_y = 0
        for x, y in ring:
            dx, dy = x - lama_x, y - lama_y
            tulis_varint(hasil, (dx << 1) ^ (dx >> 31))
            tulis_varint(hasil, (dy << 1) ^ (dy >> 31))
            lama_x, lama_y = x, y
    return hasil


def kemas(sumber, tujuan):
    halaman = sorted(sumber.glob("[0-9][0-9][0-9][0-9][0-9].json"))
    if not halaman:
        raise ValueError("Halaman JSON BIG tidak ditemukan")

    wilayah = []
    kode_desa = set()
    for berkas in halaman:
        for fitur in json.loads(berkas.read_bytes())["features"]:
            atribut = fitur["attributes"]
            kode = str(atribut["KDEPUM"]).replace(".", "")
            if len(kode) != 10 or not kode.isdigit():
                continue
            desa = atribut["WADMKD"]
            kecamatan = atribut["WADMKC"]
            if not desa or not kecamatan:
                raise ValueError(f"Nama wilayah kosong untuk {kode}")
            cincin = []
            for ring in fitur["geometry"]["rings"]:
                titik = [(round(x * SKALA), round(y * SKALA)) for x, y in ring]
                if titik and titik[0] == titik[-1]:
                    titik.pop()
                if len(set(titik)) >= 3:
                    cincin.append(titik)
            if not cincin:
                raise ValueError(f"Geometri kosong untuk {kode}")
            kode_desa.add(kode)
            kiri = min(x for ring in cincin for x, _ in ring) // LEBAR_SEL
            kanan = max(x for ring in cincin for x, _ in ring) // LEBAR_SEL
            bawah = min(y for ring in cincin for _, y in ring) // LEBAR_SEL
            atas = max(y for ring in cincin for _, y in ring) // LEBAR_SEL
            wilayah.append((kiri, bawah, kanan, atas, atribut["OBJECTID"], desa, kecamatan, kemas_batas(cincin)))

    # Jumlah ini juga mencegah pengemasan aset dari unduhan nasional yang belum selesai.
    if len(kode_desa) != 83_529 or len(wilayah) != 83_536:
        raise ValueError(f"Edisi Juni 2026: {len(kode_desa)} kode, {len(wilayah)} fitur")
    wilayah.sort()
    with TemporaryDirectory(dir=tujuan.parent) as direktori:
        sementara = Path(direktori) / tujuan.name
        with closing(sqlite3.connect(sementara)) as db:
            db.executescript("""
                PRAGMA cache_size = -8192;
                CREATE TABLE kecamatan (id INTEGER PRIMARY KEY, nama TEXT NOT NULL);
                CREATE TABLE desa (id INTEGER PRIMARY KEY, nama TEXT NOT NULL, kec INTEGER NOT NULL, batas BLOB NOT NULL);
                CREATE TABLE sel (posisi INTEGER, desa INTEGER, PRIMARY KEY(posisi, desa)) WITHOUT ROWID;
            """)
            kecamatan = {nama: i for i, nama in enumerate(sorted({w[6] for w in wilayah}), start=1)}
            db.executemany("INSERT INTO kecamatan VALUES (?, ?)", ((i, nama) for nama, i in kecamatan.items()))
            for i, (kiri, bawah, kanan, atas, _, desa, nama_kec, batas) in enumerate(wilayah, start=1):
                db.execute("INSERT INTO desa VALUES (?, ?, ?, ?)", (i, desa, kecamatan[nama_kec], batas))
                db.executemany("INSERT INTO sel VALUES (?, ?)",
                               ((x * 4096 + y, i) for x in range(kiri, kanan + 1) for y in range(bawah, atas + 1)))
            db.commit()
            db.execute("VACUUM")
            if db.execute("PRAGMA quick_check").fetchone() != ("ok",):
                raise ValueError("Basis data batas wilayah rusak")
        sementara.replace(tujuan)
    print(f"{len(kode_desa):,} desa/kelurahan, {tujuan.stat().st_size:,} byte")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("sumber", type=Path, help="Direktori halaman JSON bernama 00000.json, 01000.json, dst.")
    parser.add_argument("tujuan", type=Path)
    arg = parser.parse_args()
    kemas(arg.sumber, arg.tujuan)
