package tokosembako.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash password PBKDF2-HMAC-SHA256 dengan salt acak (NFR-05).
 * Format tersimpan: pbkdf2$iterasi$salt(base64)$hash(base64)
 * Menjalankan kelas ini dengan argumen password akan mencetak hash yang siap dimasukkan ke tabel admin.
 */
public final class PasswordUtil {

    private static final int ITERASI = 65536;
    private static final int PANJANG_SALT = 16;
    private static final int PANJANG_HASH_BIT = 256;

    private PasswordUtil() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[PANJANG_SALT];
        new SecureRandom().nextBytes(salt);
        byte[] h = pbkdf2(password.toCharArray(), salt, ITERASI);
        return "pbkdf2$" + ITERASI + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(h);
    }

    public static boolean verifikasi(String password, String tersimpan) {
        if (password == null || tersimpan == null) {
            return false;
        }
        String[] bagian = tersimpan.split("\\$");
        if (bagian.length != 4 || !"pbkdf2".equals(bagian[0])) {
            return false;
        }
        try {
            int iterasi = Integer.parseInt(bagian[1]);
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] diharapkan = Base64.getDecoder().decode(bagian[3]);
            byte[] hitung = pbkdf2(password.toCharArray(), salt, iterasi);
            return MessageDigest.isEqual(diharapkan, hitung);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterasi, PANJANG_HASH_BIT);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Algoritma PBKDF2 tidak tersedia", e);
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Pemakaian: java tokosembako.util.PasswordUtil <password>");
            return;
        }
        System.out.println(hash(args[0]));
    }
}
