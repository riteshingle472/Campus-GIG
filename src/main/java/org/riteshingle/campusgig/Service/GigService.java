package org.riteshingle.campusgig.Service;

import ch.qos.logback.core.encoder.EchoEncoder;
import lombok.RequiredArgsConstructor;
import org.hibernate.sql.Update;
import org.riteshingle.campusgig.Enum.*;
import org.riteshingle.campusgig.Exception.BadRequestException;
import org.riteshingle.campusgig.Exception.ForbiddenException;
import org.riteshingle.campusgig.Exception.InvalidStatusException;
import org.riteshingle.campusgig.Exception.ResourceNotFoundException;
import org.riteshingle.campusgig.Model.*;
import org.riteshingle.campusgig.Repository.*;
import org.riteshingle.campusgig.RequestDTO.BecomeGigRequestDTO;
import org.riteshingle.campusgig.RequestDTO.JobApplicationFilterAndSortingRequestDTO;
import org.riteshingle.campusgig.RequestDTO.JobApplicationRequestDTO;
import org.riteshingle.campusgig.RequestDTO.UpdateJobApplicationRequestDTO;
import org.riteshingle.campusgig.ResponseDTO.GigResponseDTO;
import org.riteshingle.campusgig.ResponseDTO.JobApplicationSortingAndFilteringResponseDTO;
import org.riteshingle.campusgig.ResponseDTO.SkillResponseDTO;
import org.riteshingle.campusgig.Specification.GigSpecification;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Transactional
@RequiredArgsConstructor
public class GigService {
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final JobApplicationRepository jobApplicationRepository;
    private final AuthService authService;
    private final UserSkillsRepository userSkillsRepository;
    private final UserEntityRepository userEntityRepository;
    private final SkillsRepository skillsRepository;
    private final GigRepository gigRepository;
    private final JobRepository jobRepository;
    private final NotificationService notificationService;

//    Add User Skills
    @Transactional
    public void addSkills(List<Long> skillIds) {
//        Get current profile
        UserEntity currentProfile = authService.getCurrentProfile();
        Roles roles = currentProfile.getRoles().iterator().next();

//        Check user is verified or not
        if (!currentProfile.getIsVerified())
            throw new ForbiddenException("User is not verified ..");

//        Check gig
        if (!roles.equals(Roles.GIG))
            throw new ForbiddenException("Only gig can add skills ..");

        GIG gig = currentProfile.getGig();

//        Get GIG existing skills
        List<Long> userExistingSkills = userSkillsRepository.findSkillIdsByGigId(gig.getId());

//        Filter skills from existing skills
        List<Long> newSkills = skillIds.stream().distinct().filter(id -> !userExistingSkills.contains(id)).toList();

//        Find Skills by ID in List
        List<Skills> skills = skillsRepository.findAllByIdInAndSkillStatus(newSkills,SkillStatus.APPROVED);

//        If List is empty then do nothing
        if (newSkills.isEmpty())
            return;

//        Skills list size and Distinct skill list size if both are different then throw Exception Invalid skill selection
        if (skills.size() != newSkills.size())
            throw new BadRequestException("Invalid skill selected");

//        Setting skills in current logged-in user profile
        List<UserSkills> userSkills = skills.stream().map(skill -> new UserSkills(gig, skill)).toList();
        gig.getUserSkills().addAll(userSkills);

//        save gig in DB
        gigRepository.save(gig);
    }

//    Become a GIG
    @Transactional
    public void becomeGig(BecomeGigRequestDTO dto) {
//        Get Current Logged-in Profile
        UserEntity currentProfile = authService.getCurrentProfile();

//        Check user is verified or not
        if (!currentProfile.getIsVerified()) throw new ForbiddenException("User is not verified ..");
        if (currentProfile.getGig() != null) throw new ForbiddenException("Only User can become a gig..");

//        Validate Availability Status
        AvailabilityStatus availabilityStatus;
        try {availabilityStatus = AvailabilityStatus.valueOf(dto.getAvailabilityStatus().trim().toUpperCase());}
        catch (IllegalArgumentException e) {throw new InvalidStatusException("Invalid Availability Status.."); }

//        Validate Job Category
        JobCategory jobCategory;
        try {jobCategory = JobCategory.valueOf( dto.getJobCategory().trim().toUpperCase());}
        catch (IllegalArgumentException e) {throw new InvalidStatusException("Invalid Job Category..");}

//        Al least one or more than one skill is required
        if (dto.getSkillsId() == null || dto.getSkillsId().isEmpty())
            throw new BadRequestException("At least one skill is required");

        List<Long> distinctSkillList = dto.getSkillsId().stream().distinct().toList();

//        Fetch All skills by id
        List<Skills> skills = skillsRepository.findAllByIdInAndSkillStatus(distinctSkillList, SkillStatus.APPROVED);

        if (skills.size() != distinctSkillList.size())
            throw new RuntimeException("One or more skills not found");

//        Create GIG
        GIG gig = GIG.builder()
                .user(currentProfile)
                .title(dto.getTitle())
                .jobCategory(jobCategory)
                .description(dto.getDescription())
                .availabilityStatus(availabilityStatus)
                .college(dto.getCollege())
                .department(dto.getDepartment())
                .semester(dto.getSemester())
                .build();

//        Set User Skills
        List<UserSkills> userSkills = skills.stream().map(skill -> new UserSkills(gig, skill)).toList();
        gig.setUserSkills(userSkills);

//        Set Role Client to GIG
        currentProfile.getRoles().clear();
        currentProfile.getRoles().add(Roles.GIG);

//        Save in DB
        userEntityRepository.save(currentProfile);
        gigRepository.save(gig);
    }


//    GET CURRENT GIG PROFILE
    public GigResponseDTO getMyGigProfile() {
//        Get Current Logged-in Profile
        UserEntity currentProfile = authService.getCurrentProfile();

        if(!currentProfile.getIsVerified()) throw new ForbiddenException("User is not verified ..");
        if(currentProfile.getGig() == null) throw new ResourceNotFoundException("Gig profile not found ..");

        String key = "GIG:"+currentProfile.getGig().getId();
        try {
            String cache = stringRedisTemplate.opsForValue().get(key);
            if(cache != null){
                return objectMapper.readValue(cache, new TypeReference<>() {});
            }
        }catch(Exception e){
            stringRedisTemplate.delete(key);
        }

//        Check user is verified

//        Get current user's GIG profile
        GIG gig = currentProfile.getGig();
        GigResponseDTO gigResponseDTO = gigResponseDTO(gig, currentProfile);

        stringRedisTemplate.opsForValue().set(key,objectMapper.writeValueAsString(gigResponseDTO),15,TimeUnit.MINUTES);
        return gigResponseDTO;
    }

//    Get GIG Profile by ID
    @Cacheable(value = "GIG",key = "'GIG:'+ #gigId")
    public GigResponseDTO getGigProfileById(Long gigId) {
//        Fetch GIG by id
        GIG gig = gigRepository.findById(gigId).orElseThrow(() -> new ResourceNotFoundException("Gig not found with ID: " + gigId));
        UserEntity user = gig.getUser();
        return gigResponseDTO(gig,user);
    }

//    EDIT CURRENT GIG PROFILE
    @Transactional
    public GigResponseDTO editGigProfile(BecomeGigRequestDTO dto) {
//        Get Curren Logged-in Profile
        UserEntity currentProfile = authService.getCurrentProfile();

        // Check user is verified
        if (!currentProfile.getIsVerified()) throw new ForbiddenException("User is not verified ..");
        if (currentProfile.getGig() == null) throw new ResourceNotFoundException("Gig profile not found ..");

        // Get existing GIG profile
        GIG gig = currentProfile.getGig();

//        Update Job Category
        if (dto.getJobCategory() != null) {
            try {
                JobCategory jobCategory = JobCategory.valueOf(dto.getJobCategory().trim().toUpperCase());
                gig.setJobCategory(jobCategory);
            }
            catch(IllegalArgumentException e) {throw new InvalidStatusException("Invalid Job Category..");}
        }

//        Update Availability Status
        if (dto.getAvailabilityStatus() != null) {
            try {
                AvailabilityStatus availabilityStatus =AvailabilityStatus.valueOf(dto.getAvailabilityStatus().trim().toUpperCase());
                gig.setAvailabilityStatus(availabilityStatus);
            }
            catch (IllegalArgumentException e) {throw new InvalidStatusException("Invalid Availability Status..");}
        }

        if (dto.getTitle() != null) gig.setTitle(dto.getTitle());
        if(dto.getDescription() != null) gig.setDescription(dto.getDescription());
        if(dto.getCollege() != null) gig.setCollege(dto.getCollege());
        if (dto.getDepartment() != null) gig.setDepartment(dto.getDepartment());
        if (dto.getSemester() != null) gig.setSemester(dto.getSemester());

        // Save existing GIG
        gigRepository.save(gig);
        stringRedisTemplate.delete("GIG:"+gig.getId());
        return gigResponseDTO(gig,currentProfile);
    }


