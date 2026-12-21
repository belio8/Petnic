package ui.admin;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.HewanDAO;
import model.Admin;
import model.Canine;
import model.ExoticPet;
import model.Feline;
import model.Hewan;
import model.Owner;
import ui.Main;

/** Admin mengelola data hewan. Pemilik dan jenis dipilih lewat combo (bukan diketik). */
public class HalamanKelolaDataHewan extends HalamanKelolaData {
    private static final String[] JENIS = {"Anjing", "Kucing", "Hewan eksotis"};
    private static final String[] KODE = {"CANINE", "FELINE", "EXOTIC"};

    private List<Hewan> hewanTerakhir = new ArrayList<>();      // untuk mengecek jenis saat ubah data

    public HalamanKelolaDataHewan(Main frame, Admin admin) {
        super(frame, admin, "Data Hewan");
        bangun();
    }

    @Override
    protected String[] kolom() {
        return new String[]{"ID", "Pemilik", "Nama", "Jenis", "Ras / Habitat", "Berat (kg)"};
    }

    @Override
    protected String[] labelForm() {
        return new String[]{"Pemilik", "Nama", "Jenis", "Ras / Habitat", "Berat (kg)"};
    }

    @Override
    protected boolean wajib(int indeks) {
        return indeks != 3;                         // ras / habitat boleh kosong
    }

    /** Isian 0 (pemilik) dan 2 (jenis) berupa combo. */
    @Override
    protected String[] pilihan(int indeks) {
        if (indeks == 2) return JENIS;
        if (indeks == 0) {
            try {
                List<Owner> owner = admin.lihatDataOwner();
                String[] hasil = new String[owner.size()];
                for (int i = 0; i < hasil.length; i++) hasil[i] = labelPemilik(owner.get(i));
                return hasil;
            } catch (SQLException e) {
                return new String[0];
            }
        }
        return null;
    }

    /** Contoh: "Budi (#3)". Teks yang sama dipakai di tabel dan di combo supaya bisa dicocokkan. */
    private String labelPemilik(Owner o) {
        return o.getNama() + " (#" + o.getIdUser() + ")";
    }

    @Override
    protected List<Object[]> ambilData() throws SQLException {
        // peta id pemilik -> teks pemilik
        java.util.Map<Integer, String> namaPemilik = new java.util.HashMap<>();
        for (Owner o : admin.lihatDataOwner()) namaPemilik.put(o.getIdUser(), labelPemilik(o));

        hewanTerakhir = admin.lihatDataHewan();
        List<Object[]> baris = new ArrayList<>();
        for (Hewan h : hewanTerakhir) {
            baris.add(new Object[]{h.getIdHewan(), namaPemilik.get(h.getIdOwner()), h.getNama(),
                    h.getNamaJenis(), infoMentah(h), h.getBeratBadan()});
        }
        return baris;
    }

    @Override
    protected void simpan(int id, String[] nilai) throws SQLException {
        int idOwner = ambilIdPemilik(nilai[0]);
        String nama = nilai[1];
        int posisiJenis = java.util.Arrays.asList(JENIS).indexOf(nilai[2]);
        String info = nilai[3];

        double berat;
        try {
            berat = Double.parseDouble(nilai[4].replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Berat badan harus berupa angka.");
        }
        if (berat <= 0 || berat > 500) {
            throw new IllegalArgumentException("Berat badan harus antara 0 dan 500 kg.");
        }

        if (id != 0) {   // jenis hewan tidak bisa diganti karena datanya tersimpan di tabel yang berbeda
            for (Hewan lama : hewanTerakhir) {
                if (lama.getIdHewan() == id && !lama.getJenis().equals(KODE[posisiJenis])) {
                    throw new IllegalArgumentException(
                            "Jenis hewan tidak bisa diubah. Hapus lalu tambah ulang kalau salah jenis.");
                }
            }
        }

        Hewan h = HewanDAO.buatHewan(KODE[posisiJenis], id, idOwner, nama, berat, info);
        if (id == 0) admin.tambahDataHewan(h);
        else admin.editDataHewan(h);
    }

    @Override
    protected void hapus(int id) throws SQLException {
        admin.hapusDataHewan(id);
    }

    @Override
    protected String pesanHapus() {
        return "Hapus hewan ini beserta SEMUA riwayat pemeriksaan dan tagihannya?\n\n"
             + "Data yang dihapus tidak bisa dikembalikan, dan total laporan pemasukan ikut berubah.";
    }

    /** Mengambil angka id dari teks seperti "Budi (#3)". */
    private int ambilIdPemilik(String teks) {
        int awal = teks.lastIndexOf("(#");
        int akhir = teks.lastIndexOf(')');
        if (awal < 0 || akhir < awal) throw new IllegalArgumentException("Pilih pemilik hewan.");
        return Integer.parseInt(teks.substring(awal + 2, akhir));
    }

    /** Isi ras / habitat tanpa tulisan "Ras: " di depannya. */
    private String infoMentah(Hewan h) {
        String isi;
        if (h instanceof Canine) isi = ((Canine) h).getRasAnjing();
        else if (h instanceof Feline) isi = ((Feline) h).getRasKucing();
        else isi = ((ExoticPet) h).getJenisHabitat();
        return isi == null ? "" : isi;
    }
}
