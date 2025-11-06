package com.example.hotels;

import org.junit.Test;
import java.sql.ResultSet;

import static org.junit.Assert.assertTrue;

public class DbTest extends BaseTest {

    @Test
    public void schemaExists() throws Exception {
        var c = db.conn();
        try (var rs = c.getMetaData().getTables(null, null, "rate", null)) {
            assertTrue("rate table should exist", rs.next());
        }
    }
}
