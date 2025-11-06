package com.example.hotels.scrape;

import java.time.LocalDate;

/** Fetch price (in cents) for (hotelName, cityName, checkInDate) or null if unavailable. */
public interface Scraper {
    Integer fetchPriceCents(String hotelName, String cityName, LocalDate checkInDate);
    String sourceName();
}
