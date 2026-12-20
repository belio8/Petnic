package model;

/**
 * Tahapan sebuah kunjungan:
 * TERDAFTAR (baru dibuat) -> MENUNGGU (ada di antrean) -> DIPERIKSA (sedang ditangani dokter) -> SELESAI.
 * Di program ini pendaftaran langsung berstatus MENUNGGU karena tidak ada check-in.
 */
public enum StatusKunjungan {
    TERDAFTAR, MENUNGGU, DIPERIKSA, SELESAI
}
