package com.example.hotels;

import com.example.hotels.analysis.LowestPriceService;
import com.example.hotels.model.Rate;
import com.example.hotels.store.CityDao;
import com.example.hotels.store.HotelDao;
import com.example.hotels.store.RateDao;
import org.junit.Before;
import org.junit.Test;

import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public class LowestPriceServiceTest extends BaseTest {
    private LowestPriceService svc;
    private int hId, cId;

    @Before
    public void arrange() throws Exception {
        try (Statement st = db.conn().createStatement()) {
            st.executeUpdate("DELETE FROM rate");
            st.executeUpdate("DELETE FROM hotel");
            st.executeUpdate("DELETE FROM city");
        }
        var rateDao = new RateDao(db.conn());
        svc = new LowestPriceService(rateDao);
        var hotelDao = new HotelDao(db.conn());
        var cityDao = new CityDao(db.conn());
        hId = hotelDao.upsertByName("SVC Hotel");
        cId = cityDao.upsertByName("SVC City");

        rateDao.upsert(new Rate(null, hId, cId, LocalDate.of(2026,2,1), 9900, "USD", "mock"));
        rateDao.upsert(new Rate(null, hId, cId, LocalDate.of(2026,2,2), 8800, "USD", "mock"));
        rateDao.upsert(new Rate(null, hId, cId, LocalDate.of(2026,2,3), 7700, "USD", "mock"));
    }

    @Test
    public void returnsTenOrFewerSorted() {
        var out = svc.lowestTen(hId, cId, LocalDate.of(2025,11,15), LocalDate.of(2026,5,1));
        assertEquals(3, out.size());
        assertEquals(7700, out.get(0).priceCents());
        assertEquals(8800, out.get(1).priceCents());
        assertEquals(9900, out.get(2).priceCents());
    }
}
