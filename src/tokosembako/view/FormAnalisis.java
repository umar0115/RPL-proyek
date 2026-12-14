package tokosembako.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import tokosembako.config.Koneksi;
import tokosembako.controller.AnalisisController;
import tokosembako.controller.AuthController;
import tokosembako.exception.DataKosongException;
import tokosembako.model.HasilAnalisis;
import tokosembako.service.KMeansService;

/** Form pemilihan periode data dan jumlah klaster (k), lalu menjalankan K-Means (FR-02, FR-05, FR-06). */
public class FormAnalisis extends JPanel {

    private static final long serialVersionUID = 1L;
    private final AnalisisController kontrol;
    private final AuthController auth;
    private final HasilListener pendengar;
    private final JSpinner spinAwal = new JSpinner(new SpinnerDateModel());
    private final JSpinner spinAkhir = new JSpinner(new SpinnerDateModel());
    private final JSpinner spinK;
    private final JButton tombolProses = new JButton("Proses K-Means");
    private final JTextArea areaLog = new JTextArea(9, 50);
    private final JLabel labelStatus = new JLabel(" ");

    public FormAnalisis(AnalisisController kontrol, AuthController auth, HasilListener pendengar) {
        super(new BorderLayout(0, 10));
        this.kontrol = kontrol;
        this.auth = auth;
        this.pendengar = pendengar;
        int kBawaan = Koneksi.getInt("kmeans.k.bawaan", KMeansService.K_BAWAAN);
        spinK = new JSpinner(new SpinnerNumberModel(kBawaan, 2, 10, 1));
        spinAwal.setEditor(new JSpinner.DateEditor(spinAwal, "yyyy-MM-dd"));
        spinAkhir.setEditor(new JSpinner.DateEditor(spinAkhir, "yyyy-MM-dd"));
        LocalDate bulanLalu = LocalDate.now().minusMonths(1);
        setPeriode(bulanLalu.withDayOfMonth(1), bulanLalu.withDayOfMonth(bulanLalu.lengthOfMonth()));
        susunTampilan();
    }

    private void susunTampilan() {
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JPanel parameter = new JPanel(new GridBagLayout());
        parameter.setBorder(BorderFactory.createTitledBorder("Parameter Analisis"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0;
        parameter.add(new JLabel("Periode awal"), c);
        c.gridx = 1;
        parameter.add(spinAwal, c);
        c.gridx = 0; c.gridy = 1;
        parameter.add(new JLabel("Periode akhir"), c);
        c.gridx = 1;
        parameter.add(spinAkhir, c);
        c.gridx = 0; c.gridy = 2;
        parameter.add(new JLabel("Jumlah klaster (k)"), c);
        c.gridx = 1;
        parameter.add(spinK, c);
        JLabel catatan = new JLabel("Nilai bawaan k = 3 (Laris, Sedang, Kurang Laku); dapat diubah pada config.properties.");
        catatan.setFont(catatan.getFont().deriveFont(Font.ITALIC, 11f));
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        parameter.add(catatan, c);
        c.gridy = 4; c.anchor = GridBagConstraints.CENTER; c.insets = new Insets(10, 8, 8, 8);
        parameter.add(tombolProses, c);

        areaLog.setEditable(false);
        areaLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel log = new JPanel(new BorderLayout());
        log.setBorder(BorderFactory.createTitledBorder("Tahapan Proses"));
        log.add(new JScrollPane(areaLog), BorderLayout.CENTER);

        add(parameter, BorderLayout.NORTH);
        add(log, BorderLayout.CENTER);
        add(labelStatus, BorderLayout.SOUTH);
        tombolProses.addActionListener(e -> mulaiProses());
    }

    public void setPeriode(LocalDate awal, LocalDate akhir) {
        spinAwal.setValue(Date.from(awal.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        spinAkhir.setValue(Date.from(akhir.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    private static LocalDate keTanggal(Object nilai) {
        return ((Date) nilai).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public void tambahLog(String pesan) {
        areaLog.append(pesan + "\n");
    }

    public void setStatus(String pesan) {
        labelStatus.setText(pesan);
    }

    private void mulaiProses() {
        areaLog.setText("");
        labelStatus.setText("Memproses...");
        tombolProses.setEnabled(false);
        final LocalDate awal = keTanggal(spinAwal.getValue());
        final LocalDate akhir = keTanggal(spinAkhir.getValue());
        final int k = (Integer) spinK.getValue();
        new SwingWorker<HasilAnalisis, String>() {
            @Override
            protected HasilAnalisis doInBackground() throws Exception {
                return kontrol.prosesKlaster(auth.getAdminAktif(), awal, akhir, k, new AnalisisController.Log() {
                    @Override
                    public void catat(String pesan) {
                        publish(pesan);
                    }
                });
            }

            @Override
            protected void process(List<String> pesan) {
                for (String p : pesan) {
                    tambahLog(p);
                }
            }

            @Override
            protected void done() {
                tombolProses.setEnabled(true);
                try {
                    HasilAnalisis h = get();
                    labelStatus.setText("Selesai. Hasil ditampilkan pada tab Hasil Klaster.");
                    pendengar.hasilBaru(h);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable sebab = ex.getCause();
                    labelStatus.setText("Proses dibatalkan.");
                    int jenis = sebab instanceof DataKosongException ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE;
                    JOptionPane.showMessageDialog(FormAnalisis.this, sebab.getMessage(), "Analisis tidak dapat dijalankan", jenis);
                }
            }
        }.execute();
    }
}
