package program;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import dao.UserDAO;

public class Owner extends User {
    private String alamat;
    private List<Hewan> daftarHewan = new ArrayList<>();

    public Owner(int idUser, String username, String password, String nama,
                 String noTelepon, String alamat) {
        super(idUser, username, password, nama, noTelepon);
        this.alamat = alamat;
    }

    /** Menyimpan akun owner baru. false = username sudah dipakai. */
    public boolean registrasi() throws SQLException {
        return new UserDAO().registrasi(this);
    }

    public void tambahHewan(Hewan h) { daftarHewan.add(h); }

    /** Menyusun data pemeriksaan (status MENUNGGU, tanggal hari ini). Nomor antrean diberikan PemeriksaanDAO saat disimpan. */
    public Pemeriksaan daftarPemeriksaan(Hewan h, List<Gejala> g, List<Perawatan> p,
                                         double berat, String keluhanLain) {
        Pemeriksaan pem = new Pemeriksaan();
        pem.setHewan(h);
        pem.setGejala(new ArrayList<>(g));
        pem.setPerawatan(new ArrayList<>(p));
        pem.setBeratBadan(berat);
        pem.setKeluhanLain(keluhanLain);
        pem.setTanggal(new Date());
        pem.ubahStatus(StatusKunjungan.MENUNGGU);
        pem.tentukanPrioritas();                      // dihitung dari gejala
        return pem;
    }

    @Override public String getRole() { return "OWNER"; }
    public String getAlamat() { return alamat; }
    public List<Hewan> getDaftarHewan() { return daftarHewan; }
}
