package tokosembako.dao;

import java.sql.SQLException;
import tokosembako.model.Admin;

public interface UserDAO {

    /** Mengembalikan admin dengan username tersebut, atau null bila tidak ada. */
    Admin cariByUsername(String username) throws SQLException;
}
