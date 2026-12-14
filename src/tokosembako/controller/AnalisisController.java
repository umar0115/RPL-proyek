package tokosembako.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import tokosembako.dao.HasilKlasterDAO;
import tokosembako.dao.PenjualanDAO;
import tokosembako.exception.DataKosongException;
import tokosembako.model.Admin;
import tokosembako.model.Analisis;
import tokosembako.model.DataProduk;
import tokosembako.model.HasilAnalisis;
import tokosembako.service.KMeansService;

/** Mengatur alur: ambil data -> preprocessing -> normalisasi -> K-Means -> simpan hasil. */
public class AnalisisController {

    /** Penerima pesan tahapan proses (untuk ditampilkan pada layar). */
    public interface Log {
        void catat(String pesan);
    }

    private final PenjualanDAO penjualanDAO;
    private final HasilKlasterDAO hasilDAO;

    public AnalisisController(PenjualanDAO penjualanDAO, HasilKlasterDAO hasilDAO) {
        this.penjualanDAO = penjualanDAO;
        this.hasilDAO = hasilDAO;
    }

    public HasilAnalisis prosesKlaster(Admin admin, LocalDate awal, LocalDate akhir, int k, Log log) throws Exception {
        if (admin == null) {
            throw new IllegalStateException("Admin belum login.");
        }
        if (awal == null || akhir == null || awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Periode tidak valid: tanggal awal harus sebelum atau sama dengan tanggal akhir.");
        }
        KMeansService service = new KMeansService(k);

        List<DataProduk> mentah = penjualanDAO.ambilDataPenjualanStok(awal, akhir);
        catat(log, "1. Data penjualan dan stok diambil: " + mentah.size() + " produk (" + awal + " s.d. " + akhir + ").");
        if (mentah.isEmpty()) {
            throw new DataKosongException("Tidak ada produk dengan transaksi penjualan pada periode yang dipilih.");
        }

        List<DataProduk> bersih = service.preprocessing(mentah);
        catat(log, "2. Preprocessing selesai: " + bersih.size() + " data valid, " + (mentah.size() - bersih.size())
                + " data dibuang (kosong/duplikat/negatif).");
        List<DataProduk> aktif = service.filterProdukAktif(bersih);
        if (aktif.isEmpty()) {
            throw new DataKosongException("Tidak ada produk aktif untuk dianalisis pada periode yang dipilih.");
        }
        service.normalisasi(aktif);
        catat(log, "3. Normalisasi min-max selesai untuk jumlah terjual dan sisa stok.");

        HasilAnalisis hasil = service.jalankan(aktif);
        catat(log, String.format(Locale.US, "4. K-Means selesai (k = %d): konvergen pada iterasi ke-%d, SSE = %.4f.",
                k, hasil.getAnalisis().getIterasi(), hasil.getAnalisis().getSse()));

        Analisis a = hasil.getAnalisis();
        a.setIdAdmin(admin.getIdAdmin());
        a.setPeriodeAwal(awal);
        a.setPeriodeAkhir(akhir);
        a.setTanggalProses(LocalDateTime.now());
        hasilDAO.simpan(hasil);
        catat(log, "5. Hasil klaster disimpan ke basis data (analisis #" + a.getIdAnalisis() + ").");
        return hasil;
    }

    /** NFR-03: meninjau hasil terakhir tanpa mengulang klasterisasi. */
    public HasilAnalisis ambilHasilTerakhir() throws Exception {
        return hasilDAO.ambilTerakhir();
    }

    private static void catat(Log log, String pesan) {
        if (log != null) {
            log.catat(pesan);
        }
    }
}
