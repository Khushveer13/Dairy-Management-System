package com.dairy.repository;

import com.dairy.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByType(String type);
    List<Expense> findByDateBetween(LocalDate startDate, LocalDate endDate);
}
