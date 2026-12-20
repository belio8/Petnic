package model;

/**
 * Daftar gejala/kondisi yang bisa dicentang owner.
 * Tiap gejala punya label (untuk layar) dan prioritas antrean-nya sendiri.
 * Nama konstanta (SESAK_NAPAS, dst.) harus sama dengan isi ENUM di database.
 */
public enum Gejala {
    SESAK_NAPAS("Sesak napas", PrioritasAntrean.DARURAT),
    BERDARAH_BANYAK("Berdarah banyak", PrioritasAntrean.DARURAT),
    KEJANG("Kejang", PrioritasAntrean.DARURAT),
    TIDAK_MAU_MAKAN("Tidak mau makan", PrioritasAntrean.SEDANG),
    MUNTAH_DIARE("Muntah atau diare", PrioritasAntrean.SEDANG),
    VAKSINASI("Vaksinasi", PrioritasAntrean.BIASA),
    KONTROL_RUTIN("Kontrol rutin", PrioritasAntrean.BIASA);

    private final String label;
    private final PrioritasAntrean prioritas;

    Gejala(String label, PrioritasAntrean prioritas) {
        this.label = label;
        this.prioritas = prioritas;
    }

    public String getLabel() { return label; }
    public PrioritasAntrean getPrioritas() { return prioritas; }
}
