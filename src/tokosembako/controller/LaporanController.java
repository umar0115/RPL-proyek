package tokosembako.controller;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import tokosembako.dao.HasilKlasterDAO;
import tokosembako.model.Analisis;
import tokosembako.model.HasilAnalisis;
import tokosembako.model.HasilKlaster;
import tokosembako.model.Klaster;
import tokosembako.util.PdfWriter;

/** FR-10 dan bagian 6 SRS: pratinjau, cetak, dan ekspor laporan hasil pengelompokan ke PDF. */
public class LaporanController {

    public static final float[][] PALET = {
        {0.12f, 0.47f, 0.71f}, {1.00f, 0.50f, 0.05f}, {0.17f, 0.63f, 0.17f},
        {0.84f, 0.15f, 0.16f}, {0.58f, 0.40f, 0.74f}, {0.55f, 0.34f, 0.29f}};
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    static final String CATATAN = "Hasil pengelompokan bersifat rekomendasi; keputusan akhir pengadaan stok berada di tangan pemilik toko.";

    private final HasilKlasterDAO hasilDAO;

    public LaporanController(HasilKlasterDAO hasilDAO) {
        this.hasilDAO = hasilDAO;
    }

    // ---------------------------------------------------------------- pratinjau (HTML untuk JEditorPane)
    public String buatPratinjauHtml(HasilAnalisis h) {
        Analisis a = h.getAnalisis();
        StringBuilder s = new StringBuilder("<html><body style='font-family:SansSerif;font-size:11px'>");
        s.append("<h2 align='center'>LAPORAN HASIL PENGELOMPOKAN PRODUK</h2>");
        s.append("<p align='center'>Toko Sembako Berkah Jaya &mdash; Metode K-Means Clustering</p><hr>");
        s.append("<table cellpadding='2'>");
        s.append(baris("Periode data", a.getPeriodeAwal().format(TGL) + " s.d. " + a.getPeriodeAkhir().format(TGL)));
        s.append(baris("Jumlah klaster (k)", String.valueOf(a.getJumlahK())));
        s.append(baris("Jumlah produk dianalisis", String.valueOf(a.getJumlahProduk())));
        s.append(baris("Iterasi sampai konvergen", String.valueOf(a.getIterasi())));
        s.append(baris("Diproses pada", a.getTanggalProses().format(WAKTU)));
        s.append("</table><h3>Ringkasan Klaster</h3>");
        s.append("<table border='1' cellpadding='4' cellspacing='0'><tr bgcolor='#D9E2F3'><th>Klaster</th><th>Jumlah Produk</th>")
                .append("<th>Rata-rata Terjual</th><th>Rata-rata Sisa Stok</th><th>Rekomendasi</th></tr>");
        for (Klaster k : h.getKlaster()) {
            s.append("<tr><td>").append(esc(k.getNamaKlaster())).append("</td><td align='right'>").append(k.getJumlahAnggota())
                    .append("</td><td align='right'>").append(String.format(Locale.US, "%.1f", k.getRataTerjual()))
                    .append("</td><td align='right'>").append(String.format(Locale.US, "%.1f", k.getRataStok()))
                    .append("</td><td>").append(esc(k.getRekomendasi())).append("</td></tr>");
        }
        s.append("</table><h3>Daftar Produk per Klaster</h3>");
        s.append("<table border='1' cellpadding='3' cellspacing='0'><tr bgcolor='#D9E2F3'><th>No</th><th>Kode</th><th>Nama Produk</th>")
                .append("<th>Terjual</th><th>Sisa Stok</th><th>Klaster</th></tr>");
        int no = 1;
        for (HasilKlaster r : h.getHasil()) {
            s.append("<tr><td align='right'>").append(no++).append("</td><td>").append(esc(r.getKodeProduk())).append("</td><td>")
                    .append(esc(r.getNamaProduk())).append("</td><td align='right'>").append(r.getJumlahTerjual())
                    .append("</td><td align='right'>").append(r.getSisaStok()).append("</td><td>")
                    .append(esc(r.getNamaKlaster())).append("</td></tr>");
        }
        s.append("</table><p><i>").append(CATATAN).append("</i></p></body></html>");
        return s.toString();
    }

