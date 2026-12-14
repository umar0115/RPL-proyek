package tokosembako.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import tokosembako.model.Analisis;
import tokosembako.model.DataProduk;
import tokosembako.model.HasilAnalisis;
import tokosembako.model.HasilKlaster;
import tokosembako.model.Klaster;

/**
 * Implementasi manual algoritma K-Means Clustering (tanpa pustaka machine learning, sesuai batasan 2.5 SRS).
 * Urutan pemakaian wajib: preprocessing -> filterProdukAktif -> normalisasi -> jalankan (NFR-04).
 * Inisialisasi centroid bersifat deterministik sehingga hasil konsisten pada data yang sama (NFR-08).
 */
public class KMeansService {

    public static final int K_BAWAAN = 3;
    public static final int MAKS_ITERASI_BAWAAN = 100;
    public static final String PESAN_BELUM_PREPROCESSING =
            "Klasterisasi ditolak: data belum melalui tahap preprocessing dan normalisasi.";

    private final int k;
    private final int maksIterasi;
    private boolean praprosesSelesai;
    private boolean ternormalisasi;

    public KMeansService(int k) {
        this(k, MAKS_ITERASI_BAWAAN);
    }

    public KMeansService(int k, int maksIterasi) {
        if (k < 2) {
            throw new IllegalArgumentException("Jumlah klaster (k) minimal 2.");
        }
        if (maksIterasi < 1) {
            throw new IllegalArgumentException("Maksimum iterasi minimal 1.");
        }
        this.k = k;
        this.maksIterasi = maksIterasi;
    }

    /** FR-03: membuang data kosong, negatif, dan duplikat (berdasarkan kode produk). */
    public List<DataProduk> preprocessing(List<DataProduk> mentah) {
        List<DataProduk> bersih = new ArrayList<>();
        Set<String> sudahAda = new HashSet<>();
        for (DataProduk d : mentah) {
            if (d == null || kosong(d.getKodeProduk()) || kosong(d.getNamaProduk())
                    || d.getJumlahTerjual() == null || d.getSisaStok() == null
                    || d.getJumlahTerjual() < 0 || d.getSisaStok() < 0) {
                continue;
            }
            String kunci = d.getKodeProduk().trim().toUpperCase();
            if (!sudahAda.add(kunci)) {
                continue;
            }
            DataProduk salinan = d.salin();
            salinan.setKodeProduk(d.getKodeProduk().trim());
            salinan.setNamaProduk(d.getNamaProduk().trim());
            bersih.add(salinan);
        }
        praprosesSelesai = true;
        ternormalisasi = false;
        return bersih;
    }

    /** NFR-10: hanya produk yang benar-benar terjual pada periode terpilih yang dianalisis. */
    public List<DataProduk> filterProdukAktif(List<DataProduk> data) {
        periksaPraproses();
        List<DataProduk> aktif = new ArrayList<>();
        for (DataProduk d : data) {
            if (d.getJumlahTerjual() > 0) {
                aktif.add(d);
            }
        }
        return aktif;
    }

    /** FR-04: normalisasi min-max jumlah terjual dan sisa stok ke rentang 0-1. */
    public void normalisasi(List<DataProduk> data) {
        periksaPraproses();
        if (data.isEmpty()) {
            throw new IllegalArgumentException("Tidak ada data untuk dinormalisasi.");
        }
        int minT = Integer.MAX_VALUE, maxT = Integer.MIN_VALUE, minS = Integer.MAX_VALUE, maxS = Integer.MIN_VALUE;
        for (DataProduk d : data) {
            minT = Math.min(minT, d.getJumlahTerjual());
            maxT = Math.max(maxT, d.getJumlahTerjual());
            minS = Math.min(minS, d.getSisaStok());
            maxS = Math.max(maxS, d.getSisaStok());
        }
        for (DataProduk d : data) {
            d.setX(maxT == minT ? 0.0 : (d.getJumlahTerjual() - minT) / (double) (maxT - minT));
            d.setY(maxS == minS ? 0.0 : (d.getSisaStok() - minS) / (double) (maxS - minS));
        }
        ternormalisasi = true;
    }

