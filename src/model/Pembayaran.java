package model;

import java.sql.SQLException;
import java.util.Date;

import dao.PembayaranDAO;

/** Tagihan dari satu pemeriksaan. Dibuat saat dokter menyelesaikan layanan, dilunasi oleh owner. */
public class Pembayaran {
    private int idPembayaran;
    private Pemeriksaan pemeriksaan;
    private double totalBiaya;
    private String metodeBayar;
    private Date tanggalBayar;
    private boolean statusLunas;

    public Pembayaran(Pemeriksaan pemeriksaan) {
        this.pemeriksaan = pemeriksaan;
    }

    /** Menghitung total tagihan dari pemeriksaannya, menyimpannya di objek ini, dan mengembalikannya. */
    public double hitungTagihan() {
        totalBiaya = pemeriksaan.hitungTotalBiaya();
        return totalBiaya;
    }

    /**
     * Melunasi tagihan. Metode bayar harus sudah diisi (setMetodeBayar) sebelum dipanggil.
     * Hasil false = sudah lunas atau metode bayar belum dipilih.
     */
    public boolean prosesBayar() throws SQLException {
        if (statusLunas || metodeBayar == null || metodeBayar.trim().isEmpty()) return false;
        statusLunas = true;
        tanggalBayar = new Date();
        try {
            return new PembayaranDAO().ubah(this);
        } catch (SQLException e) {
            statusLunas = false;      // batal kalau gagal menyimpan
            tanggalBayar = null;
            throw e;
        }
    }

    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int id) { this.idPembayaran = id; }
    public Pemeriksaan getPemeriksaan() { return pemeriksaan; }
    public double getTotalBiaya() { return totalBiaya; }
    public void setTotalBiaya(double totalBiaya) { this.totalBiaya = totalBiaya; }
    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }
    public Date getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(Date tanggalBayar) { this.tanggalBayar = tanggalBayar; }
    public boolean isStatusLunas() { return statusLunas; }
    public void setStatusLunas(boolean statusLunas) { this.statusLunas = statusLunas; }
}
