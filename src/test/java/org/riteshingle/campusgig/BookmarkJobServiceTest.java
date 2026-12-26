
package org.riteshingle.campusgig;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.riteshingle.campusgig.Enum.JobStatus;
import org.riteshingle.campusgig.Enum.Roles;
import org.riteshingle.campusgig.Model.Bookmark;
import org.riteshingle.campusgig.Model.GIG;
import org.riteshingle.campusgig.Model.Job;
import org.riteshingle.campusgig.Model.UserEntity;
import org.riteshingle.campusgig.Repository.JobRepository;
import org.riteshingle.campusgig.Repository.SaveJobRepository;
import org.riteshingle.campusgig.Service.AuthService;
import org.riteshingle.campusgig.Service.BookmarkService;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookmarkJobServiceTest {

    @Mock
    private AuthService authService;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private SaveJobRepository saveJobRepository;

    @Mock
    private UserEntity currentProfile;

    @Mock
    private GIG gig;

    @Mock
    private Job job;

    @InjectMocks
    private BookmarkService bookmarkService;

    // Common setup for verified GIG
    private void setupVerifiedGig() {
        when(authService.getCurrentProfile()).thenReturn(currentProfile);
        when(currentProfile.getIsVerified()).thenReturn(true);
        when(currentProfile.getRoles()).thenReturn(Set.of(Roles.GIG));
        when(currentProfile.getGig()).thenReturn(gig);
        when(gig.getId()).thenReturn(10L);
    }


    @Test
    void bookmarkJob_shouldSaveBookmark_whenDataIsValid() {
        // Arrange
        setupVerifiedGig();
        when(jobRepository.findById(5L)).thenReturn(Optional.of(job));
        when(saveJobRepository.existsByGigIdAndJobId(10L, 5L)).thenReturn(false);
        when(job.getDeadline()).thenReturn(LocalDate.now().plusDays(5));
        when(job.getJobStatus()).thenReturn(JobStatus.OPEN);

        // Act
        bookmarkService.bookmarkJob(5L);

        // Assert
        verify(saveJobRepository).save(any(Bookmark.class));
    }


    @Test
    void removeBookmarkJob_shouldDeleteBookmark_whenDataIsValid() {
        // Arrange
        setupVerifiedGig();

        Bookmark bookmark = new Bookmark();
        when(saveJobRepository.findByJobIdAndGigId(5L, 10L)).thenReturn(Optional.of(bookmark));

        // Act
        bookmarkService.removeBookmarkJob(5L);

        // Assert
        verify(saveJobRepository).delete(bookmark);
    }
}