    /** FR-06 dan FR-07: K-Means iteratif hingga tidak ada produk yang berpindah klaster. */
    public HasilAnalisis jalankan(List<DataProduk> data) {
        if (!ternormalisasi) {
            throw new IllegalStateException(PESAN_BELUM_PREPROCESSING);
        }
        int n = data.size();
        if (n < k) {
            throw new IllegalArgumentException("Jumlah produk (" + n + ") lebih sedikit daripada jumlah klaster k (" + k + ").");
        }
        double[][] titik = new double[n][2];
        for (int i = 0; i < n; i++) {
            titik[i][0] = data.get(i).getX();
            titik[i][1] = data.get(i).getY();
        }
        double[][] pusat = inisialisasiCentroid(data, titik);
        int[] label = new int[n];
        Arrays.fill(label, -1);

        int iterasi = 0;
        boolean berubah = true;
        while (berubah && iterasi < maksIterasi) {
            berubah = false;
            iterasi++;
            for (int i = 0; i < n; i++) {
                int terdekat = klasterTerdekat(titik[i], pusat);
                if (terdekat != label[i]) {
                    label[i] = terdekat;
                    berubah = true;
                }
            }
            if (berubah) {
                updateCentroid(titik, label, pusat);
            }
        }
        return susunHasil(data, titik, label, pusat, iterasi);
    }

    /** Jarak Euclidean dua titik. */
    public static double hitungJarakEuclidean(double[] a, double[] b) {
        double jumlah = 0;
        for (int i = 0; i < a.length; i++) {
            double selisih = a[i] - b[i];
            jumlah += selisih * selisih;
        }
        return Math.sqrt(jumlah);
    }

    /** Menghitung ulang titik pusat = rata-rata anggota; klaster kosong diisi titik terjauh. */
    void updateCentroid(double[][] titik, int[] label, double[][] pusat) {
        int n = titik.length;
        int[] jumlah = new int[k];
        for (int i = 0; i < n; i++) {
            jumlah[label[i]]++;
        }
        for (int c = 0; c < k; c++) {
            if (jumlah[c] == 0) {
                int terjauh = -1;
                double jarakMaks = -1;
                for (int i = 0; i < n; i++) {
                    if (jumlah[label[i]] > 1) {
                        double j = hitungJarakEuclidean(titik[i], pusat[label[i]]);
                        if (j > jarakMaks) {
                            jarakMaks = j;
                            terjauh = i;
                        }
                    }
                }
                if (terjauh >= 0) {
                    jumlah[label[terjauh]]--;
                    label[terjauh] = c;
                    jumlah[c] = 1;
                }
            }
        }
        double[][] jumlahKoord = new double[k][2];
        for (int i = 0; i < n; i++) {
            jumlahKoord[label[i]][0] += titik[i][0];
            jumlahKoord[label[i]][1] += titik[i][1];
        }
        for (int c = 0; c < k; c++) {
            if (jumlah[c] > 0) {
                pusat[c][0] = jumlahKoord[c][0] / jumlah[c];
                pusat[c][1] = jumlahKoord[c][1] / jumlah[c];
            }
        }
    }

    private int klasterTerdekat(double[] titik, double[][] pusat) {
        int terdekat = 0;
        double jarakMin = Double.MAX_VALUE;
        for (int c = 0; c < pusat.length; c++) {
            double j = hitungJarakEuclidean(titik, pusat[c]);
            if (j < jarakMin) {
                jarakMin = j;
                terdekat = c;
            }
        }
        return terdekat;
    }

