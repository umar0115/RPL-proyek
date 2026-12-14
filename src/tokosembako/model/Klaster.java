package tokosembako.model;

/** Satu klaster hasil K-Means. Nomor 1 = klaster dengan penjualan tertinggi. */
public class Klaster {

    private int idKlaster;
    private int nomor;
    private String namaKlaster;
    private double centroidTerjual; // ternormalisasi
    private double centroidStok;    // ternormalisasi
    private double rataTerjual;     // satuan asli
    private double rataStok;        // satuan asli
    private int jumlahAnggota;

    public String getRekomendasi() {
        if (namaKlaster == null) {
            return "Tinjau secara manual";
        }
        if (namaKlaster.startsWith("Laris")) {
            return "Prioritaskan pengadaan ulang (restock)";
        }
        if (namaKlaster.startsWith("Sedang")) {
            return "Pertahankan jumlah stok saat ini";
        }
        if (namaKlaster.startsWith("Kurang")) {
            return "Kurangi atau tunda pengadaan";
        }
        return "Tinjau secara manual";
    }

    public int getIdKlaster() { return idKlaster; }
    public void setIdKlaster(int idKlaster) { this.idKlaster = idKlaster; }
    public int getNomor() { return nomor; }
    public void setNomor(int nomor) { this.nomor = nomor; }
    public String getNamaKlaster() { return namaKlaster; }
    public void setNamaKlaster(String namaKlaster) { this.namaKlaster = namaKlaster; }
    public double getCentroidTerjual() { return centroidTerjual; }
    public void setCentroidTerjual(double v) { this.centroidTerjual = v; }
    public double getCentroidStok() { return centroidStok; }
    public void setCentroidStok(double v) { this.centroidStok = v; }
    public double getRataTerjual() { return rataTerjual; }
    public void setRataTerjual(double v) { this.rataTerjual = v; }
    public double getRataStok() { return rataStok; }
    public void setRataStok(double v) { this.rataStok = v; }
    public int getJumlahAnggota() { return jumlahAnggota; }
    public void setJumlahAnggota(int jumlahAnggota) { this.jumlahAnggota = jumlahAnggota; }
}
