package org.riteshingle.campusgig;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.riteshingle.campusgig.Exception.ForbiddenException;
import org.riteshingle.campusgig.Exception.ResourceNotFoundException;
import org.riteshingle.campusgig.Model.UserEntity;
import org.riteshingle.campusgig.Model.TechnicalSupport;
import org.riteshingle.campusgig.Enum.TechnicalSupportStatus;
import org.riteshingle.campusgig.Repository.TechnicalSupportRepository;
import org.riteshingle.campusgig.Service.AuthService;
import org.riteshingle.campusgig.Service.EmailService;
import org.riteshingle.campusgig.Service.TechnicalSupportService;
import org.riteshingle.campusgig.RequestDTO.TechnicalSupportRequestDTO;
import org.riteshingle.campusgig.ResponseDTO.TechnicalSupportResponseDTO;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class TechnicalSupportServiceTest {

    @Mock
    private EmailService emailService;

    @Mock
    private AuthService authService;

    @Mock
    private TechnicalSupportRepository technicalSupportRepository;

    @InjectMocks
    private TechnicalSupportService technicalSupportService;

    @Mock
    private UserEntity currentProfile;

    @Mock
    private TechnicalSupport technicalSupport;

    @Mock
    private UserEntity reporter;

    @Test
    void postTechnicalIssue_shouldSaveIssueAndSendEmail_whenDataIsValid() {

        // Arrange
        TechnicalSupportRequestDTO dto = new TechnicalSupportRequestDTO();
        dto.setSubject("Login Issue");
        dto.setDescription("I am unable to login into my account");

        when(authService.getCurrentProfile()).thenReturn(currentProfile);

        when(currentProfile.getFirstName()).thenReturn("Ritesh");
        when(currentProfile.getLastName()).thenReturn("Ingle");
        when(currentProfile.getEmail()).thenReturn("ritesh@gmail.com");

        // Act
        TechnicalSupportResponseDTO result = technicalSupportService.postTechnicalIssue(dto);

        // Assert
        verify(emailService).sendMail(
                eq("ritesh@gmail.com"),
                eq("Technical Issue Received – Campus GIG Support"),
                contains("Login Issue")
        );

        verify(technicalSupportRepository).save(any(TechnicalSupport.class));

        assertNotNull(result);
        assertEquals("Login Issue", result.getSubject());
        assertEquals("I am unable to login into my account", result.getDescription());
        assertEquals(TechnicalSupportStatus.PENDING, result.getStatus());
    }

    @Test
    void getMyTechnicalIssueById_shouldReturnIssue_whenUserIsOwner() {

        // Arrange
        Long issueId = 5L;
        Long userId = 10L;

        LocalDateTime createdAt = LocalDateTime.now();

        when(technicalSupportRepository.findById(issueId))
                .thenReturn(Optional.of(technicalSupport));

        when(technicalSupport.getReporter()).thenReturn(reporter);
        when(reporter.getId()).thenReturn(userId);

        when(technicalSupport.getId()).thenReturn(issueId);
        when(technicalSupport.getSubject()).thenReturn("Login Issue");
        when(technicalSupport.getDescription())
                .thenReturn("Unable to login into my account");
        when(technicalSupport.getStatus())
                .thenReturn(TechnicalSupportStatus.PENDING);
        when(technicalSupport.getCreatedAt()).thenReturn(createdAt);

        // Act

        TechnicalSupportResponseDTO result =
                technicalSupportService.getMyTechnicalIssueById(issueId, userId);

        // Assert

        assertNotNull(result);
        assertEquals(issueId, result.getId());
        assertEquals("Login Issue", result.getSubject());
        assertEquals(TechnicalSupportStatus.PENDING, result.getStatus());

        verify(technicalSupportRepository).findById(issueId);
    }

    @Test
    void getMyTechnicalIssueById_shouldThrowForbidden_whenIssueBelongsToAnotherUser() {
        // Arrange

        Long issueId = 5L;
        Long userId = 10L;

        when(technicalSupportRepository.findById(issueId)).thenReturn(Optional.of(technicalSupport));
        when(technicalSupport.getReporter()).thenReturn(reporter);
        when(reporter.getId()).thenReturn(20L);

        // Act + Assert
        assertThrows(ForbiddenException.class, () ->
                technicalSupportService.getMyTechnicalIssueById(issueId, userId));

        verify(technicalSupportRepository).findById(issueId);
    }

    @Test
    void getMyTechnicalIssueById_shouldThrowException_whenIssueNotFound() {

        // Arrange
        when(technicalSupportRepository.findById(5L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class,
                () -> technicalSupportService.getMyTechnicalIssueById(5L, 10L));
    }
}