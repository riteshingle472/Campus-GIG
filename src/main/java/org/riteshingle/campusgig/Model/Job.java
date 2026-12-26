package org.riteshingle.campusgig.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.riteshingle.campusgig.Enum.ExperienceLevel;
import org.riteshingle.campusgig.Enum.JobCategory;
import org.riteshingle.campusgig.Enum.JobStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tbl_job")
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Job Title is required")
    @Size(min = 3,max = 200, message = "Job Title must be between 3 to 100 character")
    private String  title;

    @Column(nullable = false)
    @NotBlank(message = "Job Description is required..")
    private String  description;

    @Column(nullable = false)
    @NotNull(message = "Job Budget is required..")
    @DecimalMin(value = "0.0", message = "Job budget must more than 0 or 0")
    private BigDecimal budget;

    @Column(nullable = false)
    @NotNull(message = "Deadline is required..")
    private LocalDate deadline;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ExperienceLevel experienceLevel;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private JobStatus jobStatus;  // OPEN , CLOSE , (DELETED -> Client)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobCategory category;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private UserEntity client;

    @ToString.Exclude
    @ManyToMany
    @JoinTable(
            name = "tbl_job_skills",
            joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skills> requiredSkills = new ArrayList<>();
    
    @CreationTimestamp
    @Column(updatable = false,nullable = false)
    private LocalDateTime publishAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
