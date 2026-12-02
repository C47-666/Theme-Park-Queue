package com.cjlu.park.persist;

import com.cjlu.park.engine.RunConfig;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/** FR-18 / FR-19: runs are stored and can be read back for comparison. */
public class FileRunRepositoryTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private RunRecord record(String id, double wait) {
        RunRecord record = new RunRecord(id, "FIFO", "Uniform", 42L, RunConfig.defaults());
        record.getStats().put("averageWait", wait);
        return record;
    }

    @Test
    public void savedRunCanBeReadBack() throws IOException {
        Path file = folder.newFolder("data").toPath().resolve("runs.csv");
        FileRunRepository repository = FileRunRepository.at(file);

        repository.save(record("R001", 12.5));

        List<RunRecord> all = repository.findAll();
        assertEquals(1, all.size());
        assertEquals("R001", all.get(0).getRunId());
        assertEquals(12.5, all.get(0).getStats().get("averageWait"), 0.001);
    }

    @Test
    public void findByIdReturnsTheMatchingRecord() throws IOException {
        Path file = folder.newFolder("data").toPath().resolve("runs.csv");
        FileRunRepository repository = FileRunRepository.at(file);

        repository.save(record("R001", 10.0));
        repository.save(record("R002", 20.0));

        assertNotNull(repository.findById("R002"));
        assertEquals(2, repository.findAll().size());
    }
}
