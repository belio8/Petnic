package program;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Pemeriksaan {
    private int idPemeriksaan;
    private Date tanggal = new Date();
    private List<Gejala> gejala = new ArrayList<>();
    private List<Perawatan> perawatan = new ArrayList<>();
    private String keluhanLain;
    private double beratBadan;
    private StatusKunjungan status = StatusKunjungan.TERDAFTAR;
    private Hewan hewan;
    private int nomorAntrean;                       // diisi saat disimpan
    private PrioritasAntrean prioritas = PrioritasAntrean.BIASA;
    private RekamMedis rekamMedis;

    public void ubahStatus(StatusKunjungan s) { this.status = s; }

    /** Prioritas diambil dari gejala yang paling gawat (DARURAT > SEDANG > BIASA). */
    public PrioritasAntrean tentukanPrioritas() {
        PrioritasAntrean hasil = PrioritasAntrean.BIASA;
        for (Gejala g : gejala) {
            if (g.getPrioritas().ordinal() < hasil.ordinal()) hasil = g.getPrioritas();
        }
        this.prioritas = hasil;
        return hasil;
    }

    public double hitungTotalBiaya() {
        double total = 0;
        for (Perawatan pr : perawatan) total += pr.getHarga();
        if (rekamMedis != null) total += rekamMedis.getTotalObat();
        return total;
    }

    @Override
    public String toString() {
        String nama = hewan == null ? "-" : hewan.getNama();
        return "No. " + idPemeriksaan + " - " + nama + " (" + prioritas + ")";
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
    public double getBeratBadan() { return beratBadan; }
    public void setBeratBadan(double beratBadan) { this.beratBadan = beratBadan; }
    public StatusKunjungan getStatus() { return status; }
    public int getNomorAntrean() { return nomorAntrean; }
    public void setNomorAntrean(int nomorAntrean) { this.nomorAntrean = nomorAntrean; }
    public PrioritasAntrean getPrioritas() { return prioritas; }
    public void setPrioritas(PrioritasAntrean prioritas) { this.prioritas = prioritas; }
    public RekamMedis getRekamMedis() { return rekamMedis; }
    public void setRekamMedis(RekamMedis rekamMedis) { this.rekamMedis = rekamMedis; }
    public Hewan getHewan() { return hewan; }
    public void setHewan(Hewan hewan) { this.hewan = hewan; }
}
