package tokosembako.view;

import tokosembako.model.HasilAnalisis;

/** Dipanggil ketika ada hasil analisis baru (atau dimuat ulang) agar semua layar menyegarkan tampilannya. */
public interface HasilListener {

    void hasilBaru(HasilAnalisis hasil);
}
