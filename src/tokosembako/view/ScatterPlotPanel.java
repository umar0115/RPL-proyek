package tokosembako.view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import javax.swing.JPanel;
import tokosembako.model.HasilAnalisis;
import tokosembako.model.HasilKlaster;
import tokosembako.model.Klaster;

/** FR-09: grafik scatter plot jumlah terjual (sumbu X) terhadap sisa stok (sumbu Y), digambar dengan Java2D. */
public class ScatterPlotPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    public static final Color[] PALET = {
        new Color(0x1F77B4), new Color(0xFF7F0E), new Color(0x2CA02C),
        new Color(0xD62728), new Color(0x9467BD), new Color(0x8C564B)};
    private static final int KIRI = 70, KANAN = 25, ATAS = 55, BAWAH = 55;

    private HasilAnalisis hasil;
    private double batasX = 1, batasY = 1;

    public ScatterPlotPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(680, 440));
        setToolTipText("");
    }

    public static Color warna(int nomorKlaster) {
        return PALET[(nomorKlaster - 1) % PALET.length];
    }

    public void setHasil(HasilAnalisis h) {
        this.hasil = h;
        int maxT = 1, maxS = 1;
        if (h != null) {
            for (HasilKlaster r : h.getHasil()) {
                maxT = Math.max(maxT, r.getJumlahTerjual());
                maxS = Math.max(maxS, r.getSisaStok());
            }
        }
        batasX = bulatkan(maxT);
        batasY = bulatkan(maxS);
        repaint();
    }

    static double bulatkan(int maks) {
        double pangkat = Math.pow(10, Math.floor(Math.log10(maks)));
        double[] langkah = {1, 2, 2.5, 5, 10};
        for (double l : langkah) {
            if (l * pangkat >= maks) {
                return l * pangkat;
            }
        }
        return 10 * pangkat;
    }

    private int px(double nilai) {
        return KIRI + (int) Math.round(nilai / batasX * (getWidth() - KIRI - KANAN));
    }

    private int py(double nilai) {
        return getHeight() - BAWAH - (int) Math.round(nilai / batasY * (getHeight() - ATAS - BAWAH));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        FontMetrics fm = g.getFontMetrics();
        if (hasil == null || hasil.getHasil().isEmpty()) {
            g.setColor(Color.GRAY);
            String pesan = "Belum ada hasil klaster. Jalankan analisis K-Means terlebih dahulu.";
            g.drawString(pesan, (w - fm.stringWidth(pesan)) / 2, h / 2);
            g.dispose();
            return;
        }
        // grid dan label sumbu
        for (int i = 0; i <= 5; i++) {
            double vx = batasX * i / 5, vy = batasY * i / 5;
            g.setColor(new Color(0xE6E6E6));
            g.drawLine(px(vx), py(0), px(vx), py(batasY));
            g.drawLine(px(0), py(vy), px(batasX), py(vy));
            g.setColor(Color.DARK_GRAY);
            String sx = String.valueOf((int) Math.round(vx)), sy = String.valueOf((int) Math.round(vy));
            g.drawString(sx, px(vx) - fm.stringWidth(sx) / 2, py(0) + 16);
            g.drawString(sy, px(0) - 8 - fm.stringWidth(sy), py(vy) + 4);
        }
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.4f));
        g.drawRect(px(0), py(batasY), px(batasX) - px(0), py(0) - py(batasY));
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        String tx = "Jumlah Terjual (unit)";
        g.drawString(tx, (w - g.getFontMetrics().stringWidth(tx)) / 2 + 20, h - 12);
        AffineTransform lama = g.getTransform();
        g.rotate(-Math.PI / 2);
        g.drawString("Sisa Stok (unit)", -(h + g.getFontMetrics().stringWidth("Sisa Stok (unit)")) / 2 - 10, 18);
        g.setTransform(lama);

        // titik produk
        for (HasilKlaster r : hasil.getHasil()) {
            Color c = warna(r.getNomorKlaster());
            int x = px(r.getJumlahTerjual()), y = py(r.getSisaStok());
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.75f));
            g.setColor(c);
            g.fillOval(x - 5, y - 5, 10, 10);
            g.setComposite(AlphaComposite.SrcOver);
            g.setColor(c.darker());
            g.setStroke(new BasicStroke(1f));
            g.drawOval(x - 5, y - 5, 10, 10);
        }
        // centroid (rata-rata anggota, satuan asli)
        g.setStroke(new BasicStroke(2.6f));
        for (Klaster k : hasil.getKlaster()) {
            int x = px(k.getRataTerjual()), y = py(k.getRataStok());
            g.setColor(Color.BLACK);
            g.drawLine(x - 7, y - 7, x + 7, y + 7);
            g.drawLine(x - 7, y + 7, x + 7, y - 7);
        }
        // legenda
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        int lx = KIRI, ly = 24;
        for (Klaster k : hasil.getKlaster()) {
            g.setColor(warna(k.getNomor()));
            g.fillOval(lx, ly - 9, 11, 11);
            g.setColor(Color.BLACK);
            String t = k.getNamaKlaster() + " (" + k.getJumlahAnggota() + ")";
            g.drawString(t, lx + 16, ly);
            lx += 30 + g.getFontMetrics().stringWidth(t);
        }
        g.setStroke(new BasicStroke(2.2f));
        g.drawLine(lx, ly - 9, lx + 9, ly);
        g.drawLine(lx, ly, lx + 9, ly - 9);
        g.drawString("Centroid", lx + 15, ly);
        g.dispose();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (hasil == null) {
            return null;
        }
        HasilKlaster terdekat = null;
        double jarakMin = 10;
        for (HasilKlaster r : hasil.getHasil()) {
            double j = Math.hypot(px(r.getJumlahTerjual()) - e.getX(), py(r.getSisaStok()) - e.getY());
            if (j < jarakMin) {
                jarakMin = j;
                terdekat = r;
            }
        }
        if (terdekat == null) {
            return null;
        }
        return "<html><b>" + terdekat.getNamaProduk() + "</b><br>Terjual: " + terdekat.getJumlahTerjual()
                + " | Sisa stok: " + terdekat.getSisaStok() + "<br>Klaster: " + terdekat.getNamaKlaster() + "</html>";
    }
}
