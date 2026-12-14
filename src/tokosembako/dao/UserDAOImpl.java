package tokosembako.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import tokosembako.config.Koneksi;
import tokosembako.model.Admin;

public class UserDAOImpl implements UserDAO {

    @Override
    public Admin cariByUsername(String username) throws SQLException {
        String sql = "SELECT id_admin, username, password_hash, nama FROM admin_dm WHERE username = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Admin(rs.getInt("id_admin"), rs.getString("username"),
                            rs.getString("password_hash"), rs.getString("nama"));
                }
                return null;
            }
        }
    }
}
