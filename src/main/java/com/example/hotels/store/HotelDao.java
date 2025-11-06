package com.example.hotels.store;

import java.sql.*;

public class HotelDao {
    private final Connection c;
    public HotelDao(Connection c) { this.c = c; }

    public int upsertByName(String name) {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM hotel WHERE name=?")) {
            ps.setString(1, name);
            var rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { throw new RuntimeException(e); }
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO hotel(name) VALUES(?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            var keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
            throw new IllegalStateException("No generated key");
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
