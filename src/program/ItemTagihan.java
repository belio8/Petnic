package program;

/** Satu baris rincian biaya pada tagihan: obat (harga x jumlah) atau perawatan. */
public class ItemTagihan {
    private final String jenis;   // "Obat" atau "Perawatan"
    private final String nama;
    private final double harga;
    private final int jumlah;

    public ItemTagihan(String jenis, String nama, double harga, int jumlah) {
        this.jenis = jenis;
        this.nama = nama;
        this.harga = harga;
        this.jumlah = jumlah;
    }

    public String getJenis() { return jenis; }
    public String getNama() { return nama; }
    public double getHarga() { return harga; }
    public int getJumlah() { return jumlah; }
    public double getSubtotal() { return harga * jumlah; }
}