    private static String baris(String label, String nilai) {
        return "<tr><td>" + label + "</td><td>: " + esc(nilai) + "</td></tr>";
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ---------------------------------------------------------------- ekspor PDF
    public File eksporPDF(HasilAnalisis h, File tujuan) throws IOException {
        PdfWriter pdf = new PdfWriter();
        Analisis a = h.getAnalisis();
        final float kiri = 50f;
        int nomorHalaman = pdf.halamanBaru();
        footer(pdf, nomorHalaman);
        float y = 790;
        pdf.teks(kiri, y, 15, true, "LAPORAN HASIL PENGELOMPOKAN PRODUK");
        y -= 17;
        pdf.teks(kiri, y, 10, false, "Toko Sembako Berkah Jaya - Metode K-Means Clustering");
        y -= 10;
        pdf.garis(kiri, y, PdfWriter.LEBAR - kiri, y, 1f, 0.2f, 0.2f, 0.2f);
        y -= 18;
        String[][] info = {
            {"Periode data", a.getPeriodeAwal().format(TGL) + " s.d. " + a.getPeriodeAkhir().format(TGL)},
            {"Jumlah klaster (k)", String.valueOf(a.getJumlahK())},
            {"Jumlah produk dianalisis", String.valueOf(a.getJumlahProduk())},
            {"Iterasi sampai konvergen", String.valueOf(a.getIterasi())},
            {"Diproses pada", a.getTanggalProses().format(WAKTU)}};
        for (String[] baris : info) {
            pdf.teks(kiri, y, 10, false, baris[0]);
            pdf.teks(kiri + 150, y, 10, false, ": " + baris[1]);
            y -= 14;
        }
        y -= 8;
        pdf.teks(kiri, y, 11, true, "Ringkasan Klaster");
        y -= 20;
        float[] kolom = {kiri, kiri + 75, kiri + 135, kiri + 215, kiri + 300, PdfWriter.LEBAR - kiri};
        String[] judul = {"Klaster", "Jml Produk", "Rata2 Terjual", "Rata2 Sisa Stok", "Rekomendasi"};
        tabelBaris(pdf, kolom, y, judul, true, null);
        y -= 16;
        for (Klaster k : h.getKlaster()) {
            tabelBaris(pdf, kolom, y, new String[]{k.getNamaKlaster(), String.valueOf(k.getJumlahAnggota()),
                String.format(Locale.US, "%.1f", k.getRataTerjual()), String.format(Locale.US, "%.1f", k.getRataStok()),
                k.getRekomendasi()}, false, warna(k.getNomor()));
            y -= 16;
        }
        y -= 14;
        pdf.teks(kiri, y, 11, true, "Daftar Produk per Klaster");
        y -= 20;
        float[] kol2 = {kiri, kiri + 28, kiri + 88, kiri + 300, kiri + 355, kiri + 415};
        String[] judul2 = {"No", "Kode", "Nama Produk", "Terjual", "Sisa Stok", "Klaster"};
        float[] kol2Akhir = {kol2[0], kol2[1], kol2[2], kol2[3], kol2[4], kol2[5], PdfWriter.LEBAR - kiri};
        tabelBaris(pdf, kol2Akhir, y, judul2, true, null);
        y -= 16;
        int no = 1;
        for (HasilKlaster r : h.getHasil()) {
            if (y < 80) {
                nomorHalaman = pdf.halamanBaru();
                footer(pdf, nomorHalaman);
                y = 800;
                tabelBaris(pdf, kol2Akhir, y, judul2, true, null);
                y -= 16;
            }
            tabelBaris(pdf, kol2Akhir, y, new String[]{String.valueOf(no++), r.getKodeProduk(), r.getNamaProduk(),
                String.valueOf(r.getJumlahTerjual()), String.valueOf(r.getSisaStok()), r.getNamaKlaster()}, false, warna(r.getNomorKlaster()));
            y -= 16;
        }
        // halaman grafik scatter plot
        nomorHalaman = pdf.halamanBaru();
        footer(pdf, nomorHalaman);
        gambarScatter(pdf, h, kiri, 790);
        OutputStream out = new FileOutputStream(tujuan);
        try {
            pdf.simpan(out);
        } finally {
            out.close();
        }
        return tujuan;
    }

    private void footer(PdfWriter pdf, int nomor) {
        pdf.garis(50, 52, PdfWriter.LEBAR - 50, 52, 0.5f, 0.6f, 0.6f, 0.6f);
        pdf.teks(50, 40, 8, false, CATATAN);
        pdf.teks(PdfWriter.LEBAR - 50 - 50, 28, 8, false, "Halaman " + nomor);
    }

    private void tabelBaris(PdfWriter pdf, float[] kolom, float y, String[] sel, boolean judul, float[] warnaKlaster) {
        if (judul) {
            pdf.kotakIsi(kolom[0], y - 4, kolom[kolom.length - 1] - kolom[0], 15, 0.85f, 0.89f, 0.95f);
        }
        for (int i = 0; i < sel.length; i++) {
            String teks = potong(sel[i], (int) ((kolom[i + 1] - kolom[i]) / 4.6f));
            boolean kolomKlaster = !judul && warnaKlaster != null && (i == sel.length - 1 && sel.length == 6 || i == 0 && sel.length == 5);
            if (kolomKlaster) {
                pdf.teksBerwarna(kolom[i] + 3, y, 9, true, warnaKlaster[0], warnaKlaster[1], warnaKlaster[2], teks);
            } else {
                pdf.teks(kolom[i] + 3, y, 9, judul, teks);
            }
        }
        pdf.garis(kolom[0], y - 4, kolom[kolom.length - 1], y - 4, 0.3f, 0.7f, 0.7f, 0.7f);
    }

    private static String potong(String s, int maks) {
        return s.length() <= maks ? s : s.substring(0, Math.max(1, maks - 1)) + ".";
    }

    private static float[] warna(int nomorKlaster) {
        return PALET[(nomorKlaster - 1) % PALET.length];
    }

    private void gambarScatter(PdfWriter pdf, HasilAnalisis h, float kiri, float atas) {
        pdf.teks(kiri, atas, 13, true, "Grafik Scatter Plot Hasil Klaster");
        float px = kiri + 45, py = atas - 410, pw = 440, ph = 340;
        int maxT = 1, maxS = 1;
        for (HasilKlaster r : h.getHasil()) {
            maxT = Math.max(maxT, r.getJumlahTerjual());
            maxS = Math.max(maxS, r.getSisaStok());
        }
        double batasX = bulatkan(maxT), batasY = bulatkan(maxS);
        for (int i = 0; i <= 5; i++) {
            float gx = px + pw * i / 5f, gy = py + ph * i / 5f;
            pdf.garis(gx, py, gx, py + ph, 0.3f, 0.85f, 0.85f, 0.85f);
            pdf.garis(px, gy, px + pw, gy, 0.3f, 0.85f, 0.85f, 0.85f);
            pdf.teks(gx - 8, py - 13, 8, false, String.valueOf((int) Math.round(batasX * i / 5)));
            pdf.teks(px - 30, gy - 3, 8, false, String.valueOf((int) Math.round(batasY * i / 5)));
        }
        pdf.kotakGaris(px, py, pw, ph, 0.8f);
        pdf.teks(px + pw / 2 - 45, py - 30, 9, true, "Jumlah Terjual (unit)");
        pdf.teks(kiri - 5, py + ph + 8, 9, true, "Sisa Stok (unit)");
        for (HasilKlaster r : h.getHasil()) {
            float[] w = warna(r.getNomorKlaster());
            float cx = px + (float) (r.getJumlahTerjual() / batasX * pw);
            float cy = py + (float) (r.getSisaStok() / batasY * ph);
            pdf.kotakIsi(cx - 3, cy - 3, 6, 6, w[0], w[1], w[2]);
        }
        for (Klaster k : h.getKlaster()) {
            float cx = px + (float) (k.getRataTerjual() / batasX * pw);
            float cy = py + (float) (k.getRataStok() / batasY * ph);
            pdf.garis(cx - 6, cy - 6, cx + 6, cy + 6, 2f, 0, 0, 0);
            pdf.garis(cx - 6, cy + 6, cx + 6, cy - 6, 2f, 0, 0, 0);
        }
        float ly = py - 55;
        float lx = px;
        for (Klaster k : h.getKlaster()) {
            float[] w = warna(k.getNomor());
            pdf.kotakIsi(lx, ly, 8, 8, w[0], w[1], w[2]);
            String label = k.getNamaKlaster() + " (" + k.getJumlahAnggota() + ")";
            pdf.teks(lx + 12, ly, 9, false, label);
            lx += 20 + label.length() * 5f;
        }
        pdf.garis(lx, ly - 1, lx + 8, ly + 9, 1.5f, 0, 0, 0);
        pdf.garis(lx, ly + 9, lx + 8, ly - 1, 1.5f, 0, 0, 0);
        pdf.teks(lx + 12, ly, 9, false, "Centroid");
    }

    static double bulatkan(int maks) {
        double pangkat = Math.pow(10, Math.floor(Math.log10(maks)));
        double[] langkah = {1, 2, 2.5, 5, 10};
        for (double l : langkah) {
            double batas = l * pangkat;
            if (batas >= maks) {
                return batas;
            }
        }
        return 10 * pangkat;
    }

    // ---------------------------------------------------------------- cetak ke printer
    public void cetak(HasilAnalisis h) throws PrinterException {
        final List<String> baris = buatBarisTeks(h);
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Laporan Hasil Pengelompokan");
        job.setPrintable(new Printable() {
            @Override
            public int print(Graphics g, PageFormat pf, int halaman) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 9));
                FontMetrics fm = g2.getFontMetrics();
                int tinggiBaris = fm.getHeight();
                int perHalaman = (int) (pf.getImageableHeight() / tinggiBaris);
                int mulai = halaman * perHalaman;
                if (mulai >= baris.size()) {
                    return NO_SUCH_PAGE;
                }
                g2.translate(pf.getImageableX(), pf.getImageableY());
                for (int i = 0; i < perHalaman && mulai + i < baris.size(); i++) {
                    g2.drawString(baris.get(mulai + i), 0, (i + 1) * tinggiBaris);
                }
                return PAGE_EXISTS;
            }
        });
        if (job.printDialog()) {
            job.print();
        }
    }

    List<String> buatBarisTeks(HasilAnalisis h) {
        Analisis a = h.getAnalisis();
        List<String> b = new ArrayList<>();
        b.add("LAPORAN HASIL PENGELOMPOKAN PRODUK");
        b.add("Toko Sembako Berkah Jaya - Metode K-Means Clustering");
        b.add("");
        b.add("Periode data       : " + a.getPeriodeAwal().format(TGL) + " s.d. " + a.getPeriodeAkhir().format(TGL));
        b.add("Jumlah klaster (k) : " + a.getJumlahK());
        b.add("Jumlah produk      : " + a.getJumlahProduk());
        b.add("Diproses pada      : " + a.getTanggalProses().format(WAKTU));
        b.add("");
        b.add(String.format(Locale.US, "%-14s %8s %14s %16s", "Klaster", "Produk", "Rata2 Terjual", "Rata2 Sisa Stok"));
        for (Klaster k : h.getKlaster()) {
            b.add(String.format(Locale.US, "%-14s %8d %14.1f %16.1f", k.getNamaKlaster(), k.getJumlahAnggota(), k.getRataTerjual(), k.getRataStok()));
        }
        b.add("");
        b.add(String.format(Locale.US, "%-4s %-8s %-28s %8s %10s  %s", "No", "Kode", "Nama Produk", "Terjual", "Sisa Stok", "Klaster"));
        int no = 1;
        for (HasilKlaster r : h.getHasil()) {
            b.add(String.format(Locale.US, "%-4d %-8s %-28s %8d %10d  %s", no++, r.getKodeProduk(),
                    potong(r.getNamaProduk(), 28), r.getJumlahTerjual(), r.getSisaStok(), r.getNamaKlaster()));
        }
        b.add("");
        b.add(CATATAN);
        return b;
    }

    public void catat(int idAnalisis, String format) {
        try {
            hasilDAO.catatLaporan(idAnalisis, format);
        } catch (Exception e) {
            System.err.println("Gagal mencatat laporan: " + e.getMessage());
        }
    }
}
