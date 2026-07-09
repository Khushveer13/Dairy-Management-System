package com.dairy.repository;

import com.dairy.model.Vaccination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface VaccinationRepository extends JpaRepository<Vaccination, Long> {
    List<Vaccination> findByCowId(Long cowId);
    List<Vaccination> findByNextDueBefore(LocalDate date);
}
