package tokosembako.uji;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import tokosembako.controller.AnalisisController;
import tokosembako.controller.AuthController;
import tokosembako.controller.LaporanController;
import tokosembako.model.HasilAnalisis;
import tokosembako.view.FormLogin;
import tokosembako.view.FormUtama;

/** Menghasilkan tangkapan layar nyata dari form Swing (dijalankan di Xvfb) untuk dokumentasi. */
public class TangkapanLayar {

    static void simpan(Component c, String nama) throws Exception {
        final BufferedImage[] img = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> {
            Dimension d = c.getSize();
            img[0] = new BufferedImage(d.width, d.height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img[0].createGraphics();
            c.paint(g);
            g.dispose();
        });
        ImageIO.write(img[0], "png", new File("docs/screenshots/" + nama + ".png"));
        System.out.println("tersimpan " + nama + " " + img[0].getWidth() + "x" + img[0].getHeight());
    }

    public static void main(String[] args) throws Exception {
        for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(i.getName())) { UIManager.setLookAndFeel(i.getClassName()); }
        }
        final Memori.HasilMemori simpanan = new Memori.HasilMemori();
        final AuthController auth = new AuthController(new Memori.UserMemori());
        final AnalisisController ac = new AnalisisController(new Memori.PenjualanMemori(Memori.muatCsv("test/data/penjualan_2026-11.csv")), simpanan);
        final LaporanController lc = new LaporanController(simpanan);

        // 1. Form login (berisi contoh isian dan pesan salah)
        final FormLogin[] login = new FormLogin[1];
        SwingUtilities.invokeAndWait(() -> {
            login[0] = new FormLogin(auth, () -> { });
            login[0].getFieldUsername().setText("admin");
            login[0].getFieldPassword().setText("salahsekali");
            login[0].setVisible(true);
        });
        Thread.sleep(400);
        SwingUtilities.invokeAndWait(() -> login[0].getRootPane().getDefaultButton().doClick());
        Thread.sleep(1200);
        simpan(login[0].getContentPane(), "01_form_login_gagal");
        SwingUtilities.invokeAndWait(() -> { login[0].getFieldPassword().setText("admin123"); login[0].getLabelStatus().setText(" "); });
        simpan(login[0].getContentPane(), "02_form_login");
        SwingUtilities.invokeAndWait(() -> login[0].dispose());

        // 2. Login sungguhan lalu jendela utama
        auth.validasiLogin("admin", "admin123");
        final FormUtama[] utama = new FormUtama[1];
        SwingUtilities.invokeAndWait(() -> {
            utama[0] = new FormUtama(auth, ac, lc, () -> { });
            utama[0].setSize(1000, 720);
            utama[0].getFormAnalisis().setPeriode(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
            utama[0].setVisible(true);
        });
        Thread.sleep(500);
        simpan(utama[0].getContentPane(), "03_form_analisis_awal");

        final HasilAnalisis[] hasil = new HasilAnalisis[1];
        hasil[0] = ac.prosesKlaster(auth.getAdminAktif(), LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), 3, new AnalisisController.Log() {
            @Override public void catat(String p) { SwingUtilities.invokeLater(() -> utama[0].getFormAnalisis().tambahLog(p)); }
        });
        Thread.sleep(300);
        SwingUtilities.invokeAndWait(() -> utama[0].getFormAnalisis().setStatus("Selesai. Hasil ditampilkan pada tab Hasil Klaster."));
        simpan(utama[0].getContentPane(), "04_form_analisis_proses");

        SwingUtilities.invokeAndWait(() -> utama[0].hasilBaru(hasil[0]));
        Thread.sleep(400);
        simpan(utama[0].getContentPane(), "05_hasil_klaster_tabel");
        SwingUtilities.invokeAndWait(() -> utama[0].getFormHasil().pilihTab(1));
        Thread.sleep(400);
        simpan(utama[0].getContentPane(), "06_hasil_klaster_scatter");
        SwingUtilities.invokeAndWait(() -> utama[0].getTab().setSelectedIndex(2));
        Thread.sleep(500);
        simpan(utama[0].getContentPane(), "07_laporan_pratinjau");
        SwingUtilities.invokeAndWait(() -> utama[0].dispose());
        System.exit(0);
    }
}
