package program;

import java.util.ArrayList;
import java.util.List;

public class RekamMedis {
    private int idRekamMedis;
    private int idPemeriksaan;
    private int idDokter;
    private String hasilPemeriksaan;
    private String diagnosis;
    private String tindakan;
    private List<ResepObat> resep = new ArrayList<>();

    public RekamMedis(int idPemeriksaan, int idDokter) {
        this.idPemeriksaan = idPemeriksaan;
        this.idDokter = idDokter;
    }

    public double getTotalObat() {
        double total = 0;
        for (ResepObat r : resep) total += r.getSubtotal();
        return total;
    }

    public int getIdRekamMedis() { return idRekamMedis; }
    public void setIdRekamMedis(int id) { this.idRekamMedis = id; }
    public int getIdPemeriksaan() { return idPemeriksaan; }
    public int getIdDokter() { return idDokter; }
    public String getHasilPemeriksaan() { return hasilPemeriksaan; }
    public void setHasilPemeriksaan(String s) { this.hasilPemeriksaan = s; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String s) { this.diagnosis = s; }
    public String getTindakan() { return tindakan; }
    public void setTindakan(String s) { this.tindakan = s; }
    public List<ResepObat> getResep() { return resep; }
}
