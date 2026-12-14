package tokosembako.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Penulis PDF minimal (teks, garis, kotak) tanpa pustaka eksternal, cukup untuk laporan hasil klaster (FR-10).
 * Font Helvetica dan Helvetica-Bold, ukuran halaman A4 (595 x 842 poin), titik asal di kiri bawah.
 */
public class PdfWriter {

    public static final float LEBAR = 595f;
    public static final float TINGGI = 842f;
    private static final Charset LATIN1 = Charset.forName("ISO-8859-1");

    private final List<StringBuilder> halaman = new ArrayList<>();
    private StringBuilder kini;

    public int halamanBaru() {
        kini = new StringBuilder();
        halaman.add(kini);
        return halaman.size();
    }

    public void teks(float x, float y, float ukuran, boolean tebal, String isi) {
        kini.append("0 g BT /F").append(tebal ? 2 : 1).append(' ').append(n(ukuran)).append(" Tf ")
                .append(n(x)).append(' ').append(n(y)).append(" Td (").append(escape(isi)).append(") Tj ET\n");
    }

    public void teksBerwarna(float x, float y, float ukuran, boolean tebal, float r, float g, float b, String isi) {
        kini.append(n(r)).append(' ').append(n(g)).append(' ').append(n(b)).append(" rg BT /F").append(tebal ? 2 : 1)
                .append(' ').append(n(ukuran)).append(" Tf ").append(n(x)).append(' ').append(n(y)).append(" Td (")
                .append(escape(isi)).append(") Tj ET\n");
    }

    public void garis(float x1, float y1, float x2, float y2, float lebar, float r, float g, float b) {
        kini.append(n(lebar)).append(" w ").append(n(r)).append(' ').append(n(g)).append(' ').append(n(b)).append(" RG ")
                .append(n(x1)).append(' ').append(n(y1)).append(" m ").append(n(x2)).append(' ').append(n(y2)).append(" l S\n");
    }

    public void kotakIsi(float x, float y, float w, float h, float r, float g, float b) {
        kini.append(n(r)).append(' ').append(n(g)).append(' ').append(n(b)).append(" rg ")
                .append(n(x)).append(' ').append(n(y)).append(' ').append(n(w)).append(' ').append(n(h)).append(" re f\n");
    }

    public void kotakGaris(float x, float y, float w, float h, float lebar) {
        kini.append(n(lebar)).append(" w 0 0 0 RG ")
                .append(n(x)).append(' ').append(n(y)).append(' ').append(n(w)).append(' ').append(n(h)).append(" re S\n");
    }

    public void simpan(OutputStream out) throws IOException {
        int jumlah = halaman.size();
        List<Integer> offset = new ArrayList<>();
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        tulis(buf, "%PDF-1.4\n");
        // objek: 1 katalog, 2 daftar halaman, 3 font reguler, 4 font tebal, lalu pasangan (halaman, konten)
        offset.add(buf.size());
        tulis(buf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        offset.add(buf.size());
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < jumlah; i++) {
            kids.append(5 + i * 2).append(" 0 R ");
        }
        tulis(buf, "2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + jumlah + " >>\nendobj\n");
        offset.add(buf.size());
        tulis(buf, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");
        offset.add(buf.size());
        tulis(buf, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");
        for (int i = 0; i < jumlah; i++) {
            int idHal = 5 + i * 2;
            int idKonten = idHal + 1;
            offset.add(buf.size());
            tulis(buf, idHal + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents "
                    + idKonten + " 0 R >>\nendobj\n");
            byte[] isi = halaman.get(i).toString().getBytes(LATIN1);
            offset.add(buf.size());
            tulis(buf, idKonten + " 0 obj\n<< /Length " + isi.length + " >>\nstream\n");
            buf.write(isi);
            tulis(buf, "endstream\nendobj\n");
        }
        int mulaiXref = buf.size();
        int total = 5 + jumlah * 2 - 1;
        StringBuilder xref = new StringBuilder("xref\n0 " + total + "\n0000000000 65535 f \n");
        for (int off : offset) {
            xref.append(String.format(Locale.US, "%010d 00000 n \n", off));
        }
        tulis(buf, xref.toString());
        tulis(buf, "trailer\n<< /Size " + total + " /Root 1 0 R >>\nstartxref\n" + mulaiXref + "\n%%EOF\n");
        buf.writeTo(out);
    }

    private static void tulis(ByteArrayOutputStream b, String s) throws IOException {
        b.write(s.getBytes(LATIN1));
    }

    private static String n(float v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (ch == '\\' || ch == '(' || ch == ')') {
                sb.append('\\').append(ch);
            } else if (ch < 32 || ch > 255) {
                sb.append('?');
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}
