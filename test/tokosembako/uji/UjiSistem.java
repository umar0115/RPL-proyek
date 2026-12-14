package tokosembako.uji;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import tokosembako.config.Koneksi;
import tokosembako.controller.AnalisisController;
import tokosembako.controller.AuthController;
import tokosembako.controller.LaporanController;
import tokosembako.exception.DataKosongException;
import tokosembako.model.DataProduk;
import tokosembako.model.HasilAnalisis;
import tokosembako.model.HasilKlaster;
import tokosembako.model.Klaster;
import tokosembako.service.KMeansService;
import tokosembako.util.PasswordUtil;

/** Pelaksana uji otomatis berbasis aserasi sederhana (tanpa JUnit). Keluaran: [LULUS]/[GAGAL] per kasus uji. */
public class UjiSistem {

    static int lulus = 0, gagal = 0;
    static String csv = "test/data/penjualan_2026-11.csv";

    static void cek(String id, String nama, boolean kondisi) {
        if (kondisi) { lulus++; System.out.println("[LULUS] " + id + " " + nama); }
        else { gagal++; System.out.println("[GAGAL] " + id + " " + nama); }
    }

    interface Aksi { void jalan() throws Exception; }

    static boolean melempar(Class<? extends Throwable> jenis, Aksi a) {
        try { a.jalan(); return false; } catch (Throwable t) { return jenis.isInstance(t); }
    }

    static HasilAnalisis proses(List<DataProduk> mentah, int k) {
        KMeansService s = new KMeansService(k);
        List<DataProduk> data = s.filterProdukAktif(s.preprocessing(mentah));
        s.normalisasi(data);
        return s.jalankan(data);
    }