    public void applyForJob(JobApplicationRequestDTO dto) {
//        Get Current Logged-in Profile
        UserEntity currentProfile = authService.getCurrentProfile();
        Roles roles = currentProfile.getRoles().iterator().next();

//        Check user is verified or not
        if (!currentProfile.getIsVerified())
            throw new ForbiddenException("User is not verified ..");

        if (!roles.equals(Roles.GIG))
            throw new ForbiddenException("Only gig can apply for Job ..");

        GIG gig = currentProfile.getGig();
        Long jobId = dto.getJobId();

        Job job = jobRepository.findById(jobId).orElseThrow(() ->new ResourceNotFoundException("Job not found.."));

//        Check Job Status must open
        if (!job.getJobStatus().equals(JobStatus.OPEN)) throw new InvalidStatusException("Job is : " + job.getJobStatus().name());

//        Delivery date can't be after Job Deadline
        if (dto.getDeliveryDate().isAfter(job.getDeadline())) throw new BadRequestException("Delivery date cannot be after the job deadline");
//        Bid amount can't 0
        if (dto.getBidAmount().compareTo(job.getBudget()) > 0) throw new BadRequestException("Bid amount cannot exceed the job budget");
//        Delivery date can't in past
        if (dto.getDeliveryDate().isBefore(LocalDate.now())) throw new BadRequestException("Delivery date cannot be in the past");

//        Check Job Application already exists
        Optional<JobApplication> existingApplication = jobApplicationRepository.findByGigAndJobAndJobApplicationStatus(
                gig.getId(),
                job.getId(),
                JobApplicationStatus.APPLIED
        );

//        Throw Exception If Job Application is Present
        if (existingApplication.isPresent()) {
            JobApplication application = existingApplication.get();

            if (application.getJobApplicationStatus() == JobApplicationStatus.APPLIED)
                throw new InvalidStatusException("You already applied for the job ..");

            if (application.getJobApplicationStatus() == JobApplicationStatus.REJECTED
                    || application.getJobApplicationStatus() == JobApplicationStatus.SHORTLISTED
                    || application.getJobApplicationStatus() == JobApplicationStatus.WITHDRAWN
                    || application.getJobApplicationStatus() == JobApplicationStatus.ACCEPTED) {
                throw new InvalidStatusException("You cannot apply for job because your job application is : "+application.getJobApplicationStatus());
            }
        }

//        Create Job Application and Save in DB
        JobApplication newJobApplication = JobApplication.builder()
                .coverLetter(dto.getCoverLetter())
                .bidAmount(dto.getBidAmount())
                .job(job)
                .jobApplicationStatus(JobApplicationStatus.APPLIED)
                .deliveryDate(dto.getDeliveryDate())
                .gig(gig)
                .build();

        jobApplicationRepository.save(newJobApplication);

        notificationService.notify(job.getClient(),NotificationType.NEW_PROPOSAL, "New Job Proposal",
                currentProfile.getFirstName() + " has submitted a proposal for \"" + job.getTitle() + "\".",
                job.getId()
        );
    }

//    Withdrawn Job Application
    public void withdrawJobApplicationByJobId(Long jobId) {
//        Get job by id
        Job job = jobRepository.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found with ID : " + jobId + ".."));

//        Get Current Logged-in Profile
        UserEntity currentProfile = authService.getCurrentProfile();

        if (!currentProfile.getRoles().contains(Roles.GIG))
            throw new ForbiddenException("Only GIG can Withdraw Job ");

        GIG gig = currentProfile.getGig();

//        Check user is verified or not
        if (!currentProfile.getIsVerified())
            throw new RuntimeException("User is not verified ..");

//        Get Job Application
        JobApplication jobApplication = jobApplicationRepository.findByGigAndJobAndJobApplicationStatus(gig.getId(),job.getId(),JobApplicationStatus.APPLIED)
            .orElseThrow(() -> new ResourceNotFoundException("Job Application not found by Job Id : "+jobId));

//        Check GIG authority
        if (jobApplication.getGig() == null || !gig.getId().equals(jobApplication.getGig().getId()))
            throw new ForbiddenException("You are not authorized GIG to withdraw job application ..");

//        Check Job Application Status
        if (jobApplication.getJobApplicationStatus() == JobApplicationStatus.WITHDRAWN)
            throw new InvalidStatusException("Job Application is already withdrawn ..");

        if (jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.ACCEPTED)
                || jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.REJECTED)
                || jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.SHORTLISTED))
            throw new InvalidStatusException("Cannot withdraw application because Application is " + jobApplication.getJobApplicationStatus().name());

