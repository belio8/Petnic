package model;

/**
 * Hewan = induk dari Canine (anjing), Feline (kucing), dan ExoticPet (hewan eksotis).
 * Ciri umum (nama, berat, dst.) ada di sini; ciri khusus ada di anak-anaknya.
 *
 * Method abstract di bawah WAJIB ditulis ulang oleh tiap anak karena isinya beda-beda.
 * Inilah contoh POLIMORFISME: hewan.hitungBiayaHewan() hasilnya menyesuaikan jenis hewannya.
 */
public abstract class Hewan {
    protected int idHewan;
    protected int idOwner;
    protected String nama;
    protected double beratBadan;

    public Hewan(int idHewan, int idOwner, String nama, double beratBadan) {
        this.idHewan = idHewan;
        this.idOwner = idOwner;
        this.nama = nama;
        this.beratBadan = beratBadan;
    }

    /** Kode jenis yang disimpan di database: CANINE, FELINE, atau EXOTIC. */
    public abstract String getJenis();

    /** Nama jenis untuk ditampilkan di layar. */
    public abstract String getNamaJenis();

    /** Info khusus: ras anjing / ras kucing / habitat. */
    public abstract String getInfoKhusus();

    /** Biaya pemeriksaan dasar; besarnya tergantung jenis hewan. */
    public abstract double hitungBiayaHewan();

    public String getDetail() {
        return nama + " | " + getNamaJenis() + " | " + getInfoKhusus() + " | " + beratBadan + " kg";
    }

    /** Kalau teks kosong, tampilkan "-". */
    protected static String atauStrip(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    public int getIdHewan() { return idHewan; }
    public void setIdHewan(int idHewan) { this.idHewan = idHewan; }
    public int getIdOwner() { return idOwner; }
    public String getNama() { return nama; }
    public double getBeratBadan() { return beratBadan; }

    /** toString() dipakai JComboBox untuk menulis teks pilihan. */
    @Override
    public String toString() {
        return nama + " (" + getNamaJenis() + ")";
    }
}
