package org.riteshingle.campusgig.Controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.riteshingle.campusgig.AdminRequestDTO.ResetPasswordRequestDTO;
import org.riteshingle.campusgig.AdminResponseDTO.*;
import org.riteshingle.campusgig.AdminRequestDTO.AdminAuthDTO;
//import org.riteshingle.campusgig.AdminRequestDTO.AdminSendMailRequestDTO;
import org.riteshingle.campusgig.ResponseDTO.*;
import org.riteshingle.campusgig.Service.AdminService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

//    Admin Sign-up
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AdminAuthDTO adminAuthDTO) {
        adminService.register(adminAuthDTO);
        return ResponseEntity.noContent().build();
    }

//    Admin Login
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody AdminAuthDTO adminAuthDTO, HttpServletResponse response) {
        return ResponseEntity.ok(adminService.login(adminAuthDTO, response));
    }

    //    Admin Login
    @GetMapping("/refresh-token")
    public ResponseEntity<Map<String, Object>> refreshToken(@CookieValue(value = "RefreshToken") String refreshToken ,HttpServletResponse response) {
        return ResponseEntity.ok(adminService.refreshToken(refreshToken, response));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admins")
    public ResponseEntity<List<AdminResponseDTO>> admins(@RequestParam(required = false,defaultValue = "1") int page,
                                                         @RequestParam(required = false,defaultValue = "10") int size,
                                                         @RequestParam(required = false,defaultValue = "ASC") String direction,
                                                         @RequestParam(required = false,defaultValue = "createdAt") String field,
                                                         @RequestParam(required = false) String status,
                                                         @RequestParam(required = false) String keyword){
        Pageable pageable = PageRequest.of(page-1,size,Sort.Direction.fromString(direction),field);
        return ResponseEntity.ok(adminService.admins(pageable,keyword,status));
    }

    @GetMapping("profile")
    public ResponseEntity<AdminResponseDTO> adminProfile(){
        return ResponseEntity.ok(adminService.adminProfile());
    }

    @GetMapping("profile/{id}")
    public ResponseEntity<AdminResponseDTO> adminProfileByID(@PathVariable Long id){
        return ResponseEntity.ok(adminService.adminProfileByID(id));
    }

    @PatchMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequestDTO dto) {
        adminService.resetPassword(dto.getOldPassword(),dto.getNewPassword(),dto.getConfirmPassword());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/forgot-password")
    public ResponseEntity<?> forgotPasswordOTP(@RequestParam String email) {
        adminService.forgetPasswordOTP(email);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email, @RequestParam String otp, @RequestParam String newPassword) {
        adminService.forgotPassword(email,otp,newPassword);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @PatchMapping("/admin-access")
    public ResponseEntity<Map<String, String>> adminAccess(@RequestParam Long id,@RequestParam String status) {
        adminService.adminAccess(status,id);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

//    Stats
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/stats")
    public ResponseEntity<AdminDashboardCardStatsResponseDTO> stats(@RequestParam(required = false) LocalDate from,
                                                                    @RequestParam(required = false) LocalDate to,
                                                                    @RequestParam(required = false,defaultValue = "APPLIED") String jobApplicationStatus,
                                                                    @RequestParam(required = false,defaultValue = "OPEN") String jobStatus,
                                                                    @RequestParam(required = false,defaultValue = "ACTIVE") String contractStatus,
                                                                    @RequestParam(required = false,defaultValue = "PENDING") String reportStatus){
        return ResponseEntity.ok(adminService.dashboardCardStats(from, to,jobApplicationStatus,jobStatus,contractStatus,reportStatus));
    }

//    Most Popular Job
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/popular-job")
    public ResponseEntity<List<AdminDashboardMostPopularJobResponseDTO>> mostPopularJob(@RequestParam(required = false) LocalDate from,
                                                                                        @RequestParam(required = false) LocalDate to) {
        return ResponseEntity.ok(adminService.mostPopularJob(from, to));
    }

//    Growth Chart
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/growth-chart")
    public ResponseEntity<List<GrowthChartResponseDTO>> growthChart(@RequestParam(required = false) LocalDate from,
                                                                    @RequestParam(required = false) LocalDate to) {
        return ResponseEntity.ok(adminService.growthChart(from,to));
    }

//    GIGs API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/gigs")
    public ResponseEntity<List<AdminGigResponseDTO>> gigs(@RequestParam(required = false, defaultValue = "1") int pageNumber,
                                                          @RequestParam(required = false, defaultValue = "10") int pageSize,
                                                          @RequestParam(required = false, defaultValue = "ASC") String direction,
                                                          @RequestParam(required = false, defaultValue = "createdAt") String field) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.Direction.fromString(direction), field);
        return ResponseEntity.ok(adminService.gigs(pageable));
    }

//    GIG API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/gig")
    public ResponseEntity<AdminGigResponseDTO> gig(@RequestParam Long id) {
        return ResponseEntity.ok(adminService.gig(id));
    }

//    Clients API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/clients")
    public ResponseEntity<List<AdminUserAndClientResponseDTO>> clients(@RequestParam(required = false, defaultValue = "1") int pageNumber,
                                                                       @RequestParam(required = false, defaultValue = "10") int pageSize,
                                                                       @RequestParam(required = false, defaultValue = "ASC") String direction,
                                                                       @RequestParam(required = false, defaultValue = "createdAt") String field) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.Direction.fromString(direction), field);
        return ResponseEntity.ok(adminService.clients(pageable));
    }