//        Set Job Application status WITHDRAWN and save in DB
        jobApplication.setJobApplicationStatus(JobApplicationStatus.WITHDRAWN);

        jobApplicationRepository.save(jobApplication);

        notificationService.notify(
                job.getClient(),
                NotificationType.CONTRACT_CANCELLED,
                "Proposal Withdrawn",
                gig.getUser().getFirstName() + " has withdrawn their proposal for \"" + job.getTitle() + "\".",
                jobApplication.getId()
        );
    }

//    Update Job Application
    public void updateJobApplication(Long jobApplicationId, UpdateJobApplicationRequestDTO dto) {
//        Get Job Application by ID
        JobApplication jobApplication = jobApplicationRepository.findById(jobApplicationId).orElseThrow(() -> new ResourceNotFoundException("Job Application not found by ID : " + jobApplicationId));
//        Get Current Logged-in Profile
        UserEntity currentProfile = authService.getCurrentProfile();

//        Check user is verified or not
        if (!currentProfile.getIsVerified())
            throw new ForbiddenException("User is not verified ..");

//        Only GIG can Update Application
        if (!currentProfile.getRoles().contains(Roles.GIG))
            throw new ForbiddenException("Only GIG can Update there Job Application : ");

        GIG gig = currentProfile.getGig();

//        Check GIG Authority
        if (jobApplication.getGig() == null || !jobApplication.getGig().getId().equals(gig.getId()))
            throw new ForbiddenException("You are not authorized to update Job Application ..\n");

        if (jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.WITHDRAWN)
                || jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.REJECTED)
                || jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.ACCEPTED)
                || jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.SHORTLISTED))
            throw new InvalidStatusException("You can't update your job application because your job application is : " + jobApplication.getJobApplicationStatus().name());

