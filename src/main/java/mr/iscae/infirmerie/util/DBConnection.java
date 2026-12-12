package mr.iscae.infirmerie.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Les valeurs viennent des variables d'environnement (ou des proprietes -D).
    // Voir .env.example. Les valeurs par defaut servent au developpement local.
    private static final String URL = setting("DB_URL",
            "jdbc:mysql://localhost:3307/infirmerie_scolaire?useSSL=false&serverTimezone=UTC");
    private static final String USER = setting("DB_USER", "root");
    private static final String PASSWORD = setting("DB_PASSWORD", "");

    private static String setting(String cle, String defaut) {
        String valeur = System.getProperty(cle);
        if (valeur == null || valeur.isBlank()) {
            valeur = System.getenv(cle);
        }
        return (valeur == null || valeur.isBlank()) ? defaut : valeur;
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver MySQL introuvable", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
