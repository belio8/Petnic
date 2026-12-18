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

    public void ubahStatus(StatusKunjungan s) { this.status = s; }

    public PrioritasAntrean tentukanPrioritas() {
        PrioritasAntrean hasil = PrioritasAntrean.BIASA;
        for (Gejala g : gejala) {
            if (g.getPrioritas().ordinal() < hasil.ordinal()) hasil = g.getPrioritas();
        }
        return hasil;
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
    public Hewan getHewan() { return hewan; }
    public void setHewan(Hewan hewan) { this.hewan = hewan; }
}
