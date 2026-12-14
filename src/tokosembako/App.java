package tokosembako;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import tokosembako.controller.AnalisisController;
import tokosembako.controller.AuthController;
import tokosembako.controller.LaporanController;
import tokosembako.dao.HasilKlasterDAO;
import tokosembako.dao.HasilKlasterDAOImpl;
import tokosembako.dao.PenjualanDAOImpl;
import tokosembako.dao.UserDAOImpl;
import tokosembako.view.FormLogin;
import tokosembako.view.FormUtama;

/** Titik masuk aplikasi: login -> modul data mining. */
public class App {

    private static final AuthController AUTH = new AuthController(new UserDAOImpl());
    private static final HasilKlasterDAO HASIL_DAO = new HasilKlasterDAOImpl();
    private static final AnalisisController ANALISIS = new AnalisisController(new PenjualanDAOImpl(), HASIL_DAO);
    private static final LaporanController LAPORAN = new LaporanController(HASIL_DAO);

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // gunakan tampilan bawaan
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                tampilkanLogin();
            }
        });
    }

    static void tampilkanLogin() {
        FormLogin login = new FormLogin(AUTH, new Runnable() {
            @Override
            public void run() {
                bukaUtama();
            }
        });
        login.setVisible(true);
    }

    static void bukaUtama() {
        FormUtama utama = new FormUtama(AUTH, ANALISIS, LAPORAN, new Runnable() {
            @Override
            public void run() {
                tampilkanLogin();
            }
        });
        utama.setVisible(true);
    }
}
