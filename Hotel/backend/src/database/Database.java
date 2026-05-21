package database;

import java.sql.Connection;
import java.sql.DriverManager;

public class Database {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/hotel_booking?characterEncoding=utf8";

    private static final String USER =
            "postgres";

    private static final String PASSWORD =
            "gamerpro";

    public static Connection connect()
            throws Exception {

        Class.forName("org.postgresql.Driver");

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}