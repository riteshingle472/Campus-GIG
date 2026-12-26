package org.riteshingle.campusgig;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.riteshingle.campusgig.Enum.ActionInitiatedBy;
import org.riteshingle.campusgig.Enum.ContractStatus;
import org.riteshingle.campusgig.Enum.ReportReason;
import org.riteshingle.campusgig.Enum.ReportStatus;
import org.riteshingle.campusgig.Exception.ForbiddenException;
import org.riteshingle.campusgig.Exception.InvalidStatusException;
import org.riteshingle.campusgig.Exception.ResourceNotFoundException;
import org.riteshingle.campusgig.Model.*;
import org.riteshingle.campusgig.Repository.ContractRepository;
import org.riteshingle.campusgig.Repository.ReportRepository;
import org.riteshingle.campusgig.RequestDTO.ReportRequestDTO;
import org.riteshingle.campusgig.Service.AuthService;
import org.riteshingle.campusgig.Service.ReportService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReportServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @Mock
    private UserEntity reporterUser;

    @Mock
    private ContractRepository contractRepository;

    @Mock
    private AuthService authService;

    @Mock
    private UserEntity currentProfile;

    @Mock
    private UserEntity client;

    @Mock
    private GIG gig;

    @Mock
    private Contract contract;

    @Mock
    private Job job;

    @InjectMocks
    private ReportService reportService;

    @Test
    void report_shouldSaveReport_whenClientSubmitsValidReport() {
        // Arrange
        Long contractId = 5L;
        Long clientId = 10L;

        ReportReason reason = ReportReason.values()[0];
        ReportRequestDTO dto = new ReportRequestDTO();
        dto.setContractId(contractId);
        dto.setDescription("Payment issue with this contract");
        dto.setReportReasonStatus(reason.name());
        when(authService.getCurrentProfile()).thenReturn(currentProfile);
        when(contractRepository.findById(contractId)).thenReturn(Optional.of(contract));
        when(contract.getContractStatus()).thenReturn(ContractStatus.ACTIVE);
        when(contract.getGig()).thenReturn(gig);
        when(contract.getClient()).thenReturn(client);
        when(contract.getJob()).thenReturn(job);

        when(client.getId()).thenReturn(clientId);
        when(currentProfile.getId()).thenReturn(clientId);

        // Act
        reportService.report(dto);

        // Assert
        ArgumentCaptor<Report> captor = ArgumentCaptor.forClass(Report.class);
        verify(reportRepository).save(captor.capture());
        Report savedReport = captor.getValue();
        assertEquals(client, savedReport.getClient());
        assertEquals(gig, savedReport.getGig());
        assertEquals(contract, savedReport.getContract());
        assertEquals(reason, savedReport.getReportReason());
        assertEquals(ReportStatus.PENDING, savedReport.getReportStatus());
        assertEquals(ActionInitiatedBy.CLIENT, savedReport.getActionInitiatedBy());
        assertEquals("Payment issue with this contract", savedReport.getDescription());
    }

    @Test
    void report_shouldThrowException_whenContractStatusIsInvalid() {

        ReportRequestDTO dto = new ReportRequestDTO();
        dto.setContractId(5L);

        when(authService.getCurrentProfile()).thenReturn(currentProfile);
        when(contractRepository.findById(5L)).thenReturn(Optional.of(contract));
        when(contract.getContractStatus()).thenReturn(ContractStatus.PENDING);

        assertThrows(InvalidStatusException.class, () ->
                reportService.report(dto)
        );

        verify(reportRepository, never()).save(any(Report.class));
    }

    @Test
    void report_shouldThrowForbidden_whenUserIsNotParticipant() {

        ReportRequestDTO dto = new ReportRequestDTO();
        dto.setContractId(5L);

        when(authService.getCurrentProfile()).thenReturn(currentProfile);
        when(contractRepository.findById(5L)).thenReturn(Optional.of(contract));

        when(contract.getContractStatus()).thenReturn(ContractStatus.ACTIVE);
        when(contract.getGig()).thenReturn(gig);
        when(contract.getClient()).thenReturn(client);

        when(client.getId()).thenReturn(10L);
        when(currentProfile.getId()).thenReturn(20L);

        when(gig.getUser()).thenReturn(reporterUser);
        when(reporterUser.getId()).thenReturn(30L);

        assertThrows(ForbiddenException.class, () ->
                reportService.report(dto)
        );

        verify(reportRepository, never()).save(any(Report.class));
    }

    @Test
    void report_shouldThrowException_whenContractNotFound() {

        ReportRequestDTO dto = new ReportRequestDTO();
        dto.setContractId(5L);

        when(authService.getCurrentProfile()).thenReturn(currentProfile);
        when(contractRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                reportService.report(dto)
        );

        verify(reportRepository, never()).save(any(Report.class));
    }
}