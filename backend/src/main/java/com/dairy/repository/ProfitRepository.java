package com.dairy.repository;

import com.dairy.model.Profit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ProfitRepository extends JpaRepository<Profit, Long> {
    Optional<Profit> findByMonth(LocalDate month);
}
