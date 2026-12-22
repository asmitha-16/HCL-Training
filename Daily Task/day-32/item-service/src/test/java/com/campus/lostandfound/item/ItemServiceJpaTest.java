package com.campus.lostandfound.item;

import com.campus.lostandfound.item.entity.FoundItemJpaEntity;
import com.campus.lostandfound.item.entity.LostReportJpaEntity;
import com.campus.lostandfound.item.repository.FoundItemRepository;
import com.campus.lostandfound.item.repository.LostReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ItemServiceJpaTest {

    @Autowired
    private LostReportRepository lostRepo;

    @Autowired
    private FoundItemRepository foundRepo;

    @Test
    void flywayMigrationsSeedDataAndJpqlQueriesWork() {
        assertEquals(2, lostRepo.count());
        assertEquals(1, lostRepo.findByTitleContainingIgnoreCase("MacBook").size());

        List<FoundItemJpaEntity> expiring = foundRepo.findExpiringUnclaimedItems(LocalDate.of(2026, 12, 15));
        assertEquals(1, expiring.size());
        assertEquals("FND-202", expiring.get(0).getFoundId());
    }

    @Test
    void dataPersistsAcrossApplicationRestarts(@TempDir Path tempDir) {
        String dbUrl = "jdbc:h2:file:" + tempDir.resolve("campus_restart_db").toAbsolutePath() + ";MODE=MySQL";

        // 1st app lifecycle: insert new lost report and close context
        try (ConfigurableApplicationContext ctx1 = new SpringApplicationBuilder(ItemServiceJpaApplication.class)
                .run("--server.port=0", "--spring.datasource.url=" + dbUrl)) {
            LostReportRepository repo1 = ctx1.getBean(LostReportRepository.class);
            repo1.save(new LostReportJpaEntity(
                    "LOST-999", "USR-STU-05", 1, 1, "iPad Pro 11",
                    "Lost in study room 2B", LocalDate.of(2026, 12, 14),
                    "Apple", "Silver", new BigDecimal("799.00"), "REPORTED"
            ));
            assertTrue(repo1.findById("LOST-999").isPresent());
        }

        // 2nd app lifecycle (restart): verify LOST-999 survives across restart
        try (ConfigurableApplicationContext ctx2 = new SpringApplicationBuilder(ItemServiceJpaApplication.class)
                .run("--server.port=0", "--spring.datasource.url=" + dbUrl)) {
            LostReportRepository repo2 = ctx2.getBean(LostReportRepository.class);
            LostReportJpaEntity reloaded = repo2.findById("LOST-999").orElseThrow();
            assertEquals("iPad Pro 11", reloaded.getTitle());
            assertEquals(3, repo2.count());
        }
    }
}
