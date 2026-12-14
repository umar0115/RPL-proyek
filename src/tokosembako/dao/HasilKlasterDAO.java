package tokosembako.dao;

import java.sql.SQLException;
import tokosembako.model.HasilAnalisis;

/** Penyimpanan hasil pengelompokan agar dapat ditinjau tanpa mengulang proses (NFR-03). */
public interface HasilKlasterDAO {

    /** Menyimpan analisis, klaster, dan anggotanya dalam satu transaksi; mengisi id yang dihasilkan. */
    void simpan(HasilAnalisis hasil) throws SQLException;

    /** Mengambil analisis terakhir beserta klaster dan anggotanya, atau null bila belum ada. */
    HasilAnalisis ambilTerakhir() throws SQLException;

    /** Mencatat pembuatan laporan (format: PDF atau CETAK). */
    void catatLaporan(int idAnalisis, String format) throws SQLException;
}
