package dao;
import java.sql.SQLException;
import java.util.List;

/** Hanya simpan() yang wajib; operasi lain baru diisi bila dipakai oleh modul yang bersangkutan. */
public interface CrudDAO<T> {
    boolean simpan(T data) throws SQLException;

    default boolean ubah(T data) throws SQLException {
        throw new UnsupportedOperationException("ubah() belum dipakai di modul Owner");
    }

    default boolean hapus(int id) throws SQLException {
        throw new UnsupportedOperationException("hapus() belum dipakai di modul Owner");
    }

    default List<T> ambilSemua() throws SQLException {
        throw new UnsupportedOperationException("ambilSemua() belum dipakai di modul Owner");
    }
}
