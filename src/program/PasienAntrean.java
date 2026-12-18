package program;


public class PasienAntrean {
    public int idPemeriksaan;
    public int nomorAntrean;
    public String prioritas;     // DARURAT, SEDANG, BIASA
    public String status;        // MENUNGGU, DIPERIKSA, SELESAI
    public String namaHewan;
    public String jenis;         // CANINE, FELINE, EXOTIC
    public String namaOwner;
    public String keluhanLain;

    public double beratBadan;
    public String infoKhusus;    // ras atau habitat
    public String gejala;        // daftar gejala, dipisah koma
    public String perawatan;     // perawatan yang dipilih owner, dipisah koma

    public String getNamaJenis() {
        if ("CANINE".equals(jenis)) return "Anjing";
        if ("FELINE".equals(jenis)) return "Kucing";
        return "Hewan eksotis";
    }
}
