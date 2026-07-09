package com.dairy.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class VaccinationDTO {
    private Long vaccineId;
    private Long cowId;
    private String cowTagNumber;
    private String vaccineName;
    private LocalDate dateGiven;
    private LocalDate nextDue;
    private String status; // e.g. OVERDUE, UPCOMING, COMPLETED
}
