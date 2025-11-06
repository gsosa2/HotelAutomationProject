// src/main/java/com/example/hotels/scrape/priceline/PricelineScraper.java
package com.example.hotels.scrape.priceline;

import com.example.hotels.scrape.Scraper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class PricelineScraper implements Scraper {
    private final boolean headless;

    public PricelineScraper(boolean headless) {
        this.headless = headless;
    }

    @Override public String sourceName() { return "priceline"; }

    @Override
    public Integer fetchPriceCents(String hotelName, String cityName, LocalDate date) {
        WebDriverManager.firefoxdriver().setup();

        FirefoxOptions options = new FirefoxOptions();
        if (headless) options.addArguments("--headless");
        // Make headless look more like a real browser
        options.addArguments("--width=1280", "--height=1000");
        options.addPreference("intl.accept_languages", "en-US,en");
        // options.addPreference("general.useragent.override", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10.15; rv:128.0) Gecko/20100101 Firefox/128.0");

        // Allow overriding Firefox binary if you installed it in a custom path
        String binary = System.getProperty("firefox.binary");
        if (binary != null && !binary.isBlank()) options.setBinary(binary);

        WebDriver driver = new FirefoxDriver(options);
        driver.manage().timeouts().implicitlyWait(2, TimeUnit.SECONDS);

        try {
            String url = "https://www.priceline.com/stay/search/" +
                    "?search_type=HOTEL" +
                    "&location=" + urlEncode(cityName) +
                    "&date_checkin=" + date +
                    "&date_checkout=" + date.plusDays(1);
            driver.get(url);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));

            // Basic “page ready” condition: there should be at least one hotel card or a results container
            ExpectedCondition<Boolean> resultsLoaded = d -> {
                if (d == null) return false;
                // Captcha / bot wall check
                String t = d.getTitle().toLowerCase();
                if (t.contains("robot") || t.contains("captcha")) return true;
                List<WebElement> cards = d.findElements(By.cssSelector("[data-testid*='hotel-card'], [data-testid*='HotelCard'], [data-testid*='hotelCard']"));
                return !cards.isEmpty();
            };
            wait.until(resultsLoaded);

            // If we hit a robot/captcha wall, bail early so caller can handle gracefully
            String title = driver.getTitle().toLowerCase();
            if (title.contains("robot") || title.contains("captcha")) {
                System.out.println("Captcha/bot wall encountered.");
                return null;
            }

            // Try a few times: scroll to load, then search cards
            int attempts = 0;
            while (attempts++ < 3) {
                // Scroll to trigger lazy-load
                for (int i = 0; i < 5; i++) {
                    ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 800);");
                    Thread.sleep(600);
                }

                List<WebElement> cards = driver.findElements(By.cssSelector("[data-testid*='hotel-card'], [data-testid*='HotelCard'], [data-testid*='hotelCard']"));
                WebElement match = findCardByName(cards, hotelName);

                if (match != null) {
                    Integer cents = extractPriceCents(match);
                    if (cents != null && cents > 0) return cents;

                    // Fallback: parse any price-looking number from the card text
                    String text = match.getText();
                    String digits = text.replaceAll("(?s).*?\\$?([0-9]{2,4})(?:[^0-9].*)?$", "$1");
                    if (digits.matches("[0-9]{2,4}")) return Integer.parseInt(digits) * 100;
                }

                // Backoff and retry
                Thread.sleep(1200L * attempts);
            }

            // As a final fallback: if the exact hotel name wasn’t found, take the first card price
            List<WebElement> cards = driver.findElements(By.cssSelector("[data-testid*='hotel-card'], [data-testid*='HotelCard'], [data-testid*='hotelCard']"));
            if (!cards.isEmpty()) {
                Integer cents = extractPriceCents(cards.get(0));
                if (cents != null && cents > 0) return cents;
            }

            return null;

        } catch (Exception e) {
            return null;
        } finally {
            driver.quit();
        }
    }

    private static WebElement findCardByName(List<WebElement> cards, String hotelName) {
        String needle = hotelName.toLowerCase().trim();
        for (WebElement card : cards) {
            try {
                if (card.getText().toLowerCase().contains(needle)) return card;
            } catch (StaleElementReferenceException ignored) {}
        }
        return null;
    }

    private static Integer extractPriceCents(WebElement card) {
        // Try common price selectors
        String[] csses = new String[] {
                "[data-testid='price']", "[data-testid*='Price']",
                "[class*='price']", "[class*='Price']"
        };
        for (String sel : csses) {
            try {
                WebElement el = card.findElement(By.cssSelector(sel));
                String digits = el.getText().replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) return Integer.parseInt(digits) * 100;
            } catch (NoSuchElementException ignored) {}
        }
        return null;
    }

    private static String urlEncode(String s) {
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}
