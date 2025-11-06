PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS hotel (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS city (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS rate (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  hotel_id INTEGER NOT NULL REFERENCES hotel(id),
  city_id  INTEGER NOT NULL REFERENCES city(id),
  stay_date DATE NOT NULL,
  price_cents INTEGER NOT NULL,
  currency TEXT NOT NULL DEFAULT 'USD',
  source TEXT NOT NULL,
  collected_at DATETIME NOT NULL DEFAULT (datetime('now')),
  UNIQUE (hotel_id, city_id, stay_date, source)
);

CREATE INDEX IF NOT EXISTS idx_rate_hotel_city_date ON rate(hotel_id, city_id, stay_date);
