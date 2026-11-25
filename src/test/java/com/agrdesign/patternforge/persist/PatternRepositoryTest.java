package com.agrdesign.patternforge.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class PatternRepositoryTest {

    @Autowired PatternRepository repository;

    @Test
    void savesAndAssignsId() {
        PatternRecord saved = repository.save(
                new PatternRecord("photo.png", 10, 20, 64, 64, "OFFSET", "basic-offset"));
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void listsNewestFirst() throws InterruptedException {
        repository.save(new PatternRecord("a.png", 0, 0, 8, 8, "OFFSET", "basic-offset"));
        Thread.sleep(5);
        repository.save(new PatternRecord("b.png", 0, 0, 8, 8, "MIRROR", "basic-offset"));

        var all = repository.findAllByOrderByCreatedAtDesc();
        assertEquals(2, all.size());
        assertEquals("b.png", all.get(0).getSourceName());
    }
}
