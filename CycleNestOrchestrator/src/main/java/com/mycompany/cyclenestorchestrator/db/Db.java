/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyclenestorchestrator.db;

/**
 *
 * @author adeye
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Db {

    private static final String DB_RELATIVE_PATH = "data/cyclenest.db";
    private static final String JDBC_URL = buildJdbcUrl();

    private static String getBaseDir() {
        String base = System.getProperty("catalina.base");
        if (base == null || base.isBlank()) {
            base = System.getProperty("user.dir");
        }
        return base;
    }

    private static String buildJdbcUrl() {
        String base = getBaseDir();
        String dbFile = (base + "/" + DB_RELATIVE_PATH).replace("\\", "/");
        return "jdbc:sqlite:" + dbFile;
    }

    static {
        try {
            String base = getBaseDir();

            // Ensure sqlite-jdbc can extract its native .dll to a writable folder.
            Path sqliteTmp = Paths.get(base, "temp", "sqlite");
            Files.createDirectories(sqliteTmp);
            System.setProperty("org.sqlite.tmpdir", sqliteTmp.toString().replace("\\", "/"));

            // Ensure DB folder exists too (so jdbc:sqlite:path works cleanly)
            Path dataDir = Paths.get(base, "data");
            Files.createDirectories(dataDir);

            System.out.println(">>> SQLITE JDBC_URL = " + JDBC_URL);
            System.out.println(">>> org.sqlite.tmpdir = " + System.getProperty("org.sqlite.tmpdir"));
            System.out.println(">>> catalina.base = " + System.getProperty("catalina.base"));
            System.out.println(">>> java.io.tmpdir = " + System.getProperty("java.io.tmpdir"));

            init();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void init() {
        try {
            Class.forName("org.sqlite.JDBC");

            try (Connection conn = getConnection();
                 Statement st = conn.createStatement()) {

                st.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS users (" +
                                "userId TEXT PRIMARY KEY," +
                                "name TEXT NOT NULL," +
                                "email TEXT NOT NULL" +
                                ")"
                );

                st.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS items (" +
                                "itemId TEXT PRIMARY KEY," +
                                "ownerId TEXT NOT NULL," +
                                "name TEXT NOT NULL," +
                                "category TEXT NOT NULL," +
                                "location TEXT NOT NULL," +
                                "dailyRate REAL NOT NULL," +
                                "availability INTEGER NOT NULL," +
                                "condition TEXT," +
                                "description TEXT," +
                                "latitude REAL," +
                                "longitude REAL" +
                                ")"
                );

                // Migration (safe if DB already existed)
                try { st.executeUpdate("ALTER TABLE items ADD COLUMN latitude REAL"); } catch (Exception ignored) {}
                try { st.executeUpdate("ALTER TABLE items ADD COLUMN longitude REAL"); } catch (Exception ignored) {}

                st.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS requests (" +
                                "requestId TEXT PRIMARY KEY," +
                                "itemId TEXT NOT NULL," +
                                "renterId TEXT NOT NULL," +
                                "daysRequested INTEGER NOT NULL," +
                                "status TEXT NOT NULL" +
                                ")"
                );
            }

            System.out.println("Database initialised successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws Exception {
        Class.forName("org.sqlite.JDBC");
        return DriverManager.getConnection(JDBC_URL);
    }
}
