package com.campus.lostandfound.jpa;

import com.campus.lostandfound.jpa.entity.*;
import com.campus.lostandfound.jpa.repository.*;
import com.campus.lostandfound.jpa.service.ClaimHandoverTransactionService;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CampusJpaPart2Test {

    @Autowired private CategoryRepository catRepo;
    @Autowired private LocationRepository locRepo;
    @Autowired private FoundItemRepository foundRepo;
    @Autowired private ClaimRepository claimRepo;
    @Autowired private HandoverRepository handoverRepo;
    @Autowired private ClaimHandoverTransactionService txService;
    @Autowired private EntityManagerFactory emf;

    @BeforeEach
    void setup() {
        handoverRepo.deleteAll();
        claimRepo.deleteAll();
        foundRepo.deleteAll();
        catRepo.deleteAll();
        locRepo.deleteAll();

        CategoryEntity elec = catRepo.save(new CategoryEntity("ELECTRONICS", "Electronics"));
        LocationEntity lib = locRepo.save(new LocationEntity("LOC-LIB-01", "Main Library"));

        FoundItemEntity f1 = foundRepo.save(new FoundItemEntity("FND-201", elec, lib, "MacBook Air 13", LocalDate.of(2026, 12, 14), "LOCKER-E10"));
        FoundItemEntity f2 = foundRepo.save(new FoundItemEntity("FND-202", elec, lib, "Sony Headphones", LocalDate.of(2026, 12, 13), "LOCKER-E11"));

        claimRepo.save(new ClaimEntity("CLM-1", f1, "USR-STU-01", "GitHub Octocat sticker"));
        claimRepo.save(new ClaimEntity("CLM-2", f1, "USR-STU-02", "Guessing silver laptop"));
        claimRepo.save(new ClaimEntity("CLM-3", f2, "USR-STU-03", "Blue earpads"));
    }

    @Test
    void joinFetchEliminatesNPlusOneAndEnforcesNfr04Pagination() {
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        List<FoundItemEntity> items = foundRepo.findAllWithCategoryAndLocation();
        assertEquals(2, items.size());
        items.forEach(i -> {
            assertNotNull(i.getCategory().getDisplayName());
            assertNotNull(i.getLocation().getBuildingName());
        });
        assertEquals(1, stats.getPrepareStatementCount(), "JOIN FETCH must load items + category + location in 1 SQL query");

        Page<FoundItemEntity> page = txService.listFoundItemsPaginated(0, 500); // capped to 100
        assertEquals(100, page.getSize());
        assertEquals(2, page.getTotalElements());
    }

    @Test
    void concurrentClaimApprovalAllowsExactlyOneWinnerAndHandoverRollbackLeavesDataConsistent() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch startGate = new CountDownLatch(1);

        Callable<Boolean> approve1 = () -> {
            startGate.await();
            txService.approveClaimSafely("CLM-1", "USR-SEC-01");
            return true;
        };
        Callable<Boolean> approve2 = () -> {
            startGate.await();
            txService.approveClaimSafely("CLM-2", "USR-SEC-02");
            return true;
        };

        Future<Boolean> f1 = pool.submit(approve1);
        Future<Boolean> f2 = pool.submit(approve2);
        startGate.countDown();

        int successes = 0;
        int failures = 0;
        for (Future<Boolean> fut : List.of(f1, f2)) {
            try {
                if (Boolean.TRUE.equals(fut.get())) successes++;
            } catch (ExecutionException ex) {
                failures++;
            }
        }
        pool.shutdown();

        assertEquals(1, successes, "FR6: Exactly 1 claim must be approved under concurrency");
        assertEquals(1, failures, "FR6: Competing concurrent approval must be rejected");

        String winningClaimId = "APPROVED".equals(claimRepo.findById("CLM-1").orElseThrow().getStatus()) ? "CLM-1" : "CLM-2";

        // Handover rollback demo
        assertThrows(IllegalStateException.class,
                () -> txService.recordHandover(winningClaimId, "USR-SEC-01", "ID-9988", true));
        assertEquals(0, handoverRepo.count(), "Rollback must leave zero handover rows");
        assertEquals("APPROVED", claimRepo.findById(winningClaimId).orElseThrow().getStatus());
        assertEquals("CLAIM_APPROVED", foundRepo.findById("FND-201").orElseThrow().getStatus());

        // Successful handover
        HandoverEntity h = txService.recordHandover(winningClaimId, "USR-SEC-01", "ID-9988", false);
        assertNotNull(h.getHandoverId());
        assertEquals("HANDED_OVER", foundRepo.findById("FND-201").orElseThrow().getStatus());
    }

    @Test
    void optimisticLockingVersionConflictDetected() {
        FoundItemEntity a = foundRepo.findById("FND-202").orElseThrow();
        FoundItemEntity b = foundRepo.findById("FND-202").orElseThrow();

        a.setStatus("CLAIM_PENDING");
        foundRepo.saveAndFlush(a);

        b.setStatus("EXPIRED_FOR_DONATION");
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> foundRepo.saveAndFlush(b));
    }
}