//        Set Application details and save in DB
        if (dto.getBidAmount() != null) jobApplication.setBidAmount(dto.getBidAmount());
        if (dto.getDeliveryDate() != null) jobApplication.setDeliveryDate(dto.getDeliveryDate());
        if (dto.getCoverLetter() != null) jobApplication.setCoverLetter(dto.getCoverLetter());
        jobApplicationRepository.save(jobApplication);
    }


//    Withdraw Job Application by ID
    public void withdrawJobApplicationByJobApplicationId(Long jobApplicationId) {
//        Get Job Application by Job Application ID
        JobApplication jobApplication = jobApplicationRepository.findById(jobApplicationId).orElseThrow(() -> new ResourceNotFoundException("Job Application not found ..."));
//        Get Current Logged-in Profile
        UserEntity currentProfile = authService.getCurrentProfile();

//        Check user is verified or not
        if (!currentProfile.getIsVerified())
            throw new ForbiddenException("User is not verified ..");

//        Only GIG can withdraw Application
        if (!currentProfile.getRoles().contains(Roles.GIG))
            throw new RuntimeException("Only GIG can Withdraw application" + currentProfile.getEmail());

//        Get User's GIG Profile
        GIG gig = currentProfile.getGig();

//        Check GIG Authority
        if (jobApplication.getGig() == null || !gig.getId().equals(jobApplication.getGig().getId()))
            throw new ForbiddenException("You are not authorized GIG to withdraw job application ..");

//        Check Application is already withdrawn ?
        if (jobApplication.getJobApplicationStatus() == JobApplicationStatus.WITHDRAWN)
            throw new InvalidStatusException("Job Application is already withdrawn ..");

        if (jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.ACCEPTED)
                || jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.REJECTED)
                || jobApplication.getJobApplicationStatus().equals(JobApplicationStatus.SHORTLISTED))
            throw new InvalidStatusException("Cannot withdraw application because Application is " + jobApplication.getJobApplicationStatus().name());

//        Save Changes
        jobApplication.setJobApplicationStatus(JobApplicationStatus.WITHDRAWN);

        jobApplicationRepository.save(jobApplication);

        Set<String> keys = stringRedisTemplate.keys("JobApplications:GIG:*");
        stringRedisTemplate.delete(keys);

        notificationService.notify(jobApplication.getJob().getClient(),NotificationType.CONTRACT_CANCELLED,"Proposal Withdrawn",
                currentProfile.getFirstName() + " has withdrawn their proposal for \""+ jobApplication.getJob().getTitle() + "\".",
                jobApplication.getId()
        );
    }

