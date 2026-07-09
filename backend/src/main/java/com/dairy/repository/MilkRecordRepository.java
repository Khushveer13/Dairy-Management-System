package com.dairy.repository;

import com.dairy.model.MilkRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MilkRecordRepository extends JpaRepository<MilkRecord, Long> {
    List<MilkRecord> findByCowId(Long cowId);
    List<MilkRecord> findByDateBetween(LocalDate startDate, LocalDate endDate);
    Optional<MilkRecord> findByCowIdAndDate(Long cowId, LocalDate date);
}
