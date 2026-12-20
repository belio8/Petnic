package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Catatan medis dari satu pemeriksaan: hasil, diagnosis, tindakan, dan resep obat. */
public class RekamMedis {
    private int idRekamMedis;
    private int idPemeriksaan;          // pemeriksaan mana yang dicatat
    private Dokter dokter;
    private Date tanggal;               // hanya dipakai untuk tampilan riwayat
    private String hasilPemeriksaan = "";
    private String diagnosis = "";
    private String tindakan = "";
    private List<ResepObat> resep = new ArrayList<>();

    public RekamMedis(Dokter dokter, int idPemeriksaan) {
        this.dokter = dokter;
        this.idPemeriksaan = idPemeriksaan;
    }

    /** Menambah obat ke resep. Kalau obatnya sudah ada, jumlahnya dijumlahkan. */
    public void tambahResep(Obat o, int jumlah) {
        for (ResepObat r : resep) {
            if (r.getObat().getIdObat() == o.getIdObat()) {
                r.setJumlah(r.getJumlah() + jumlah);
                return;
            }
        }
        resep.add(new ResepObat(o, jumlah));
    }

    public double hitungBiayaObat() {
        double total = 0;
        for (ResepObat r : resep) total += r.hitungSubtotal();
        return total;
    }

    /** Ringkasan teks untuk ditampilkan di riwayat. */
    public String getDetail() {
        StringBuilder sb = new StringBuilder();
        sb.append("Hasil pemeriksaan : ").append(kosongJadiStrip(hasilPemeriksaan)).append("\n");
        sb.append("Diagnosis         : ").append(kosongJadiStrip(diagnosis)).append("\n");
        sb.append("Tindakan          : ").append(kosongJadiStrip(tindakan)).append("\n");
        sb.append("Obat              : ").append(getDaftarObatSingkat());
        return sb.toString();
    }

    /** Contoh hasil: "Antibiotik x2, Vitamin x1" (atau "-" kalau tidak ada obat). */
    public String getDaftarObatSingkat() {
        if (resep.isEmpty()) return "-";
        StringBuilder sb = new StringBuilder();
        for (ResepObat r : resep) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(r.getObat().getNamaObat()).append(" x").append(r.getJumlah());
        }
        return sb.toString();
    }

    private static String kosongJadiStrip(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    public int getIdRekamMedis() { return idRekamMedis; }
    public void setIdRekamMedis(int id) { this.idRekamMedis = id; }
    public int getIdPemeriksaan() { return idPemeriksaan; }
    public Dokter getDokter() { return dokter; }
    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }
    public String getHasilPemeriksaan() { return hasilPemeriksaan; }
    public void setHasilPemeriksaan(String s) { this.hasilPemeriksaan = s; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String s) { this.diagnosis = s; }
    public String getTindakan() { return tindakan; }
    public void setTindakan(String s) { this.tindakan = s; }
    public List<ResepObat> getResep() { return resep; }
}
