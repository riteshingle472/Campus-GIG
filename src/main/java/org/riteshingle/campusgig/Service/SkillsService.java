package org.riteshingle.campusgig.Service;

import lombok.RequiredArgsConstructor;
import org.riteshingle.campusgig.Enum.SkillStatus;
import org.riteshingle.campusgig.Exception.BadRequestException;
import org.riteshingle.campusgig.Exception.ConflictException;
import org.riteshingle.campusgig.Exception.ForbiddenException;
import org.riteshingle.campusgig.Exception.ResourceNotFoundException;
import org.riteshingle.campusgig.Model.Skills;
import org.riteshingle.campusgig.Repository.SkillsRepository;
import org.riteshingle.campusgig.ResponseDTO.SkillResponseDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillsService {
    private final SkillsRepository skillsRepository;
    private static final String SKILL_PATTERN = "^[A-Z0-9]+(-[A-Z0-9]+)*$";

//    Get Skills
    public List<SkillResponseDTO> getSkills(Pageable pageable){
//        fetching skills
        List<Skills> skills = skillsRepository.skills(pageable);
//        return in response DTO List
        return skills.stream().map(this::skillResponseDTO).toList();
    }

    public List<SkillResponseDTO> searchSkill(Pageable pageable,String keyword){
//        fetching skills
        List<Skills> skills = skillsRepository.searchSkills(keyword,pageable);
//        return in response DTO List
        return skills.stream().map(this::skillResponseDTO).toList();
    }

//    Skill by ID
    public SkillResponseDTO getSkill(Long id){
//        Find skill by ID and return in skill response
        Skills skill = skillsRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Skill not found with id : " + id));

        if(skill.getSkillStatus() != SkillStatus.APPROVED)
            throw new ForbiddenException("This skill is not available for use");

        return skillResponseDTO(skill);
    }

//    ADMIN Only () ->
//    Add Skill
    public void addSkill(String skill){
//        Check Skill is already exists ?
        Boolean exists = skillsRepository.existsBySkill(skill);
        if(exists) throw new ConflictException("skill already Exist");

        if (!skill.matches("^[A-Z0-9]+(-[A-Z0-9]+)*$")) {
            throw new BadRequestException("Skill must be in uppercase kebab-case format");
        }

        Skills skills = Skills.builder().skill(skill).skillStatus(SkillStatus.PENDING).build();
        skillsRepository.save(skills);
    }

//   helper methods
//    Skill response DTO () ->
    private SkillResponseDTO skillResponseDTO(Skills skills){
        return SkillResponseDTO.builder()
                .id(skills.getId())
                .skillStatus(skills.getSkillStatus())
                .skill(skills.getSkill())
                .build();
    }
}
