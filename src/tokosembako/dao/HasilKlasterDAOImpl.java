package tokosembako.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import tokosembako.config.Koneksi;
import tokosembako.model.Analisis;
import tokosembako.model.HasilAnalisis;
import tokosembako.model.HasilKlaster;
import tokosembako.model.Klaster;

public class HasilKlasterDAOImpl implements HasilKlasterDAO {

    @Override
    public void simpan(HasilAnalisis h) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                Analisis a = h.getAnalisis();
                String sqlA = "INSERT INTO analisis (id_admin, periode_awal, periode_akhir, jumlah_k, tanggal_proses, iterasi, jumlah_produk, sse) "
                        + "VALUES (?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sqlA, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, a.getIdAdmin());
                    ps.setDate(2, Date.valueOf(a.getPeriodeAwal()));
                    ps.setDate(3, Date.valueOf(a.getPeriodeAkhir()));
                    ps.setInt(4, a.getJumlahK());
                    ps.setTimestamp(5, Timestamp.valueOf(a.getTanggalProses()));
                    ps.setInt(6, a.getIterasi());
                    ps.setInt(7, a.getJumlahProduk());
                    ps.setDouble(8, a.getSse());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        a.setIdAnalisis(rs.getInt(1));
                    }
                }
                String sqlK = "INSERT INTO klaster (id_analisis, nomor, nama_klaster, centroid_terjual, centroid_stok, rata_terjual, rata_stok, jumlah_anggota) "
                        + "VALUES (?,?,?,?,?,?,?,?)";
                Map<Integer, Integer> idPerNomor = new HashMap<>();
                try (PreparedStatement ps = c.prepareStatement(sqlK, Statement.RETURN_GENERATED_KEYS)) {
                    for (Klaster k : h.getKlaster()) {
                        ps.setInt(1, a.getIdAnalisis());
                        ps.setInt(2, k.getNomor());
                        ps.setString(3, k.getNamaKlaster());
                        ps.setDouble(4, k.getCentroidTerjual());
                        ps.setDouble(5, k.getCentroidStok());
                        ps.setDouble(6, k.getRataTerjual());
                        ps.setDouble(7, k.getRataStok());
                        ps.setInt(8, k.getJumlahAnggota());
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            rs.next();
                            k.setIdKlaster(rs.getInt(1));
                            idPerNomor.put(k.getNomor(), k.getIdKlaster());
                        }
                    }
                }
                String sqlH = "INSERT INTO hasil_klaster (id_analisis, kode_produk, id_klaster, jumlah_terjual, sisa_stok, x_norm, y_norm) "
                        + "VALUES (?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sqlH)) {
                    for (HasilKlaster r : h.getHasil()) {
                        ps.setInt(1, a.getIdAnalisis());
                        ps.setString(2, r.getKodeProduk());
                        ps.setInt(3, idPerNomor.get(r.getNomorKlaster()));
                        ps.setInt(4, r.getJumlahTerjual());
                        ps.setInt(5, r.getSisaStok());
                        ps.setDouble(6, r.getX());
                        ps.setDouble(7, r.getY());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    @Override
    public HasilAnalisis ambilTerakhir() throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            HasilAnalisis h = new HasilAnalisis();
            Analisis a = h.getAnalisis();
            try (PreparedStatement ps = c.prepareStatement("SELECT * FROM analisis ORDER BY id_analisis DESC LIMIT 1");
                 ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                a.setIdAnalisis(rs.getInt("id_analisis"));
                a.setIdAdmin(rs.getInt("id_admin"));
                a.setPeriodeAwal(rs.getDate("periode_awal").toLocalDate());
                a.setPeriodeAkhir(rs.getDate("periode_akhir").toLocalDate());
                a.setJumlahK(rs.getInt("jumlah_k"));
                LocalDateTime waktu = rs.getTimestamp("tanggal_proses").toLocalDateTime();
                a.setTanggalProses(waktu);
                a.setIterasi(rs.getInt("iterasi"));
                a.setJumlahProduk(rs.getInt("jumlah_produk"));
                a.setSse(rs.getDouble("sse"));
            }
            Map<Integer, Klaster> perId = new HashMap<>();
            try (PreparedStatement ps = c.prepareStatement("SELECT * FROM klaster WHERE id_analisis = ? ORDER BY nomor")) {
                ps.setInt(1, a.getIdAnalisis());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Klaster k = new Klaster();
                        k.setIdKlaster(rs.getInt("id_klaster"));
                        k.setNomor(rs.getInt("nomor"));
                        k.setNamaKlaster(rs.getString("nama_klaster"));
                        k.setCentroidTerjual(rs.getDouble("centroid_terjual"));
                        k.setCentroidStok(rs.getDouble("centroid_stok"));
                        k.setRataTerjual(rs.getDouble("rata_terjual"));
                        k.setRataStok(rs.getDouble("rata_stok"));
                        k.setJumlahAnggota(rs.getInt("jumlah_anggota"));
                        h.getKlaster().add(k);
                        perId.put(k.getIdKlaster(), k);
                    }
                }
            }
            String sqlH = "SELECT r.kode_produk, p.nama AS nama_produk, r.id_klaster, r.jumlah_terjual, r.sisa_stok, r.x_norm, r.y_norm "
                    + "FROM hasil_klaster r JOIN produk p ON p.prodid = r.kode_produk "
                    + "JOIN klaster k ON k.id_klaster = r.id_klaster "
                    + "WHERE r.id_analisis = ? ORDER BY k.nomor, r.jumlah_terjual DESC, r.kode_produk";
            try (PreparedStatement ps = c.prepareStatement(sqlH)) {
                ps.setInt(1, a.getIdAnalisis());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Klaster k = perId.get(rs.getInt("id_klaster"));
                        HasilKlaster r = new HasilKlaster();
                        r.setKodeProduk(rs.getString("kode_produk"));
                        r.setNamaProduk(rs.getString("nama_produk"));
                        r.setJumlahTerjual(rs.getInt("jumlah_terjual"));
                        r.setSisaStok(rs.getInt("sisa_stok"));
                        r.setX(rs.getDouble("x_norm"));
                        r.setY(rs.getDouble("y_norm"));
                        r.setNomorKlaster(k.getNomor());
                        r.setNamaKlaster(k.getNamaKlaster());
                        h.getHasil().add(r);
                    }
                }
            }
            return h;
        }
    }

    @Override
    public void catatLaporan(int idAnalisis, String format) throws SQLException {
        String sql = "INSERT INTO laporan (id_analisis, format, dibuat_pada) VALUES (?,?,?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAnalisis);
            ps.setString(2, format);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }
}