//    Client API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/client")
    public ResponseEntity<AdminUserAndClientResponseDTO> client(@RequestParam Long id) {
        return ResponseEntity.ok(adminService.client(id));
    }

//    job applications API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/job-applications")
    public ResponseEntity<List<AdminJobApplicationListResponseDTO>> jobApplications(@RequestParam(required = false, defaultValue = "1") int pageNumber,
                                                                                    @RequestParam(required = false, defaultValue = "10") int pageSize,
                                                                                    @RequestParam(required = false, defaultValue = "ASC") String direction,
                                                                                    @RequestParam(required = false, defaultValue = "createdAt") String field) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.Direction.fromString(direction), field);
        return ResponseEntity.ok(adminService.jobApplications(pageable));
    }

//    Job application API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/job-application")
    public ResponseEntity<AdminJobApplicationResponseDTO> jobApplication(@RequestParam Long id) {
        return ResponseEntity.ok(adminService.jobApplication(id));
    }

//    Jobs API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/jobs")
    public ResponseEntity<List<AdminJobResponseDTO>> jobs(@RequestParam(required = false, defaultValue = "1") int pageNumber,
                                                          @RequestParam(required = false, defaultValue = "10") int pageSize,
                                                          @RequestParam(required = false, defaultValue = "ASC") String direction,
                                                          @RequestParam(required = false, defaultValue = "publishAt") String field) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.Direction.fromString(direction), field);
        return ResponseEntity.ok(adminService.jobs(pageable));
    }

//    Job API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/job")
    public ResponseEntity<AdminJobResponseDTO> job(@RequestParam Long id) {
        return ResponseEntity.ok(adminService.job(id));
    }

//    Report API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/report")
    public ResponseEntity<AdminReportResponseDTO> report(@RequestParam Long id) {
        return ResponseEntity.ok(adminService.report(id));
    }

//    Reports API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/reports")
    public ResponseEntity<List<AdminReportListResponseDTO>> reports(@RequestParam(required = false, defaultValue = "1") int pageNumber,
                                                                    @RequestParam(required = false, defaultValue = "10") int pageSize,
                                                                    @RequestParam(required = false, defaultValue = "ASC") String direction,
                                                                    @RequestParam(required = false, defaultValue = "createdAt") String field) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.Direction.fromString(direction), field);
        return ResponseEntity.ok(adminService.reports(pageable));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/update-report")
    public ResponseEntity<?> updateReport(@RequestParam String status,@PathVariable Long id){
        adminService.updateReport(status,id);
        return ResponseEntity.noContent().build();
    }

    //    Technical Issue API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/technical-support")
    public ResponseEntity<AdminTechnicalSupportResponseDTO> technicalIssue(@RequestParam Long id) {
        return ResponseEntity.ok(adminService.technicalSupport(id));
    }

    //    Technical Issues API
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/technical-supports")
    public ResponseEntity<List<AdminTechnicalSupportResponseDTO>> technicalIssues(@RequestParam(required = false, defaultValue = "1") int pageNumber,
                                                                                  @RequestParam(required = false, defaultValue = "10") int pageSize,
                                                                                  @RequestParam(required = false, defaultValue = "ASC") String direction,
                                                                                  @RequestParam(required = false, defaultValue = "createdAt") String field) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.Direction.fromString(direction), field);
        return ResponseEntity.ok(adminService.technicalSupports(pageable));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/technical-support")
    public ResponseEntity<AdminTechnicalSupportResponseDTO> updateTechnicalIssue(@RequestParam Long id,@RequestParam String status) {
        adminService.updateTechnicalIssue(id,status);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/skills")
    public ResponseEntity<List<SkillResponseDTO>> skills(@RequestParam(required = false, defaultValue = "1") int pageNumber,
                                                         @RequestParam(required = false, defaultValue = "10") int pageSize,
                                                         @RequestParam(required = false, defaultValue = "ASC") String direction,
                                                         @RequestParam(required = false, defaultValue = "id") String field,
                                                         @RequestParam(defaultValue = "PENDING") String status) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.Direction.fromString(direction), field);
        return ResponseEntity.ok(adminService.pendingSkills(pageable,status));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/skill")
    public ResponseEntity<AdminTechnicalSupportResponseDTO> updateSkill(@RequestParam Long id,@RequestParam String status) {
        adminService.updateSkillStatus(id,status);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }



}
