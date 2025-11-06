package com.example.hotels.analysis;

import com.example.hotels.model.Rate;
import com.example.hotels.store.RateDao;

import java.time.LocalDate;
import java.util.List;

public class LowestPriceService {
    private final RateDao rateDao;
    public LowestPriceService(RateDao rateDao) { this.rateDao = rateDao; }

    public List<Rate> lowestTen(int hotelId, int cityId, LocalDate from, LocalDate to) {
        return rateDao.lowestTenPerHotelCity(hotelId, cityId, from, to);
    }
}
