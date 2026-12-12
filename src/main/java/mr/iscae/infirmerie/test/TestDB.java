package mr.iscae.infirmerie.test;

import mr.iscae.infirmerie.util.DBConnection;
import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();
            System.out.println("Connexion réussie à la base: " + conn.getCatalog());
            conn.close();
        } catch (Exception e) {
            System.err.println("Échec de connexion: " + e.getMessage());
        }
    }
}