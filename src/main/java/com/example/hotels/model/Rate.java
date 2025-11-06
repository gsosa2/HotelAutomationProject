package com.example.hotels.model;
import java.time.LocalDate;
public record Rate(Integer id, int hotelId, int cityId, LocalDate stayDate, int priceCents, String currency, String source) {}
