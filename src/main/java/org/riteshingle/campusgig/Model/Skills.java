package org.riteshingle.campusgig.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.riteshingle.campusgig.Enum.SkillStatus;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "tbl_skills")
public class Skills {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Skill is required..")
    @Column(nullable = false,updatable = false)
    private String skill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillStatus skillStatus;

    @OneToMany(mappedBy = "skill")
    private List<UserSkills> userSkills = new ArrayList<>();
}