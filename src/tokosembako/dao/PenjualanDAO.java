package tokosembako.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import tokosembako.model.DataProduk;

/** Sumber data penjualan dan stok (FR-01, FR-02). */
public interface PenjualanDAO {

    /** Mengambil total terjual per produk pada periode [awal, akhir] beserta sisa stok saat ini. */
    List<DataProduk> ambilDataPenjualanStok(LocalDate awal, LocalDate akhir) throws SQLException;
}
