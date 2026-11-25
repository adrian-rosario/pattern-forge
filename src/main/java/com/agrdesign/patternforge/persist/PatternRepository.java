package com.agrdesign.patternforge.persist;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data JPA repository for the saved pattern library. */
public interface PatternRepository extends JpaRepository<PatternRecord, Long> {
    List<PatternRecord> findAllByOrderByCreatedAtDesc();
}
