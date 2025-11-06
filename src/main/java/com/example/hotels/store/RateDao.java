package com.example.hotels.store;

import com.example.hotels.model.Rate;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RateDao {
    private final Connection c;
    public RateDao(Connection c) { this.c = c; }

    public void upsert(Rate r) {
        String sql = "INSERT INTO rate(hotel_id,city_id,stay_date,price_cents,currency,source) " +
                "VALUES(?,?,?,?,?,?) " +
                "ON CONFLICT(hotel_id,city_id,stay_date,source) DO UPDATE SET " +
                "price_cents=excluded.price_cents, currency=excluded.currency";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.hotelId());
            ps.setInt(2, r.cityId());
            ps.setString(3, r.stayDate().toString());
            ps.setInt(4, r.priceCents());
            ps.setString(5, r.currency());
            ps.setString(6, r.source());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Rate> lowestTenPerHotelCity(int hotelId, int cityId, LocalDate start, LocalDate end) {
        String sql = "SELECT id, hotel_id, city_id, stay_date, price_cents, currency, source " +
                "FROM rate WHERE hotel_id=? AND city_id=? AND stay_date BETWEEN ? AND ? " +
                "ORDER BY price_cents ASC, stay_date ASC LIMIT 10";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            ps.setInt(2, cityId);
            ps.setString(3, start.toString());
            ps.setString(4, end.toString());
            var rs = ps.executeQuery();
            var out = new ArrayList<Rate>();
            while (rs.next()) {
                out.add(new Rate(
                        rs.getInt("id"),
                        rs.getInt("hotel_id"),
                        rs.getInt("city_id"),
                        LocalDate.parse(rs.getString("stay_date")),
                        rs.getInt("price_cents"),
                        rs.getString("currency"),
                        rs.getString("source")
                ));
            }
            return out;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