    /** Centroid awal diambil merata dari data yang diurutkan menurut penjualan (deterministik). */
    private double[][] inisialisasiCentroid(final List<DataProduk> data, final double[][] titik) {
        int n = titik.length;
        List<Integer> urut = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            urut.add(i);
        }
        Collections.sort(urut, new Comparator<Integer>() {
            @Override
            public int compare(Integer a, Integer b) {
                int c = Double.compare(titik[a][0], titik[b][0]);
                if (c == 0) {
                    c = Double.compare(titik[a][1], titik[b][1]);
                }
                if (c == 0) {
                    c = data.get(a).getKodeProduk().compareTo(data.get(b).getKodeProduk());
                }
                return c;
            }
        });
        double[][] pusat = new double[k][];
        for (int j = 0; j < k; j++) {
            int posisi = (int) Math.round(j * (n - 1.0) / (k - 1));
            int dipilih = -1;
            for (int s = posisi; s < n && dipilih < 0; s++) {
                if (koordinatBaru(titik[urut.get(s)], pusat, j)) {
                    dipilih = urut.get(s);
                }
            }
            for (int s = posisi - 1; s >= 0 && dipilih < 0; s--) {
                if (koordinatBaru(titik[urut.get(s)], pusat, j)) {
                    dipilih = urut.get(s);
                }
            }
            if (dipilih < 0) {
                throw new IllegalArgumentException("Variasi data tidak cukup untuk membentuk " + k + " klaster.");
            }
            pusat[j] = new double[]{titik[dipilih][0], titik[dipilih][1]};
        }
        return pusat;
    }

    private boolean koordinatBaru(double[] t, double[][] pusat, int sampai) {
        for (int j = 0; j < sampai; j++) {
            if (pusat[j][0] == t[0] && pusat[j][1] == t[1]) {
                return false;
            }
        }
        return true;
    }

    private HasilAnalisis susunHasil(List<DataProduk> data, double[][] titik, int[] label, double[][] pusat, int iterasi) {
        int n = titik.length;
        final double[][] p = pusat;
        List<Integer> urutKlaster = new ArrayList<>();
        for (int c = 0; c < k; c++) {
            urutKlaster.add(c);
        }
        Collections.sort(urutKlaster, new Comparator<Integer>() {
            @Override
            public int compare(Integer a, Integer b) {
                int h = Double.compare(p[b][0], p[a][0]);
                return h != 0 ? h : Double.compare(p[a][1], p[b][1]);
            }
        });
        int[] nomorBaru = new int[k];
        for (int rank = 0; rank < k; rank++) {
            nomorBaru[urutKlaster.get(rank)] = rank + 1;
        }

        double[] sumT = new double[k];
        double[] sumS = new double[k];
        int[] jumlah = new int[k];
        double sse = 0;
        for (int i = 0; i < n; i++) {
            int c = label[i];
            sumT[c] += data.get(i).getJumlahTerjual();
            sumS[c] += data.get(i).getSisaStok();
            jumlah[c]++;
            double j = hitungJarakEuclidean(titik[i], pusat[c]);
            sse += j * j;
        }

        HasilAnalisis hasil = new HasilAnalisis();
        Klaster[] klasterBaru = new Klaster[k];
        for (int rank = 0; rank < k; rank++) {
            int c = urutKlaster.get(rank);
            Klaster kl = new Klaster();
            kl.setNomor(rank + 1);
            kl.setNamaKlaster(namaKlaster(rank));
            kl.setCentroidTerjual(pusat[c][0]);
            kl.setCentroidStok(pusat[c][1]);
            kl.setJumlahAnggota(jumlah[c]);
            kl.setRataTerjual(jumlah[c] == 0 ? 0 : sumT[c] / jumlah[c]);
            kl.setRataStok(jumlah[c] == 0 ? 0 : sumS[c] / jumlah[c]);
            klasterBaru[c] = kl;
            hasil.getKlaster().add(kl);
        }
        for (int i = 0; i < n; i++) {
            DataProduk d = data.get(i);
            HasilKlaster h = new HasilKlaster();
            h.setKodeProduk(d.getKodeProduk());
            h.setNamaProduk(d.getNamaProduk());
            h.setJumlahTerjual(d.getJumlahTerjual());
            h.setSisaStok(d.getSisaStok());
            h.setX(d.getX());
            h.setY(d.getY());
            h.setNomorKlaster(nomorBaru[label[i]]);
            h.setNamaKlaster(klasterBaru[label[i]].getNamaKlaster());
            hasil.getHasil().add(h);
        }
        Collections.sort(hasil.getHasil(), new Comparator<HasilKlaster>() {
            @Override
            public int compare(HasilKlaster a, HasilKlaster b) {
                int c = Integer.compare(a.getNomorKlaster(), b.getNomorKlaster());
                if (c == 0) {
                    c = Integer.compare(b.getJumlahTerjual(), a.getJumlahTerjual());
                }
                return c != 0 ? c : a.getKodeProduk().compareTo(b.getKodeProduk());
            }
        });

        Analisis a = hasil.getAnalisis();
        a.setJumlahK(k);
        a.setIterasi(iterasi);
        a.setJumlahProduk(n);
        a.setSse(sse);
        return hasil;
    }

    /** Peringkat 0 = penjualan tertinggi. */
    private String namaKlaster(int peringkat) {
        if (peringkat == 0) {
            return "Laris";
        }
        if (peringkat == k - 1) {
            return "Kurang Laku";
        }
        return k == 3 ? "Sedang" : "Sedang " + peringkat;
    }

    private void periksaPraproses() {
        if (!praprosesSelesai) {
            throw new IllegalStateException(PESAN_BELUM_PREPROCESSING);
        }
    }

    private static boolean kosong(String s) {
        return s == null || s.trim().isEmpty();
    }

    public int getK() {
        return k;
    }
}
