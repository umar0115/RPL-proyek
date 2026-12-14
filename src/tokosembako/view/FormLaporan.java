package tokosembako.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import tokosembako.controller.LaporanController;
import tokosembako.model.HasilAnalisis;

/** Pratinjau laporan, cetak, dan ekspor PDF (FR-10). */
public class FormLaporan extends JPanel {

    private static final long serialVersionUID = 1L;
    private final LaporanController kontrol;
    private final JEditorPane pratinjau = new JEditorPane("text/html", "<html><body><p>Belum ada hasil untuk dilaporkan.</p></body></html>");
    private HasilAnalisis hasil;

    public FormLaporan(LaporanController kontrol) {
        super(new BorderLayout(0, 8));
        this.kontrol = kontrol;
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        pratinjau.setEditable(false);
        JScrollPane sp = new JScrollPane(pratinjau);
        sp.setBorder(BorderFactory.createTitledBorder("Pratinjau Laporan"));
        JButton cetak = new JButton("Cetak Laporan");
        JButton ekspor = new JButton("Ekspor ke PDF");
        cetak.addActionListener(e -> cetak());
        ekspor.addActionListener(e -> ekspor());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(cetak);
        tombol.add(ekspor);
        add(sp, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
    }

    public void tampilkan(HasilAnalisis h) {
        this.hasil = h;
        pratinjau.setText(kontrol.buatPratinjauHtml(h));
        pratinjau.setCaretPosition(0);
    }

    private void cetak() {
        if (hasil == null) {
            JOptionPane.showMessageDialog(this, "Belum ada hasil untuk dicetak.");
            return;
        }
        try {
            kontrol.cetak(hasil);
            kontrol.catat(hasil.getAnalisis().getIdAnalisis(), "CETAK");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak: " + ex.getMessage(), "Cetak", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ekspor() {
        if (hasil == null) {
            JOptionPane.showMessageDialog(this, "Belum ada hasil untuk diekspor.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Berkas PDF (*.pdf)", "pdf"));
        fc.setSelectedFile(new File("laporan_hasil_klaster.pdf"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().toLowerCase().endsWith(".pdf")) {
                f = new File(f.getParentFile(), f.getName() + ".pdf");
            }
            try {
                kontrol.eksporPDF(hasil, f);
                kontrol.catat(hasil.getAnalisis().getIdAnalisis(), "PDF");
                JOptionPane.showMessageDialog(this, "Laporan berhasil diekspor ke:\n" + f.getAbsolutePath(), "Ekspor PDF", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor: " + ex.getMessage(), "Ekspor PDF", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
