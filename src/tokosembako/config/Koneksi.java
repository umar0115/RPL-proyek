package tokosembako.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pengelola konfigurasi aplikasi dan koneksi JDBC ke MySQL/MariaDB.
 * Konfigurasi dibaca dari berkas config.properties pada direktori kerja (NFR: k dapat diubah tanpa mengubah kode).
 */
public final class Koneksi {

    private static final Properties PROP = new Properties();

    static {
        PROP.setProperty("db.url", "jdbc:mysql://localhost:3306/db_tokosembako?useSSL=false&serverTimezone=Asia/Jakarta");
        PROP.setProperty("db.user", "root");
        PROP.setProperty("db.password", "");
        PROP.setProperty("kmeans.k.bawaan", "3");
        PROP.setProperty("kmeans.iterasi.maks", "100");
        File f = new File("config.properties");
        if (f.exists()) {
            try (InputStream in = new FileInputStream(f)) {
                PROP.load(in);
            } catch (IOException e) {
                System.err.println("Gagal membaca config.properties, memakai nilai bawaan: " + e.getMessage());
            }
        }
    }

    private Koneksi() {
    }

    public static String get(String kunci) {
        return PROP.getProperty(kunci);
    }

    public static int getInt(String kunci, int bawaan) {
        try {
            return Integer.parseInt(PROP.getProperty(kunci).trim());
        } catch (RuntimeException e) {
            return bawaan;
        }
    }

    /** Membuka koneksi baru; pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(get("db.url"), get("db.user"), get("db.password"));
    }
}
