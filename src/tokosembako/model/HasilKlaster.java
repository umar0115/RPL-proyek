package tokosembako.model;

/** Hasil pengelompokan satu produk. */
public class HasilKlaster {

    private String kodeProduk;
    private String namaProduk;
    private int jumlahTerjual;
    private int sisaStok;
    private double x;
    private double y;
    private int nomorKlaster;
    private String namaKlaster;

    public String getKodeProduk() { return kodeProduk; }
    public void setKodeProduk(String v) { this.kodeProduk = v; }
    public String getNamaProduk() { return namaProduk; }
    public void setNamaProduk(String v) { this.namaProduk = v; }
    public int getJumlahTerjual() { return jumlahTerjual; }
    public void setJumlahTerjual(int v) { this.jumlahTerjual = v; }
    public int getSisaStok() { return sisaStok; }
    public void setSisaStok(int v) { this.sisaStok = v; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public int getNomorKlaster() { return nomorKlaster; }
    public void setNomorKlaster(int v) { this.nomorKlaster = v; }
    public String getNamaKlaster() { return namaKlaster; }
    public void setNamaKlaster(String v) { this.namaKlaster = v; }
}