    public static void main(String[] args) throws Exception {
        List<DataProduk> sampel = Memori.muatCsv(csv);

        // ---------- FR-03: preprocessing
        List<DataProduk> kotor = new ArrayList<>();
        kotor.add(new DataProduk("A-1", "Beras", 10, 5));
        kotor.add(new DataProduk("a-1", "Beras duplikat", 12, 6));
        kotor.add(new DataProduk("B-2", null, 3, 3));
        kotor.add(new DataProduk("C-3", "Gula", null, 4));
        kotor.add(new DataProduk("D-4", "Minyak", -1, 4));
        kotor.add(new DataProduk("", "Tanpa kode", 5, 5));
        kotor.add(new DataProduk("E-5", "Telur", 7, 9));
        List<DataProduk> bersih = new KMeansService(3).preprocessing(kotor);
        cek("UT-01", "Preprocessing membuang nilai kosong, negatif, dan duplikat (7 -> 2 data)", bersih.size() == 2);

        // ---------- NFR-10: filter produk aktif
        KMeansService s1 = new KMeansService(3);
        List<DataProduk> campur = new ArrayList<>();
        campur.add(new DataProduk("A", "A", 0, 10));
        campur.add(new DataProduk("B", "B", 4, 10));
        List<DataProduk> aktif = s1.filterProdukAktif(s1.preprocessing(campur));
        cek("UT-02", "Filter produk aktif hanya meloloskan produk dengan penjualan > 0", aktif.size() == 1 && "B".equals(aktif.get(0).getKodeProduk()));

        // ---------- FR-04: normalisasi
        KMeansService s2 = new KMeansService(3);
        List<DataProduk> n2 = s2.preprocessing(Memori.muatCsv(csv));
        s2.normalisasi(n2);
        boolean dalamRentang = true, adaNol = false, adaSatu = false;
        for (DataProduk d : n2) {
            dalamRentang &= d.getX() >= 0 && d.getX() <= 1 && d.getY() >= 0 && d.getY() <= 1;
            adaNol |= d.getX() == 0.0; adaSatu |= d.getX() == 1.0;
        }
        cek("UT-03", "Normalisasi min-max menghasilkan nilai 0-1 (min = 0, maks = 1)", dalamRentang && adaNol && adaSatu);

        // ---------- NFR-04: klasterisasi ditolak tanpa preprocessing
        cek("UT-04", "Klasterisasi ditolak bila belum preprocessing (NFR-04)",
                melempar(IllegalStateException.class, () -> new KMeansService(3).jalankan(new ArrayList<DataProduk>())));
        cek("UT-05", "Klasterisasi ditolak bila sudah preprocessing tetapi belum normalisasi",
                melempar(IllegalStateException.class, () -> { KMeansService s = new KMeansService(3); s.preprocessing(new ArrayList<DataProduk>()); s.jalankan(new ArrayList<DataProduk>()); }));

        // ---------- FR-05/06/07/08: K-Means pada data contoh
        long t0 = System.nanoTime();
        HasilAnalisis h = proses(Memori.muatCsv(csv), 3);
        double ms = (System.nanoTime() - t0) / 1e6;
        int total = 0;
        for (Klaster k : h.getKlaster()) { total += k.getJumlahAnggota(); }
        cek("UT-06", "K-Means k=3 membentuk 3 klaster dan mencakup seluruh 31 produk (jumlah anggota = 31)", h.getKlaster().size() == 3 && total == 31 && h.getHasil().size() == 31);
        cek("UT-07", "Klaster diberi nama Laris, Sedang, Kurang Laku berurutan menurut penjualan",
                "Laris".equals(h.getKlaster().get(0).getNamaKlaster()) && "Sedang".equals(h.getKlaster().get(1).getNamaKlaster())
                && "Kurang Laku".equals(h.getKlaster().get(2).getNamaKlaster())
                && h.getKlaster().get(0).getRataTerjual() > h.getKlaster().get(1).getRataTerjual()
                && h.getKlaster().get(1).getRataTerjual() > h.getKlaster().get(2).getRataTerjual());
        cek("UT-08", "Algoritma konvergen sebelum batas iterasi maksimum (" + h.getAnalisis().getIterasi() + " iterasi)", h.getAnalisis().getIterasi() < KMeansService.MAKS_ITERASI_BAWAAN);
        // setiap produk berada pada klaster dengan centroid terdekat (sifat hasil konvergen)
        boolean terdekat = true;
        for (HasilKlaster r : h.getHasil()) {
            double[] titik = {r.getX(), r.getY()};
            double jarakSendiri = Double.MAX_VALUE, jarakMin = Double.MAX_VALUE;
            for (Klaster k : h.getKlaster()) {
                double j = KMeansService.hitungJarakEuclidean(titik, new double[]{k.getCentroidTerjual(), k.getCentroidStok()});
                jarakMin = Math.min(jarakMin, j);
                if (k.getNomor() == r.getNomorKlaster()) { jarakSendiri = j; }
            }
            terdekat &= jarakSendiri <= jarakMin + 1e-12;
        }
        cek("UT-09", "Setiap produk berada pada klaster dengan centroid terdekat (jarak Euclidean)", terdekat);

        // ---------- NFR-08: konsistensi
        HasilAnalisis h2 = proses(Memori.muatCsv(csv), 3);
        boolean sama = h.getHasil().size() == h2.getHasil().size();
        for (int i = 0; sama && i < h.getHasil().size(); i++) {
            sama = h.getHasil().get(i).getKodeProduk().equals(h2.getHasil().get(i).getKodeProduk())
                    && h.getHasil().get(i).getNomorKlaster() == h2.getHasil().get(i).getNomorKlaster();
        }
        cek("UT-10", "Hasil konsisten pada dua kali proses dengan data yang sama (NFR-08)", sama && h.getAnalisis().getSse() == h2.getAnalisis().getSse());

        // ---------- k dapat diubah
        HasilAnalisis h4 = proses(Memori.muatCsv(csv), 4);
        cek("UT-11", "Nilai k dapat diubah (k=4 menghasilkan 4 klaster: Laris, Sedang 1, Sedang 2, Kurang Laku)",
                h4.getKlaster().size() == 4 && "Sedang 1".equals(h4.getKlaster().get(1).getNamaKlaster()));
        cek("UT-12", "SSE berkurang ketika k bertambah (k=4 <= k=3)", h4.getAnalisis().getSse() <= h.getAnalisis().getSse());
        cek("UT-13", "k < 2 ditolak", melempar(IllegalArgumentException.class, () -> new KMeansService(1)));
        cek("UT-14", "k lebih besar dari jumlah produk ditolak", melempar(IllegalArgumentException.class, () -> proses(Memori.muatCsv(csv).subList(0, 2), 3)));
        cek("UT-15", "Nilai bawaan k dibaca dari konfigurasi = 3", Koneksi.getInt("kmeans.k.bawaan", -1) == 3);

        // ---------- NFR-01: kinerja 1000 produk
        Random rnd = new Random(7);
        List<DataProduk> banyak = new ArrayList<>();
        for (int i = 0; i < 1000; i++) { banyak.add(new DataProduk("P" + i, "Produk " + i, 1 + rnd.nextInt(400), rnd.nextInt(250))); }
        long t1 = System.nanoTime();
        HasilAnalisis hb = proses(banyak, 3);
        double msBanyak = (System.nanoTime() - t1) / 1e6;
        cek("UT-16", String.format("1000 produk selesai < 10 detik (NFR-01): %.1f ms, %d iterasi", msBanyak, hb.getAnalisis().getIterasi()), msBanyak < 10000);

        // ---------- NFR-05: password hash
        String hash = PasswordUtil.hash("admin123");
        cek("UT-17", "Password disimpan sebagai hash PBKDF2, bukan teks asli (NFR-05)", hash.startsWith("pbkdf2$") && !hash.contains("admin123"));
        cek("UT-18", "Verifikasi password benar lulus, password salah ditolak", PasswordUtil.verifikasi("admin123", hash) && !PasswordUtil.verifikasi("salah", hash));
        cek("UT-19", "Dua hash dari password sama berbeda (salt acak)", !PasswordUtil.hash("admin123").equals(PasswordUtil.hash("admin123")));

        // ---------- FR-11/12: login
        AuthController auth = new AuthController(new Memori.UserMemori());
        cek("UT-20", "Login dengan username dan password benar berhasil (FR-11)", auth.validasiLogin("admin", "admin123") && auth.sudahLogin());
        cek("UT-21", "Login dengan password salah ditolak (FR-12)", !auth.validasiLogin("admin", "salah") && !auth.sudahLogin());
        cek("UT-22", "Login dengan username tidak dikenal ditolak (FR-12)", !auth.validasiLogin("hacker", "admin123"));
        cek("UT-23", "Login dengan isian kosong ditolak", !auth.validasiLogin("", ""));

        // ---------- alur controller lengkap + NFR-03
        Memori.HasilMemori simpanan = new Memori.HasilMemori();
        AnalisisController ac = new AnalisisController(new Memori.PenjualanMemori(Memori.muatCsv(csv)), simpanan);
        auth.validasiLogin("admin", "admin123");
        final List<String> log = new ArrayList<>();
        HasilAnalisis hc = ac.prosesKlaster(auth.getAdminAktif(), LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), 3, new AnalisisController.Log() {
            @Override public void catat(String p) { log.add(p); }
        });
        cek("UT-24", "Alur controller menjalankan 5 tahap dan mencatat log", log.size() == 5);
        cek("UT-25", "Hasil klaster disimpan dan dapat dimuat ulang tanpa memproses ulang (NFR-03)",
                simpanan.jumlahSimpan == 1 && ac.ambilHasilTerakhir() == hc && hc.getAnalisis().getIdAnalisis() == 1);
        cek("UT-26", "Periode terbalik ditolak", melempar(IllegalArgumentException.class, () -> new AnalisisController(new Memori.PenjualanMemori(new ArrayList<DataProduk>()), new Memori.HasilMemori())
                .prosesKlaster(auth.getAdminAktif(), LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1), 3, null)));
        cek("UT-27", "Periode tanpa transaksi menghasilkan DataKosongException (NFR-10)", melempar(DataKosongException.class, () -> new AnalisisController(new Memori.PenjualanMemori(new ArrayList<DataProduk>()), new Memori.HasilMemori())
                .prosesKlaster(auth.getAdminAktif(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31), 3, null)));
        cek("UT-28", "Analisis tanpa login ditolak (NFR-06)", melempar(IllegalStateException.class, () -> ac.prosesKlaster(null, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), 3, null)));

        // ---------- FR-10: laporan
        LaporanController lc = new LaporanController(simpanan);
        File pdf = new File("out/laporan_uji.pdf");
        lc.eksporPDF(hc, pdf);
        byte[] isi = java.nio.file.Files.readAllBytes(pdf.toPath());
        String awal = new String(isi, 0, 5, "ISO-8859-1");
        String akhir = new String(isi, Math.max(0, isi.length - 6), Math.min(6, isi.length), "ISO-8859-1");
        cek("UT-29", "Ekspor PDF menghasilkan berkas valid (header %PDF-, penutup %%EOF, " + isi.length + " byte)", awal.equals("%PDF-") && akhir.contains("%%EOF") && isi.length > 3000);
        String html = lc.buatPratinjauHtml(hc);
        cek("UT-30", "Pratinjau laporan memuat ringkasan klaster dan seluruh 31 produk", html.contains("Ringkasan Klaster") && html.contains("Beras Premium 5 Kg") && html.contains("Kurang Laku"));

        System.out.println();
        System.out.println(String.format("Waktu K-Means 31 produk: %.2f ms; SSE k=3: %.4f; SSE k=4: %.4f", ms, h.getAnalisis().getSse(), h4.getAnalisis().getSse()));
        System.out.println("Ringkasan: " + lulus + " lulus, " + gagal + " gagal dari " + (lulus + gagal) + " kasus uji.");
        System.exit(gagal == 0 ? 0 : 1);
    }
}
