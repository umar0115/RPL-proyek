package tokosembako.model;

import java.util.ArrayList;
import java.util.List;

/** Paket lengkap hasil analisis: metadata, daftar klaster, dan anggota tiap klaster. */
public class HasilAnalisis {

    private Analisis analisis = new Analisis();
    private List<Klaster> klaster = new ArrayList<>();
    private List<HasilKlaster> hasil = new ArrayList<>();

    public Analisis getAnalisis() { return analisis; }
    public void setAnalisis(Analisis analisis) { this.analisis = analisis; }
    public List<Klaster> getKlaster() { return klaster; }
    public void setKlaster(List<Klaster> klaster) { this.klaster = klaster; }
    public List<HasilKlaster> getHasil() { return hasil; }
    public void setHasil(List<HasilKlaster> hasil) { this.hasil = hasil; }
}
