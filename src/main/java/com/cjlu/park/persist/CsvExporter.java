package com.cjlu.park.persist;

import com.cjlu.park.model.RideStats;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Writes saved runs to a spreadsheet-friendly file. This is an export, not the
 * system's storage: the runs themselves live in the embedded database, and this
 * file can be deleted without losing anything.
 */
public class CsvExporter {

    private static final String HEADER = "run_id,policy,arrival,finished_at,ride,boarded,"
            + "abandoned,average_wait,max_wait,utilisation";

    private final Path file;

    public CsvExporter(Path file) {
        this.file = file;
    }

    /** @return the number of data rows written. */
    public int export(List<RunRecord> records) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        int rows = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (RunRecord record : records) {
                for (RideStats stats : record.getRideStats().values()) {
                    writer.write(line(record, stats));
                    writer.newLine();
                    rows++;
                }
            }
        }
        return rows;
    }

    public Path getFile() {
        return file;
    }

    private String line(RunRecord record, RideStats stats) {
        return String.join(",",
                escape(record.getRunId()),
                escape(record.getPolicyName()),
                escape(record.getArrivalName()),
                String.valueOf(record.getFinishedAt()),
                escape(stats.getRideName()),
                String.valueOf(stats.getBoarded()),
                String.valueOf(stats.getAbandoned()),
                String.format(Locale.ROOT, "%.2f", stats.getAverageWait()),
                String.valueOf(stats.getMaxWait()),
                String.format(Locale.ROOT, "%.3f", stats.getUtilisation()));
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.indexOf(',') < 0 && value.indexOf('"') < 0
                && value.indexOf('\n') < 0 && value.indexOf('\r') < 0) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
