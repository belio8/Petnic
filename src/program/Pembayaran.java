package program;

import java.util.Date;

public class Pembayaran {
    private final int idPembayaran;
    private final int idPemeriksaan;
    private final Date tanggalPemeriksaan;
    private final String namaHewan;
    private final double totalBiaya;
    private final String metodeBayar;
    private final Date tanggalBayar;
    private final boolean lunas;

    public Pembayaran(int idPembayaran, int idPemeriksaan, Date tanggalPemeriksaan, String namaHewan,
                      double totalBiaya, String metodeBayar, Date tanggalBayar, boolean lunas) {
        this.idPembayaran = idPembayaran;
        this.idPemeriksaan = idPemeriksaan;
        this.tanggalPemeriksaan = tanggalPemeriksaan;
        this.namaHewan = namaHewan;
        this.totalBiaya = totalBiaya;
        this.metodeBayar = metodeBayar;
        this.tanggalBayar = tanggalBayar;
        this.lunas = lunas;
    }

    public int getIdPembayaran() { return idPembayaran; }
    public int getIdPemeriksaan() { return idPemeriksaan; }
    public Date getTanggalPemeriksaan() { return tanggalPemeriksaan; }
    public String getNamaHewan() { return namaHewan; }
    public double getTotalBiaya() { return totalBiaya; }
    public String getMetodeBayar() { return metodeBayar; }
    public Date getTanggalBayar() { return tanggalBayar; }
    public boolean isLunas() { return lunas; }
    public String getStatusText() { return lunas ? "LUNAS" : "BELUM LUNAS"; }
}