//    Get All Proposals by GIG
    public List<JobApplicationSortingAndFilteringResponseDTO> getAllJobApplication(JobApplicationFilterAndSortingRequestDTO dto, Pageable pageable) {
//        Get Current Logged-in Profile
        UserEntity currentProfile = authService.getCurrentProfile();

//        Only GIG can see their Job Application ( Proposal )
        if (!currentProfile.getRoles().contains(Roles.GIG))
            throw new ForbiddenException("Only GIG can see their Job Application..");

//        Check profile is verified
        if (!currentProfile.getIsVerified()) throw new ForbiddenException("User is GIG is not varified ..");

//        String key = "JobApplications:GIG:"+currentProfile.getGig().getId()
//                +":ApplicationStatus:"+dto.getApplicationStatus()
//                +":Direction:"+dto.getSortDirection()
//                +":Field:"+dto.getSortByField()
//                +":Max:"+dto.getMaxBidAmount()
//                +":Min:"+dto.getMinBidAmount();
//        try {
//            String json = stringRedisTemplate.opsForValue().get(key);
//            if(json != null && !json.isBlank()) return objectMapper.readValue(json, new TypeReference<>() {});
//        }catch (Exception e) {stringRedisTemplate.delete(key);}

        GIG gig = currentProfile.getGig();

//        Validate Job Application status
        JobApplicationStatus status;
        try {status = JobApplicationStatus.valueOf(dto.getApplicationStatus().trim().toUpperCase());}
        catch(Exception e){throw new InvalidStatusException("Invalid Job Application Status : " + dto.getApplicationStatus());}

//        Filter Job Application by their preferences
        Specification<JobApplication> specification = Specification.where(GigSpecification.hasGig(gig.getId()))
                .and(GigSpecification.budgetGraterThan(dto.getMinBidAmount()))
                .and(GigSpecification.budgetLessThan(dto.getMaxBidAmount()))
                .and(GigSpecification.hasStatus(status));

        //        stringRedisTemplate.opsForValue().set(key,objectMapper.writeValueAsString(proposals),15, TimeUnit.MINUTES);
        return jobApplicationRepository
                .findAll(specification, pageable)
                .stream()
                .map(this::jobApplicationSortingAndFilteringResponseDTO)
                .toList();
    }


//    helper methods
    private JobApplicationSortingAndFilteringResponseDTO jobApplicationSortingAndFilteringResponseDTO(JobApplication jobApplication) {
        return JobApplicationSortingAndFilteringResponseDTO.builder()
                .id(jobApplication.getId())
                .jobId(jobApplication.getJob().getId())
                .jobTitle(jobApplication.getJob().getTitle())
                .budget(jobApplication.getBidAmount())
                .applyAt(jobApplication.getCreatedAt())
                .jobApplicationStatus(jobApplication.getJobApplicationStatus())
                .coverLetter(jobApplication.getCoverLetter())
                .deliveryDate(jobApplication.getDeliveryDate())
                .build();
    }

    private GigResponseDTO gigResponseDTO(GIG gig,UserEntity currentProfile){
        List<SkillResponseDTO> skills = gig.getUserSkills().stream()
                .map(us -> SkillResponseDTO.builder()
                        .id(us.getSkill().getId())
                        .skill(us.getSkill().getSkill())
                        .skillStatus(us.getSkill().getSkillStatus())
                        .build())
                .toList();

        return GigResponseDTO.builder()
                .id(gig.getId())
                .gigFirstName(currentProfile.getFirstName())
                .gigLastName(currentProfile.getLastName())
                .gigEmail(currentProfile.getEmail())
                .isVerified(currentProfile.getIsVerified())
                .gigPhoneNumber(currentProfile.getPhoneNumber())
                .totalRating(currentProfile.getTotalRatings())
                .averageRating(currentProfile.getAverageRating())
                .title(gig.getTitle())
                .jobCategory(gig.getJobCategory().name())
                .description(gig.getDescription())
                .availabilityStatus(gig.getAvailabilityStatus())
                .college(gig.getCollege())
                .department(gig.getDepartment())
                .semester(gig.getSemester())
                .gigSkills(skills)
                .build();
    }
}