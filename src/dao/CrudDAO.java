package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * CRUD = Create, Read, Update, Delete. Ini "kontrak" untuk semua DAO.
 * <T> adalah tipe data yang diurus (misalnya Obat), jadi CrudDAO<Obat> artinya DAO untuk Obat.
 */
public interface CrudDAO<T> {
    boolean simpan(T data) throws SQLException;      // Create (tambah baru)

    boolean ubah(T data) throws SQLException;        // Update

    boolean hapus(int id) throws SQLException;       // Delete

    List<T> ambilSemua() throws SQLException;        // Read
}
