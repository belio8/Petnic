package model;

/** Kucing. Punya data tambahan: ras. */
public class Feline extends Hewan {
    private final String rasKucing;

    public Feline(int idHewan, int idOwner, String nama, double beratBadan, String rasKucing) {
        super(idHewan, idOwner, nama, beratBadan);
        this.rasKucing = rasKucing;
    }

    public String getRasKucing() { return rasKucing; }

    @Override public String getJenis() { return "FELINE"; }
    @Override public String getNamaJenis() { return "Kucing"; }
    @Override public String getInfoKhusus() { return "Ras: " + atauStrip(rasKucing); }
    @Override public double hitungBiayaHewan() { return 40000; }
}
