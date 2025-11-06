package com.example.hotels;

import com.example.hotels.store.Db;
import org.junit.AfterClass;
import org.junit.BeforeClass;

public abstract class BaseTest {
    protected static Db db;

    @BeforeClass
    public static void beforeAll() {
        db = new Db("data/test-hotels.sqlite");
    }

    @AfterClass
    public static void afterAll() {
        if (db != null) db.close();
    }
}
