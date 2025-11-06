package com.example.hotels.export;

import com.example.hotels.model.Rate;
import org.apache.poi.xwpf.usermodel.*;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class WordExporter {
    public void export(String path, String hotel, String city, List<Rate> rates) {
        try (XWPFDocument doc = new XWPFDocument()) {
            XWPFParagraph title = doc.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run = title.createRun();
            run.setBold(true);
            run.setFontSize(16);
            run.setText(hotel + " — " + city + " (10 lowest prices)");

            int rows = Math.max(1, rates.size()) + 1;
            XWPFTable table = doc.createTable(rows, 3);
            table.getRow(0).getCell(0).setText("Date");
            table.getRow(0).getCell(1).setText("Price (USD)");
            table.getRow(0).getCell(2).setText("Source");

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d, yyyy");
            for (int i = 0; i < rates.size(); i++) {
                var r = rates.get(i);
                var row = table.getRow(i + 1);
                row.getCell(0).setText(r.stayDate().format(fmt));
                row.getCell(1).setText(String.format("%.2f", r.priceCents() / 100.0));
                row.getCell(2).setText(r.source());
            }

            try (FileOutputStream out = new FileOutputStream(path)) {
                doc.write(out);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
