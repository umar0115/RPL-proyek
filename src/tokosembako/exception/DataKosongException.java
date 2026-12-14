package tokosembako.exception;

/** Dilempar bila tidak ada produk bertransaksi pada periode yang dipilih (NFR-10). */
public class DataKosongException extends Exception {

    private static final long serialVersionUID = 1L;

    public DataKosongException(String pesan) {
        super(pesan);
    }
}
