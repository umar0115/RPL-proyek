package tokosembako.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tokosembako.config.Koneksi;
import tokosembako.model.DataProduk;

/**
 * Query agregasi dibaca dari tabel yang sama dengan modul transaksi (tanpa mengubahnya).
 * INNER JOIN ke billing menjamin hanya produk yang memiliki penjualan pada periode terpilih yang terambil (NFR-10).
 */
public class PenjualanDAOImpl implements PenjualanDAO {

    static final String SQL_PENJUALAN_STOK =
            "SELECT p.prodid AS kode_produk, p.nama AS nama_produk, SUM(b.quantity) AS jumlah_terjual, p.quantity AS sisa_stok "
            + "FROM produk p "
            + "JOIN billing b ON b.produkid = p.prodid "
            + "WHERE DATE(b.tanggal) BETWEEN ? AND ? "
            + "GROUP BY p.prodid, p.nama, p.quantity "
            + "ORDER BY p.prodid";

    @Override
    public List<DataProduk> ambilDataPenjualanStok(LocalDate awal, LocalDate akhir) throws SQLException {
        List<DataProduk> daftar = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(SQL_PENJUALAN_STOK)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Integer terjual = rs.getObject("jumlah_terjual") == null ? null : rs.getInt("jumlah_terjual");
                    Integer stok = rs.getObject("sisa_stok") == null ? null : rs.getInt("sisa_stok");
                    daftar.add(new DataProduk(rs.getString("kode_produk"), rs.getString("nama_produk"), terjual, stok));
                }
            }
        }
        return daftar;
    }
}
