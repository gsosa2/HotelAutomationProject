package com.example.hotels.store;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;

public class Db implements AutoCloseable {
    private final Connection conn;

    public Db(String dbPath) {
        try {
            Path p = Paths.get(dbPath);
            if (p.getParent() != null) {
                Files.createDirectories(p.getParent());
            }
            this.conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);

            // Load schema.sql from classpath
            try (InputStream in = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
                if (in == null) {
                    throw new IllegalStateException("schema.sql not found on classpath (src/main/resources/schema.sql)");
                }
                String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);

                // Execute each statement individually (some drivers ignore multi-statement execute)
                try (Statement st = conn.createStatement()) {
                    for (String stmt : sql.split(";")) {
                        String s = stmt.trim();
                        if (s.isEmpty()) continue;
                        st.execute(s);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize database and apply schema", e);
        }
    }

    public Connection conn() { return conn; }

    @Override public void close() {
        try { conn.close(); } catch (Exception ignored) {}
    }
}
