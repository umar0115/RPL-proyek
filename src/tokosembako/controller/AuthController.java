package tokosembako.controller;

import java.sql.SQLException;
import tokosembako.dao.UserDAO;
import tokosembako.model.Admin;
import tokosembako.util.PasswordUtil;

/** FR-11 dan FR-12: verifikasi username dan password admin, penolakan bila salah. */
public class AuthController {

    private final UserDAO userDAO;
    private Admin adminAktif;

    public AuthController(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public boolean validasiLogin(String username, String password) throws SQLException {
        adminAktif = null;
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return false;
        }
        Admin a = userDAO.cariByUsername(username.trim());
        if (a != null && PasswordUtil.verifikasi(password, a.getPasswordHash())) {
            adminAktif = a;
            return true;
        }
        return false;
    }

    public Admin getAdminAktif() {
        return adminAktif;
    }

    public boolean sudahLogin() {
        return adminAktif != null;
    }

    public void logout() {
        adminAktif = null;
    }
}
