package com.cjlu.park.persist;

import com.cjlu.park.engine.RunConfig;
import com.cjlu.park.model.RideStats;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The CSV export is a convenience for spreadsheets, not the system's storage. */
public class CsvExporterTest {

    @Test
    public void exportingWritesOneRowPerRide() throws IOException {
        RunConfig config = new RunConfig("CJLU Theme Park", 0, 600, 8, 5L);
        RunRecord record = new RunRecord("R100", "FIFO", "Uniform", 5L, config,
                LocalDateTime.of(2026, 12, 1, 18, 0));
        record.getRideStats().put("Carousel",
                new RideStats("Carousel", 310, 4, 200, 1200, 18, 0.512));
        record.getRideStats().put("Tea Cups",
                new RideStats("Tea Cups", 120, 9, 90, 540, 22, 0.301));

        Path target = Files.createTempFile("runs", ".csv");
        int rows = new CsvExporter(target).export(List.of(record));

        List<String> lines = Files.readAllLines(target);
        assertEquals(2, rows);
        assertEquals(3, lines.size());
        assertTrue(lines.get(0).startsWith("run_id,policy,arrival"));
        assertTrue(lines.get(1).contains("R100"));
        assertTrue(lines.get(1).contains("Carousel"));
        Files.deleteIfExists(target);
    }

    @Test
    public void namesWithCommasAreQuoted() throws IOException {
        RunConfig config = new RunConfig("CJLU Theme Park", 0, 60, 1, 6L);
        RunRecord record = new RunRecord("R101", "FIFO", "Uniform", 6L, config);
        record.getRideStats().put("Tea, Cups",
                new RideStats("Tea, Cups", 5, 0, 5, 25, 6, 0.1));

        Path target = Files.createTempFile("runs-quoted", ".csv");
        new CsvExporter(target).export(List.of(record));

        assertTrue(Files.readAllLines(target).get(1).contains("\"Tea, Cups\""));
        Files.deleteIfExists(target);
    }
}
