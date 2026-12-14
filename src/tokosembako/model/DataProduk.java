package tokosembako.model;

/** Data mentah penjualan dan stok satu produk, beserta nilai hasil normalisasi (x, y). */
public class DataProduk {

    private String kodeProduk;
    private String namaProduk;
    private Integer jumlahTerjual;
    private Integer sisaStok;
    private double x; // jumlah terjual ternormalisasi (0-1)
    private double y; // sisa stok ternormalisasi (0-1)

    public DataProduk() {
    }

    public DataProduk(String kodeProduk, String namaProduk, Integer jumlahTerjual, Integer sisaStok) {
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.jumlahTerjual = jumlahTerjual;
        this.sisaStok = sisaStok;
    }

    public DataProduk salin() {
        DataProduk d = new DataProduk(kodeProduk, namaProduk, jumlahTerjual, sisaStok);
        d.x = x;
        d.y = y;
        return d;
    }

    public String getKodeProduk() { return kodeProduk; }
    public void setKodeProduk(String kodeProduk) { this.kodeProduk = kodeProduk; }
    public String getNamaProduk() { return namaProduk; }
    public void setNamaProduk(String namaProduk) { this.namaProduk = namaProduk; }
    public Integer getJumlahTerjual() { return jumlahTerjual; }
    public void setJumlahTerjual(Integer jumlahTerjual) { this.jumlahTerjual = jumlahTerjual; }
    public Integer getSisaStok() { return sisaStok; }
    public void setSisaStok(Integer sisaStok) { this.sisaStok = sisaStok; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
}
