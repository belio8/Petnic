package model;

import java.sql.SQLException;
import java.util.List;

import dao.HewanDAO;
import dao.ObatDAO;
import dao.PembayaranDAO;
import dao.PemeriksaanDAO;
import dao.PerawatanDAO;
import dao.UserDAO;

/**
 * Admin mengelola semua data master (owner, dokter, hewan, obat, perawatan),
 * memantau antrean, dan melihat laporan pemasukan.
 * Semua method di sini hanya "meneruskan" pekerjaan ke class DAO yang bicara ke database.
 */
public class Admin extends User {
    private final UserDAO userDAO = new UserDAO();
    private final HewanDAO hewanDAO = new HewanDAO();
    private final ObatDAO obatDAO = new ObatDAO();
    private final PerawatanDAO perawatanDAO = new PerawatanDAO();
    private final PemeriksaanDAO pemeriksaanDAO = new PemeriksaanDAO();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();

    public Admin(int idUser, String username, String password, String nama, String noTelepon) {
        super(idUser, username, password, nama, noTelepon, "ADMIN");
    }

    // ---------- antrean ----------
    public List<Pemeriksaan> pantauAntrean() throws SQLException {
        return pemeriksaanDAO.ambilHariIni();
    }

    // ---------- data owner ----------
    public List<Owner> lihatDataOwner() throws SQLException { return userDAO.ambilOwner(); }
    public void tambahDataOwner(Owner d) throws SQLException { userDAO.simpan(d); }
    public void editDataOwner(Owner d) throws SQLException { userDAO.ubah(d); }
    public void hapusDataOwner(int id) throws SQLException { userDAO.hapus(id); }

    // ---------- data dokter ----------
    public List<Dokter> lihatDataDokter() throws SQLException { return userDAO.ambilDokter(); }
    public void tambahDataDokter(Dokter d) throws SQLException { userDAO.simpan(d); }
    public void editDataDokter(Dokter d) throws SQLException { userDAO.ubah(d); }
    public void hapusDataDokter(int id) throws SQLException { userDAO.hapus(id); }

    // ---------- data hewan ----------
    public List<Hewan> lihatDataHewan() throws SQLException { return hewanDAO.ambilSemua(); }
    public void tambahDataHewan(Hewan d) throws SQLException { hewanDAO.simpan(d); }
    public void editDataHewan(Hewan d) throws SQLException { hewanDAO.ubah(d); }
    public void hapusDataHewan(int id) throws SQLException { hewanDAO.hapus(id); }

    // ---------- data obat ----------
    public List<Obat> lihatDataObat() throws SQLException { return obatDAO.ambilSemua(); }
    public void tambahDataObat(Obat d) throws SQLException { obatDAO.simpan(d); }
    public void editDataObat(Obat d) throws SQLException { obatDAO.ubah(d); }
    public void hapusDataObat(int id) throws SQLException { obatDAO.hapus(id); }

    // ---------- data perawatan ----------
    public List<Perawatan> lihatDataPerawatan() throws SQLException { return perawatanDAO.ambilSemua(); }
    public void tambahDataPerawatan(Perawatan d) throws SQLException { perawatanDAO.simpan(d); }
    public void editDataPerawatan(Perawatan d) throws SQLException { perawatanDAO.ubah(d); }
    public void hapusDataPerawatan(int id) throws SQLException { perawatanDAO.hapus(id); }

    // ---------- laporan ----------
    /** Daftar pembayaran yang sudah lunas (dasar laporan pemasukan). */
    public List<Pembayaran> lihatLaporan() throws SQLException {
        return pembayaranDAO.ambilLunas();
    }

    @Override
    public String getInfo() {
        return "Admin: " + nama;
    }
}
