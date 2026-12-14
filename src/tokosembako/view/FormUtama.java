package tokosembako.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import tokosembako.controller.AnalisisController;
import tokosembako.controller.AuthController;
import tokosembako.controller.LaporanController;
import tokosembako.model.HasilAnalisis;

/** Jendela utama modul data mining: hanya dapat dibuka setelah login (NFR-06). */
public class FormUtama extends JFrame implements HasilListener {

    private static final long serialVersionUID = 1L;
    private final JTabbedPane tab = new JTabbedPane();
    private final FormAnalisis formAnalisis;
    private final FormHasilKlaster formHasil;
    private final FormLaporan formLaporan;

    public FormUtama(AuthController auth, AnalisisController analisis, LaporanController laporan, Runnable setelahLogout) {
        super("Modul Data Mining Persediaan Stok - Tokosembako");
        if (!auth.sudahLogin()) {
            throw new IllegalStateException("Akses ditolak: admin belum login.");
        }
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        formAnalisis = new FormAnalisis(analisis, auth, this);
        formHasil = new FormHasilKlaster(analisis, this);
        formLaporan = new FormLaporan(laporan);
        tab.addTab("Analisis K-Means", formAnalisis);
        tab.addTab("Hasil Klaster", formHasil);
        tab.addTab("Cetak Laporan", formLaporan);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(0x1F3864));
        bar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JLabel judul = new JLabel("Toko Sembako Berkah Jaya  |  Data Mining Persediaan Stok");
        judul.setForeground(Color.WHITE);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        JLabel pengguna = new JLabel("Login sebagai: " + auth.getAdminAktif().getNama());
        pengguna.setForeground(Color.WHITE);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            auth.logout();
            dispose();
            setelahLogout.run();
        });
        kanan.add(pengguna);
        kanan.add(logout);
        bar.add(judul, BorderLayout.WEST);
        bar.add(kanan, BorderLayout.EAST);

        getContentPane().add(bar, BorderLayout.NORTH);
        getContentPane().add(tab, BorderLayout.CENTER);
        setPreferredSize(new Dimension(1000, 720));
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void hasilBaru(HasilAnalisis hasil) {
        formHasil.tampilkan(hasil);
        formLaporan.tampilkan(hasil);
        tab.setSelectedComponent(formHasil);
    }

    public JTabbedPane getTab() { return tab; }
    public FormAnalisis getFormAnalisis() { return formAnalisis; }
    public FormHasilKlaster getFormHasil() { return formHasil; }
    public FormLaporan getFormLaporan() { return formLaporan; }
}
