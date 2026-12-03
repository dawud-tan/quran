package com.quran.kiblat.salat.lokasi;

import java.io.ByteArrayInputStream;

final class BatasWilayah {

    private BatasWilayah() {
    }

    static boolean memuat(byte[] batas, double x, double y) {
        ByteArrayInputStream masuk = new ByteArrayInputStream(batas);
        boolean diDalam = false;
        int jumlahCincin = bacaVarint(masuk);
        for (int cincin = 0; cincin < jumlahCincin; cincin++) {
            int jumlahTitik = bacaVarint(masuk);
            int awalX = bacaDelta(masuk);
            int awalY = bacaDelta(masuk);
            int dariX = awalX;
            int dariY = awalY;
            for (int i = 1; i <= jumlahTitik; i++) {
                int keX = i == jumlahTitik ? awalX : dariX + bacaDelta(masuk);
                int keY = i == jumlahTitik ? awalY : dariY + bacaDelta(masuk);
                double silang = (x - dariX) * (keY - dariY) - (y - dariY) * (keX - dariX);
                if (silang == 0 && x >= Math.min(dariX, keX) && x <= Math.max(dariX, keX)
                        && y >= Math.min(dariY, keY) && y <= Math.max(dariY, keY)) {
                    return true;
                }
                if ((dariY > y) != (keY > y) && (silang < 0) == (keY > dariY)) {
                    diDalam = !diDalam;
                }
                dariX = keX;
                dariY = keY;
            }
        }
        return diDalam;
    }

    private static int bacaDelta(ByteArrayInputStream masuk) {
        int nilai = bacaVarint(masuk);
        return (nilai >>> 1) ^ -(nilai & 1);
    }

    private static int bacaVarint(ByteArrayInputStream masuk) {
        int nilai = 0;
        for (int geser = 0; geser < 35; geser += 7) {
            int data = masuk.read();
            if (data < 0) {
                break;
            }
            nilai |= (data & 127) << geser;
            if (data < 128) {
                return nilai;
            }
        }
        throw new IllegalArgumentException("Batas wilayah tidak lengkap");
    }
}