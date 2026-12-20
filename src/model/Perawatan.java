package model;

/** Satu jenis perawatan (misalnya grooming) beserta harganya. */
public class Perawatan {
    private final int idPerawatan;
    private final String namaPerawatan;
    private final double harga;

    public Perawatan(int idPerawatan, String namaPerawatan, double harga) {
        this.idPerawatan = idPerawatan;
        this.namaPerawatan = namaPerawatan;
        this.harga = harga;
    }

    public int getIdPerawatan() { return idPerawatan; }
    public String getNamaPerawatan() { return namaPerawatan; }
    public double getHarga() { return harga; }

    @Override
    public String toString() { return namaPerawatan; }
}
