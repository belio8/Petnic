package model;

/** Hewan eksotis (reptil, burung, dll). Punya data tambahan: jenis habitat. */
public class ExoticPet extends Hewan {
    private final String jenisHabitat;

    public ExoticPet(int idHewan, int idOwner, String nama, double beratBadan, String jenisHabitat) {
        super(idHewan, idOwner, nama, beratBadan);
        this.jenisHabitat = jenisHabitat;
    }

    public String getJenisHabitat() { return jenisHabitat; }

    @Override public String getJenis() { return "EXOTIC"; }
    @Override public String getNamaJenis() { return "Hewan eksotis"; }
    @Override public String getInfoKhusus() { return "Habitat: " + atauStrip(jenisHabitat); }
    @Override public double hitungBiayaHewan() { return 75000; }
}
