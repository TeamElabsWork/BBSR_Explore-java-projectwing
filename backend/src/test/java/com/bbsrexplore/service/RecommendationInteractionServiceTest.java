
package com.bbsrexplore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bbsrexplore.dto.RecommendationInteractionRequest;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.RecommendationInteraction;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.UserProfileSettings;
import com.bbsrexplore.exception.BadRequestException;
import com.bbsrexplore.exception.ResourceNotFoundException;
import com.bbsrexplore.repository.PlaceRepository;
import com.bbsrexplore.repository.RecommendationInteractionRepository;
import com.bbsrexplore.repository.UserProfileSettingsRepository;
import com.bbsrexplore.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecommendationInteractionServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PlaceRepository placeRepository;

    @Mock
    private UserProfileSettingsRepository settingsRepository;

    @Mock
    private RecommendationInteractionRepository interactionRepository;

    @Mock
    private User user;

    @Mock
    private Place place;

    @InjectMocks
    private RecommendationInteractionService interactionService;

    @Captor
    private ArgumentCaptor<RecommendationInteraction> interactionCaptor;

    private void mockValidUserAndPlace() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(placeRepository.findByPlaceIdAndActiveTrue(10L))
                .thenReturn(Optional.of(place));
    }

    @Test
    void recordAcceptedInteractionSuccessfully() {
        mockValidUserAndPlace();
        when(settingsRepository.findById(1L)).thenReturn(Optional.empty());
        when(interactionRepository
                .existsByUser_UserIdAndPlace_PlaceIdAndInteractionTypeAndInteractedAtGreaterThanEqual(
                        any(), any(), any(), any(LocalDateTime.class)))
                .thenReturn(false);

        RecommendationInteractionRequest request =
                new RecommendationInteractionRequest(10L, "ACCEPTED", "TRENDING");

        interactionService.recordInteraction(1L, request);

        verify(interactionRepository).save(interactionCaptor.capture());

        RecommendationInteraction saved = interactionCaptor.getValue();
        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getPlace()).isSameAs(place);
        assertThat(saved.getInteractionType()).isEqualTo("ACCEPTED");
        assertThat(saved.getRecommendationSource()).isEqualTo("TRENDING");
    }

    @Test
    void recordInteractionRejectsInvalidType() {
        RecommendationInteractionRequest request =
                new RecommendationInteractionRequest(10L, "VIEWED", null);

        assertThrows(BadRequestException.class,
                () -> interactionService.recordInteraction(1L, request));

        verifyNoInteractions(
                userRepository, placeRepository,
                settingsRepository, interactionRepository);
    }

    @Test
    void recordInteractionRejectsUnknownUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RecommendationInteractionRequest request =
                new RecommendationInteractionRequest(10L, "ACCEPTED", null);

        assertThrows(ResourceNotFoundException.class,
                () -> interactionService.recordInteraction(1L, request));

        verifyNoInteractions(
                placeRepository, settingsRepository, interactionRepository);
    }

    @Test
    void recordInteractionRejectsInactiveOrUnknownPlace() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(placeRepository.findByPlaceIdAndActiveTrue(10L))
                .thenReturn(Optional.empty());

        RecommendationInteractionRequest request =
                new RecommendationInteractionRequest(10L, "ACCEPTED", null);

        assertThrows(ResourceNotFoundException.class,
                () -> interactionService.recordInteraction(1L, request));

        verifyNoInteractions(settingsRepository, interactionRepository);
    }

    @Test
    void trackingDisabledDoesNotSaveInteraction() {
        mockValidUserAndPlace();

        UserProfileSettings settings = new UserProfileSettings();
        settings.setTrackRecommendationInteractions(false);
        when(settingsRepository.findById(1L)).thenReturn(Optional.of(settings));

        RecommendationInteractionRequest request =
                new RecommendationInteractionRequest(10L, "REJECTED", null);

        interactionService.recordInteraction(1L, request);

        verify(interactionRepository, never()).save(any());
        verifyNoInteractions(interactionRepository);
    }

    @Test
    void duplicateInteractionWithin24HoursIsIgnored() {
        mockValidUserAndPlace();
        when(settingsRepository.findById(1L)).thenReturn(Optional.empty());
        when(interactionRepository
                .existsByUser_UserIdAndPlace_PlaceIdAndInteractionTypeAndInteractedAtGreaterThanEqual(
                        any(), any(), any(), any(LocalDateTime.class)))
                .thenReturn(true);

        RecommendationInteractionRequest request =
                new RecommendationInteractionRequest(10L, "ACCEPTED", null);

        interactionService.recordInteraction(1L, request);

        verify(interactionRepository, never()).save(any());
    }
}
