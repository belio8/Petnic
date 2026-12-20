package model;

/** Satu baris resep: obat apa dan berapa banyak. */
public class ResepObat {
    private final Obat obat;
    private int jumlah;

    public ResepObat(Obat obat, int jumlah) {
        this.obat = obat;
        this.jumlah = jumlah;
    }

    public double hitungSubtotal() {
        return obat.getHarga() * jumlah;
    }

    public Obat getObat() { return obat; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
}
