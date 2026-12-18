package program;
public abstract class Hewan {
    protected int idHewan;
    protected int idOwner;
    protected String nama;
    protected double beratBadan;

    protected Hewan(int idHewan, int idOwner, String nama, double beratBadan) {
        this.idHewan = idHewan;
        this.idOwner = idOwner;
        this.nama = nama;
        this.beratBadan = beratBadan;
    }

    /** Nilai kolom hewan.jenis: CANINE, FELINE, atau EXOTIC. */
    public abstract String getJenis();
    public abstract String getNamaJenis();
    public abstract String getInfoKhusus();

    public String getDetail() {
        return nama + " | " + getNamaJenis() + " | " + getInfoKhusus() + " | " + beratBadan + " kg";
    }

    protected static String atauStrip(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    public int getIdHewan() { return idHewan; }
    public void setIdHewan(int idHewan) { this.idHewan = idHewan; }
    public int getIdOwner() { return idOwner; }
    public String getNama() { return nama; }
    public double getBeratBadan() { return beratBadan; }
    public void setBeratBadan(double beratBadan) { this.beratBadan = beratBadan; }

    @Override
    public String toString() { return nama + " (" + getNamaJenis() + ")"; }
}
