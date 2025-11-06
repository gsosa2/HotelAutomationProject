package com.example.hotels;

import com.example.hotels.model.Rate;
import com.example.hotels.store.CityDao;
import com.example.hotels.store.HotelDao;
import com.example.hotels.store.RateDao;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class RateDaoTest extends BaseTest {
    private RateDao rateDao;
    private int hId, cId;

    @Before
    public void arrange() throws Exception {
        rateDao = new RateDao(db.conn());
        var hotelDao = new HotelDao(db.conn());
        var cityDao  = new CityDao(db.conn());
        // Clean tables
        try (Statement st = db.conn().createStatement()) {
            st.executeUpdate("DELETE FROM rate");
            st.executeUpdate("DELETE FROM hotel");
            st.executeUpdate("DELETE FROM city");
        }
        hId = hotelDao.upsertByName("Test Hotel");
        cId = cityDao.upsertByName("Test City");

        // Insert sample data (Act will query)
        rateDao.upsert(new Rate(null, hId, cId, LocalDate.of(2026,1,1), 20000, "USD", "mock"));
        rateDao.upsert(new Rate(null, hId, cId, LocalDate.of(2026,1,2), 15000, "USD", "mock"));
        rateDao.upsert(new Rate(null, hId, cId, LocalDate.of(2026,1,3), 18000, "USD", "mock"));
    }

    @After
    public void cleanup() throws Exception {
        try (Statement st = db.conn().createStatement()) {
            st.executeUpdate("DELETE FROM rate");
            st.executeUpdate("DELETE FROM hotel");
            st.executeUpdate("DELETE FROM city");
        }
    }

    @Test
    public void lowestTenReturnsSortedByPrice() {
        // Act
        var out = rateDao.lowestTenPerHotelCity(hId, cId, LocalDate.of(2025,11,15), LocalDate.of(2026,5,1));

        // Assert
        assertEquals(3, out.size());
        assertEquals(LocalDate.of(2026,1,2), out.get(0).stayDate()); // 150.00
        assertEquals(LocalDate.of(2026,1,3), out.get(1).stayDate()); // 180.00
        assertEquals(LocalDate.of(2026,1,1), out.get(2).stayDate()); // 200.00
    }
}
