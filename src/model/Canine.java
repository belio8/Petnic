package model;

/** Anjing. Punya data tambahan: ras. */
public class Canine extends Hewan {
    private final String rasAnjing;

    public Canine(int idHewan, int idOwner, String nama, double beratBadan, String rasAnjing) {
        super(idHewan, idOwner, nama, beratBadan);   // data umum dikirim ke induk
        this.rasAnjing = rasAnjing;
    }

    public String getRasAnjing() { return rasAnjing; }

    @Override public String getJenis() { return "CANINE"; }
    @Override public String getNamaJenis() { return "Anjing"; }
    @Override public String getInfoKhusus() { return "Ras: " + atauStrip(rasAnjing); }
    @Override public double hitungBiayaHewan() { return 50000; }
}
