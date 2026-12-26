package org.riteshingle.campusgig.RequestDTO;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class JobRequestDTO {
    private String draftId;
    private String title;
    private String description;
    private String experienceLevel;
    private String jobCategory;
    private LocalDate deadline;
    private BigDecimal budget;
    private String jobStatus;
    private List<Long> requiredSkillId;
}
