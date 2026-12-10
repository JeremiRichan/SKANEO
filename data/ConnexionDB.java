import java.sql.Connection;
import java.sql.SQLException;

/** Point d’entrée historique pour les lancements Eclipse dans le package par défaut. */
public class ConnexionDB {
    public static Connection getConnection() throws SQLException {
        return com.data.ConnexionDB.getConnection();
    }

    public static void main(String[] args) {
        com.data.ConnexionDB.main(args);
    }
}
