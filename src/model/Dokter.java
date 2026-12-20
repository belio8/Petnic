package model;

import java.sql.SQLException;
import java.util.List;

import dao.PemeriksaanDAO;

/** Dokter memeriksa hewan: memanggil pasien, mengisi rekam medis, memilih obat, lalu menyelesaikan layanan. */
public class Dokter extends User {
    private final PemeriksaanDAO pemeriksaanDAO = new PemeriksaanDAO();

    public Dokter(int idUser, String username, String password, String nama, String noTelepon) {
        super(idUser, username, password, nama, noTelepon, "DOKTER");
    }

    /** Antrean hari ini yang belum selesai (urut: darurat, sedang, biasa, lalu nomor antrean). */
    public List<Pemeriksaan> lihatAntrean() throws SQLException {
        return pemeriksaanDAO.ambilAntrean();
    }

    /** Memanggil pasien: statusnya berubah menjadi DIPERIKSA. */
    public void panggilPasien(Pemeriksaan p) throws SQLException {
        p.ubahStatus(StatusKunjungan.DIPERIKSA);
        pemeriksaanDAO.ubah(p);
    }

    /** Membuat lembar rekam medis kosong untuk pasien yang sedang diperiksa. */
    public RekamMedis inputPemeriksaan(Pemeriksaan p) {
        RekamMedis rm = new RekamMedis(this, p.getIdPemeriksaan());
        p.setRekamMedis(rm);
        return rm;
    }

    /** Menambahkan satu obat ke resep. */
    public void pilihObat(RekamMedis r, Obat o, int jumlah) {
        r.tambahResep(o, jumlah);
    }

    public void simpanRekamMedis(RekamMedis r) throws SQLException {
        pemeriksaanDAO.simpanRekamMedis(r);
    }

    /**
     * Menyelesaikan layanan: status jadi SELESAI dan tagihan dibuat
     * (total = biaya hewan + perawatan + obat). Keduanya disimpan dalam satu transaksi.
     */
    public void selesaikanLayanan(Pemeriksaan p) throws SQLException {
        Pembayaran tagihan = new Pembayaran(p);
        tagihan.hitungTagihan();
        pemeriksaanDAO.selesaikanLayanan(p, tagihan);
        p.ubahStatus(StatusKunjungan.SELESAI);
    }

    @Override
    public String getInfo() {
        return "Dokter: " + nama;
    }
}
