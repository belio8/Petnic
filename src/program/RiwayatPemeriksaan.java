package program;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Satu baris riwayat pemeriksaan milik owner, beserta hasil dari rekam medis (bila sudah ada). */
public class RiwayatPemeriksaan {
    public int idPemeriksaan;
    public Date tanggal;
    public int idHewan;
    public String namaHewan;
    public String jenis;            // CANINE, FELINE, EXOTIC
    public double beratBadan;       // berat saat datang
    public int nomorAntrean;        // 0 = belum ada
    public String prioritas;        // DARURAT, SEDANG, BIASA; null bila belum ada
    public String status;           // TERDAFTAR, MENUNGGU, DIPERIKSA, SELESAI
    public String keluhanLain;

    // dari rekam medis (kosong bila dokter belum menyimpan hasil)
    public boolean adaRekamMedis;
    public String namaDokter;
    public String hasilPemeriksaan;
    public String diagnosis;
    public String tindakan;

    // diisi RiwayatDAO.lengkapi()
    public boolean lengkap;
    public List<String> gejala = new ArrayList<>();
    public List<String> perawatan = new ArrayList<>();
    public List<ResepObat> resep = new ArrayList<>();

    public String getNamaJenis() {
        if ("CANINE".equals(jenis)) return "Anjing";
        if ("FELINE".equals(jenis)) return "Kucing";
        return "Hewan eksotis";
    }
}