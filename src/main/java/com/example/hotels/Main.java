package com.example.hotels;

import com.example.hotels.analysis.LowestPriceService;
import com.example.hotels.export.WordExporter;
import com.example.hotels.model.Rate;
import com.example.hotels.scrape.Scraper;
import com.example.hotels.scrape.priceline.PricelineScraper;
import com.example.hotels.store.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class Main {

    private static final List<String> HOTELS = List.of(
        "Four Seasons", "Ritz-Carlton", "Park Hyatt", "St. Regis", "Waldorf Astoria"
    );

    private static final List<String> CITIES = List.of(
        "Las Vegas", "New York", "Miami", "Paris", "Los Angeles"
    );

    public static void main(String[] args) {
        Properties p = loadProps();
        String dbPath = p.getProperty("db.path", "data/hotels.sqlite");

        LocalDate start = LocalDate.of(2025, 11, 15);
        LocalDate end   = LocalDate.of(2026, 5, 1);

        Scraper scraper = new PricelineScraper(Boolean.parseBoolean(p.getProperty("headless", "true")));

        try (var db = new Db(dbPath)) {
            var hotelDao = new HotelDao(db.conn());
            var cityDao  = new CityDao(db.conn());
            var rateDao  = new RateDao(db.conn());
            var svc      = new LowestPriceService(rateDao);
            var exporter = new WordExporter();

            Map<String,Integer> hotelIds = new HashMap<>();
            Map<String,Integer> cityIds  = new HashMap<>();

            for (var h : HOTELS) hotelIds.put(h, hotelDao.upsertByName(h));
            for (var c : CITIES) cityIds.put(c, cityDao.upsertByName(c));

            // Iterate dates
            for (var date = start; !date.isAfter(end); date = date.plusDays(1)) {
                for (var h : HOTELS) {
                    for (var c : CITIES) {
                        Integer cents = scraper.fetchPriceCents(h, c, date);
                        if (cents != null) {
                            rateDao.upsert(new com.example.hotels.model.Rate(
                                null, hotelIds.get(h), cityIds.get(c), date, cents, "USD", scraper.sourceName()
                            ));
                            System.out.printf("Saved %s | %s | %s | $%.2f%n", h, c, date, cents/100.0);
                        } else {
                            System.out.printf("No price %s | %s | %s%n", h, c, date);
                        }
                        try { Thread.sleep(1500 + new java.util.Random().nextInt(1200)); } catch (InterruptedException ignored) {}
                    }
                }
            }

            // Export 10 cheapest
            new java.io.File("out").mkdirs();
            for (var h : HOTELS) {
                for (var c : CITIES) {
                    var rates = svc.lowestTen(hotelIds.get(h), cityIds.get(c), start, end);
                    if (!rates.isEmpty()) {
                        String path = "out/" + h.replaceAll("\s+","_") + "__" + c.replaceAll("\s+","_") + ".docx";
                        exporter.export(path, h, c, rates);
                        System.out.println("Wrote: " + path);
                    } else {
                        System.out.println("No data to export for " + h + " — " + c);
                    }
                }
            }
        }
    }

    private static Properties loadProps() {
        Properties p = new Properties();
        try (var in = Main.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in != null) p.load(in);
        } catch (IOException ignored) {}
        // Optional: allow overriding with file in working dir
        try (var in2 = new FileInputStream("application.properties")) {
            p.load(in2);
        } catch (IOException ignored) {}
        return p;
    }
}
