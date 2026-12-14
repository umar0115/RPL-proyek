package tokosembako.uji;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tokosembako.dao.HasilKlasterDAO;
import tokosembako.dao.PenjualanDAO;
import tokosembako.dao.UserDAO;
import tokosembako.model.Admin;
import tokosembako.model.DataProduk;
import tokosembako.model.HasilAnalisis;
import tokosembako.model.Klaster;
import tokosembako.util.PasswordUtil;

/** Pengganti DAO berbasis memori untuk pengujian (tanpa MySQL). Data dibaca dari CSV hasil agregasi query yang sama. */
public final class Memori {

    private Memori() {
    }

    public static List<DataProduk> muatCsv(String path) throws Exception {
        List<DataProduk> daftar = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String baris;
            while ((baris = br.readLine()) != null) {
                String[] c = baris.split(",");
                daftar.add(new DataProduk(c[0], c[1], Integer.valueOf(c[2]), Integer.valueOf(c[3])));
            }
        }
        return daftar;
    }

    public static class PenjualanMemori implements PenjualanDAO {
        private final List<DataProduk> data;
        public PenjualanMemori(List<DataProduk> data) { this.data = data; }
        @Override
        public List<DataProduk> ambilDataPenjualanStok(LocalDate awal, LocalDate akhir) throws SQLException {
            List<DataProduk> salinan = new ArrayList<>();
            for (DataProduk d : data) { salinan.add(d.salin()); }
            return salinan;
        }
    }

    public static class UserMemori implements UserDAO {
        private final Admin admin = new Admin(1, "admin", PasswordUtil.hash("admin123"), "Pemilik Toko");
        @Override
        public Admin cariByUsername(String username) { return "admin".equals(username) ? admin : null; }
    }

    public static class HasilMemori implements HasilKlasterDAO {
        public HasilAnalisis terakhir;
        public int jumlahSimpan;
        public final List<String> laporan = new ArrayList<>();
        @Override
        public void simpan(HasilAnalisis h) {
            h.getAnalisis().setIdAnalisis(++jumlahSimpan);
            int id = 0;
            for (Klaster k : h.getKlaster()) { k.setIdKlaster(++id); }
            terakhir = h;
        }
        @Override
        public HasilAnalisis ambilTerakhir() { return terakhir; }
        @Override
        public void catatLaporan(int idAnalisis, String format) { laporan.add(idAnalisis + ":" + format); }
    }
}
