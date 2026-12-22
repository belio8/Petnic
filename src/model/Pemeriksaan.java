package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Satu kunjungan hewan ke klinik. Objek ini "menyimpan" semuanya:
 * hewan mana, gejala, perawatan yang dipilih, nomor antrean, prioritas, dan rekam medisnya.
 */
public class Pemeriksaan {
    private int idPemeriksaan;
    private Date tanggal = new Date();
    private List<Gejala> gejala = new ArrayList<>();
    private List<Perawatan> perawatan = new ArrayList<>();
    private String keluhanLain;
    private double beratBadanTerbaru;
    private StatusKunjungan status = StatusKunjungan.TERDAFTAR;
    private Hewan hewan;
    private int nomorAntrean;
    private PrioritasAntrean prioritas = PrioritasAntrean.BIASA;
    private RekamMedis rekamMedis;
    private String namaOwner;            // hanya untuk tampilan di tabel antrean

    public void ubahStatus(StatusKunjungan s) {
        this.status = s;
    }

    /**
     * Prioritas ditentukan dari gejala yang PALING gawat.
     * Contoh: muntah (SEDANG) + kejang (DARURAT) -> DARURAT.
     * Tidak ada gejala (misalnya hanya perawatan) -> BIASA.
     *
     * Cara kerjanya: DARURAT di enum ditulis paling atas sehingga ordinal()-nya paling kecil,
     * jadi "yang ordinalnya paling kecil" = "yang paling gawat".
     */
    public PrioritasAntrean tentukanPrioritas() {
        PrioritasAntrean hasil = PrioritasAntrean.BIASA;
        for (Gejala g : gejala) {
            if (g.getPrioritas().ordinal() < hasil.ordinal()) {
                hasil = g.getPrioritas();
            }
        }
        this.prioritas = hasil;
        return hasil;
    }

    /** Total tagihan = biaya hewan + semua perawatan + semua obat. */
    public double hitungTotalBiaya() {
        double total = 0;
        if (hewan != null) total += hewan.hitungBiayaHewan();
        for (Perawatan p : perawatan) total += p.getHarga();
        if (rekamMedis != null) total += rekamMedis.hitungBiayaObat();
        return total;
    }

    public int getIdPemeriksaan() { return idPemeriksaan; }
    public void setIdPemeriksaan(int id) { this.idPemeriksaan = id; }
    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }
    public List<Gejala> getGejala() { return gejala; }
    public void setGejala(List<Gejala> gejala) { this.gejala = gejala; }
    public List<Perawatan> getPerawatan() { return perawatan; }
    public void setPerawatan(List<Perawatan> perawatan) { this.perawatan = perawatan; }
    public String getKeluhanLain() { return keluhanLain; }
    public void setKeluhanLain(String keluhanLain) { this.keluhanLain = keluhanLain; }
    public double getBeratBadanTerbaru() { return beratBadanTerbaru; }
    public void setBeratBadanTerbaru(double berat) { this.beratBadanTerbaru = berat; }
    public StatusKunjungan getStatus() { return status; }
    public Hewan getHewan() { return hewan; }
    public void setHewan(Hewan hewan) { this.hewan = hewan; }
    public int getNomorAntrean() { return nomorAntrean; }
    public void setNomorAntrean(int nomorAntrean) { this.nomorAntrean = nomorAntrean; }
    /** Kode antrean di klinik: D (Darurat), S (Sedang), R (Ringan/Biasa) + nomor urut. */
    public String getKodeAntrean() {
        String huruf;
        if (prioritas == PrioritasAntrean.DARURAT) huruf = "D";
        else if (prioritas == PrioritasAntrean.SEDANG) huruf = "S";
        else huruf = "R";
        return huruf + "-" + String.format("%02d", nomorAntrean);
    }
    
    public PrioritasAntrean getPrioritas() { return prioritas; }
    public void setPrioritas(PrioritasAntrean prioritas) { this.prioritas = prioritas; }
    public RekamMedis getRekamMedis() { return rekamMedis; }
    public void setRekamMedis(RekamMedis rekamMedis) { this.rekamMedis = rekamMedis; }
    public String getNamaOwner() { return namaOwner; }
    public void setNamaOwner(String namaOwner) { this.namaOwner = namaOwner; }
}
