package model;

/** Satu jenis obat beserta harganya (dikelola admin, dipilih dokter). */
public class Obat {
    private final int idObat;
    private final String namaObat;
    private final double harga;

    public Obat(int idObat, String namaObat, double harga) {
        this.idObat = idObat;
        this.namaObat = namaObat;
        this.harga = harga;
    }

    public int getIdObat() { return idObat; }
    public String getNamaObat() { return namaObat; }
    public double getHarga() { return harga; }

    @Override
    public String toString() { return namaObat; }
}
