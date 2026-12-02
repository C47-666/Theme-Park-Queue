package com.cjlu.park.persist;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * File-backed implementation. Plain text I/O keeps the deliverable free of any
 * external service or driver; another backend would be a separate class.
 */
public class FileRunRepository implements RunRepository {

    private static final FileRunRepository INSTANCE = new FileRunRepository(
            Paths.get("data", "runs.csv"));

    private final Path file;

    private FileRunRepository(Path file) {
        this.file = file;
    }

    /** Singleton accessor: repositories are shared, not created per call site. */
    public static FileRunRepository getInstance() {
        return INSTANCE;
    }

    @Override
    public void save(RunRecord record) {
        try {
            Files.createDirectories(file.getParent());
            boolean newFile = !Files.exists(file);
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.APPEND)) {
                if (newFile) {
                    writer.write("runId,policy,arrival,seed,stats");
                    writer.newLine();
                }
                writer.write(record.toCsvLine());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IllegalStateException("could not save run " + record.getRunId(), e);
        }
    }

    @Override
    public List<RunRecord> findAll() {
        List<RunRecord> records = new ArrayList<>();
        if (!Files.exists(file)) {
            return records;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                RunRecord record = parse(line);
                if (record != null) {
                    records.add(record);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("could not read " + file, e);
        }
        return records;
    }

    @Override
    public RunRecord findById(String runId) {
        for (RunRecord record : findAll()) {
            if (record.getRunId().equals(runId)) {
                return record;
            }
        }
        return null;
    }

    private RunRecord parse(String line) {
        String[] parts = line.split(",", 5);
        if (parts.length < 4) {
            return null;
        }
        RunRecord record = new RunRecord(parts[0], parts[1], parts[2],
                Long.parseLong(parts[3]), null);
        if (parts.length == 5) {
            for (String token : parts[4].split(",")) {
                int split = token.indexOf('=');
                if (split > 0) {
                    String key = token.substring(0, split);
                    double value = Double.parseDouble(token.substring(split + 1));
                    record.getStats().put(key, value);
                }
            }
        }
        return record;
    }

    /** Exposed for tests so that they can write into a temporary file. */
    public static FileRunRepository at(Path path) {
        return new FileRunRepository(path);
    }

    public Path getFile() {
        return file;
    }

    /** Convenience used by the comparison feature. */
    public Map<String, RunRecord> findAllById() {
        Map<String, RunRecord> byId = new LinkedHashMap<>();
        for (RunRecord record : findAll()) {
            byId.put(record.getRunId(), record);
        }
        return byId;
    }
}
