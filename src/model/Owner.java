package model;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import dao.HewanDAO;
import dao.PembayaranDAO;
import dao.PemeriksaanDAO;
import dao.UserDAO;

/** Owner = pemilik hewan. Ia mendaftarkan pemeriksaan, membayar tagihan, dan melihat riwayat. */
public class Owner extends User {
    private String alamat;
    private List<Hewan> daftarHewan = new ArrayList<>();

    public Owner(int idUser, String username, String password,
                 String nama, String noTelepon, String alamat) {
        super(idUser, username, password, nama, noTelepon, "OWNER");
        this.alamat = alamat;
    }

    /** Menyimpan akun owner baru. Hasil false = username sudah dipakai orang lain. */
    public boolean registrasi() throws SQLException {
        return new UserDAO().registrasi(this);
    }

    /** Mengambil ulang daftar hewan milik owner ini dari database. */
    public void muatDaftarHewan() throws SQLException {
        daftarHewan = new HewanDAO().cariByOwner(idUser);
    }

    /** Menyimpan hewan baru ke database lalu memasukkannya ke daftar hewan owner. */
    public void tambahHewan(Hewan h) throws SQLException {
        new HewanDAO().simpan(h);
        daftarHewan.add(h);
    }

    /**
     * Mendaftarkan pemeriksaan:
     *  1. menyusun objek Pemeriksaan dari isian owner,
     *  2. prioritas dihitung otomatis dari gejala,
     *  3. disimpan ke database (di sinilah nomor antrean dibuat).
     */
    public Pemeriksaan daftarPemeriksaan(Hewan h, List<Gejala> g, List<Perawatan> p,
                                         double berat, String keluhanLain) throws SQLException {
        // aturan: owner yang masih punya tagihan belum lunas tidak boleh mendaftar lagi
        if (punyaTagihanBelumLunas()) {
            throw new IllegalStateException("Masih ada tagihan yang belum dilunasi. "
                    + "Lunasi dulu di menu Pembayaran.");
        }
        // aturan: hewan yang masih di antrean / sedang diperiksa tidak boleh didaftarkan lagi
        if (hewanSedangAktif(h)) {
            throw new IllegalStateException(h.getNama() + " masih dalam antrean atau sedang diperiksa.");
        }
        Pemeriksaan pem = new Pemeriksaan();
        pem.setHewan(h);
        pem.setNamaOwner(nama);
        pem.setGejala(new ArrayList<>(g));
        pem.setPerawatan(new ArrayList<>(p));
        pem.setBeratBadanTerbaru(berat);
        pem.setKeluhanLain(keluhanLain);
        pem.setTanggal(new Date());
        pem.ubahStatus(StatusKunjungan.MENUNGGU);   // langsung masuk antrean
        pem.tentukanPrioritas();
        new PemeriksaanDAO().simpan(pem);            // mengisi id dan nomor antrean
        return pem;
    }

    /** Daftar semua tagihan milik owner ini (yang belum lunas tampil lebih dulu). */
    public List<Pembayaran> lihatTagihan() throws SQLException {
        return new PembayaranDAO().ambilByOwner(idUser);
    }

    /** True kalau hewan ini masih punya pemeriksaan yang belum selesai. */
    public boolean hewanSedangAktif(Hewan h) throws SQLException {
        return new PemeriksaanDAO().hewanSedangAktif(h.getIdHewan());
    }

    /** True kalau owner ini masih punya minimal satu tagihan yang belum lunas. */
    public boolean punyaTagihanBelumLunas() throws SQLException {
        for (Pembayaran b : lihatTagihan()) {
            if (!b.isStatusLunas()) return true;
        }
        return false;
    }

    /**
     * Mengambil data pembayaran milik sebuah pemeriksaan.
     * Setelah itu pemanggil mengisi metode bayar lalu memanggil prosesBayar().
     */
    public Pembayaran prosesPembayaran(Pemeriksaan p) throws SQLException {
        return new PembayaranDAO().ambilByPemeriksaan(p.getIdPemeriksaan());
    }

    /** Riwayat rekam medis dari satu hewan. */
    public List<RekamMedis> lihatRiwayat(Hewan h) throws SQLException {
        return new PemeriksaanDAO().ambilRiwayat(h.getIdHewan());
    }

    @Override
    public String getInfo() {
        return "Owner: " + nama + " (" + alamat + ")";
    }

    public String getAlamat() { return alamat; }
    public List<Hewan> getDaftarHewan() { return daftarHewan; }
}
