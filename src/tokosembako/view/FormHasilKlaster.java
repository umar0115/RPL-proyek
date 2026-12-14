package tokosembako.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import tokosembako.controller.AnalisisController;
import tokosembako.model.HasilAnalisis;
import tokosembako.model.HasilKlaster;
import tokosembako.model.Klaster;

/** Menampilkan hasil klaster dalam tabel (FR-08) dan scatter plot (FR-09). */
public class FormHasilKlaster extends JPanel {

    private static final long serialVersionUID = 1L;
    private final AnalisisController kontrol;
    private final HasilListener pendengar;
    private final JLabel labelInfo = new JLabel("Belum ada hasil. Jalankan analisis atau muat hasil terakhir.");
    private final DefaultTableModel modelRingkasan = tabelModel("Klaster", "Jumlah Produk", "Rata-rata Terjual", "Rata-rata Sisa Stok", "Rekomendasi");
    private final DefaultTableModel modelHasil = tabelModel("No", "Kode", "Nama Produk", "Jumlah Terjual", "Sisa Stok", "Klaster");
    private final JTable tabelHasil = new JTable(modelHasil);
    private final JTable tabelRingkasan = new JTable(modelRingkasan);
    private final ScatterPlotPanel grafik = new ScatterPlotPanel();
    private final JTabbedPane tab = new JTabbedPane();

    public FormHasilKlaster(AnalisisController kontrol, HasilListener pendengar) {
        super(new BorderLayout(0, 8));
        this.kontrol = kontrol;
        this.pendengar = pendengar;
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JButton muat = new JButton("Muat Hasil Terakhir dari Basis Data");
        muat.addActionListener(e -> muatTerakhir());
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(labelInfo, BorderLayout.CENTER);
        atas.add(muat, BorderLayout.EAST);

        tabelRingkasan.setRowHeight(22);
        tabelRingkasan.setEnabled(false);
        tabelRingkasan.getColumnModel().getColumn(0).setCellRenderer(new RendererKlaster(true));
        tabelRingkasan.getColumnModel().getColumn(4).setPreferredWidth(240);
        JScrollPane spRingkasan = new JScrollPane(tabelRingkasan);
        spRingkasan.setPreferredSize(new java.awt.Dimension(100, 132));
        spRingkasan.setBorder(BorderFactory.createTitledBorder("Ringkasan Klaster"));

        tabelHasil.setRowHeight(22);
        tabelHasil.setAutoCreateRowSorter(true);
        tabelHasil.getColumnModel().getColumn(0).setMaxWidth(50);
        tabelHasil.getColumnModel().getColumn(2).setPreferredWidth(240);
        tabelHasil.getColumnModel().getColumn(5).setCellRenderer(new RendererKlaster(false));
        DefaultTableCellRenderer kanan = new DefaultTableCellRenderer();
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        tabelHasil.getColumnModel().getColumn(3).setCellRenderer(kanan);
        tabelHasil.getColumnModel().getColumn(4).setCellRenderer(kanan);

        tab.addTab("Tabel Hasil Klaster", new JScrollPane(tabelHasil));
        tab.addTab("Grafik Scatter Plot", grafik);

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.add(spRingkasan, BorderLayout.NORTH);
        tengah.add(tab, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
    }

    private static DefaultTableModel tabelModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    public void tampilkan(HasilAnalisis h) {
        modelRingkasan.setRowCount(0);
        modelHasil.setRowCount(0);
        for (Klaster k : h.getKlaster()) {
            modelRingkasan.addRow(new Object[]{k.getNamaKlaster() + "|" + k.getNomor(), k.getJumlahAnggota(),
                String.format("%.1f", k.getRataTerjual()), String.format("%.1f", k.getRataStok()), k.getRekomendasi()});
        }
        int no = 1;
        for (HasilKlaster r : h.getHasil()) {
            modelHasil.addRow(new Object[]{no++, r.getKodeProduk(), r.getNamaProduk(), r.getJumlahTerjual(), r.getSisaStok(),
                r.getNamaKlaster() + "|" + r.getNomorKlaster()});
        }
        grafik.setHasil(h);
        labelInfo.setText("Periode " + h.getAnalisis().getPeriodeAwal() + " s.d. " + h.getAnalisis().getPeriodeAkhir()
                + "  |  k = " + h.getAnalisis().getJumlahK() + "  |  " + h.getAnalisis().getJumlahProduk() + " produk");
    }

    public void pilihTab(int indeks) {
        tab.setSelectedIndex(indeks);
    }

    private void muatTerakhir() {
        try {
            HasilAnalisis h = kontrol.ambilHasilTerakhir();
            if (h == null) {
                JOptionPane.showMessageDialog(this, "Belum ada hasil klaster yang tersimpan.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            } else {
                pendengar.hasilBaru(h);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memuat hasil", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Sel berformat "nama|nomor": menampilkan nama dengan warna klaster. */
    private static class RendererKlaster extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private final boolean penuh;

        RendererKlaster(boolean penuh) {
            this.penuh = penuh;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus, int r, int c) {
            String[] bagian = String.valueOf(v).split("\\|");
            super.getTableCellRendererComponent(t, bagian[0], false, false, r, c);
            Color warna = ScatterPlotPanel.warna(Integer.parseInt(bagian[1]));
            setOpaque(true);
            if (penuh) {
                setBackground(warna);
                setForeground(Color.WHITE);
            } else {
                setBackground(Color.WHITE);
                setForeground(warna.darker());
            }
            setFont(getFont().deriveFont(java.awt.Font.BOLD));
            return this;
        }
    }

    public JTable getTabelHasil() { return tabelHasil; }
}
