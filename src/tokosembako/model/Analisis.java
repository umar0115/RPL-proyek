package tokosembako.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Metadata satu proses analisis (satu kali menjalankan K-Means). */
public class Analisis {

    private int idAnalisis;
    private int idAdmin;
    private LocalDate periodeAwal;
    private LocalDate periodeAkhir;
    private int jumlahK;
    private LocalDateTime tanggalProses;
    private int iterasi;
    private int jumlahProduk;
    private double sse;

    public int getIdAnalisis() { return idAnalisis; }
    public void setIdAnalisis(int v) { this.idAnalisis = v; }
    public int getIdAdmin() { return idAdmin; }
    public void setIdAdmin(int v) { this.idAdmin = v; }
    public LocalDate getPeriodeAwal() { return periodeAwal; }
    public void setPeriodeAwal(LocalDate v) { this.periodeAwal = v; }
    public LocalDate getPeriodeAkhir() { return periodeAkhir; }
    public void setPeriodeAkhir(LocalDate v) { this.periodeAkhir = v; }
    public int getJumlahK() { return jumlahK; }
    public void setJumlahK(int v) { this.jumlahK = v; }
    public LocalDateTime getTanggalProses() { return tanggalProses; }
    public void setTanggalProses(LocalDateTime v) { this.tanggalProses = v; }
    public int getIterasi() { return iterasi; }
    public void setIterasi(int v) { this.iterasi = v; }
    public int getJumlahProduk() { return jumlahProduk; }
    public void setJumlahProduk(int v) { this.jumlahProduk = v; }
    public double getSse() { return sse; }
    public void setSse(double v) { this.sse = v; }
}
