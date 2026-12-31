
package com.bbsrexplore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bbsrexplore.dto.PlaceSummaryDto;
import com.bbsrexplore.entity.Favorite;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.RecommendationInteraction;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.UserProfileSettings;
import com.bbsrexplore.exception.DuplicateResourceException;
import com.bbsrexplore.exception.ResourceNotFoundException;
import com.bbsrexplore.repository.FavoriteRepository;
import com.bbsrexplore.repository.PlaceRepository;
import com.bbsrexplore.repository.RecommendationInteractionRepository;
import com.bbsrexplore.repository.UserProfileSettingsRepository;
import com.bbsrexplore.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PlaceRepository placeRepository;

    @Mock
    private PlaceService placeService;

    @Mock
    private UserProfileSettingsRepository settingsRepository;

    @Mock
    private RecommendationInteractionRepository interactionRepository;

    @Mock
    private User user;

    @Mock
    private Place place;

    @InjectMocks
    private FavoriteService favoriteService;

    @Captor
    private ArgumentCaptor<Favorite> favoriteCaptor;

    @Captor
    private ArgumentCaptor<RecommendationInteraction> interactionCaptor;

    private PlaceSummaryDto summary() {
        return new PlaceSummaryDto(
                10L, "Test Place", 1, "Restaurant",
                "Test Address", null, null, null, null);
    }

    private void mockValidUserAndPlace() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(placeRepository.findByPlaceIdAndActiveTrue(10L))
                .thenReturn(Optional.of(place));
        when(favoriteRepository.existsByUser_UserIdAndPlace_PlaceId(1L, 10L))
                .thenReturn(false);
    }

    @Test
    void addFavoriteSavesFavoriteAndSavedInteraction() {
        mockValidUserAndPlace();
        when(settingsRepository.findById(1L)).thenReturn(Optional.empty());
        when(placeService.summarize(List.of(place)))
                .thenReturn(List.of(summary()));

        PlaceSummaryDto result = favoriteService.addFavorite(1L, 10L);

        assertThat(result.name()).isEqualTo("Test Place");

        verify(favoriteRepository).save(favoriteCaptor.capture());
        assertThat(favoriteCaptor.getValue().getUser()).isSameAs(user);
        assertThat(favoriteCaptor.getValue().getPlace()).isSameAs(place);

        verify(interactionRepository).save(interactionCaptor.capture());
        assertThat(interactionCaptor.getValue().getInteractionType())
                .isEqualTo("SAVED");
    }

    @Test
    void addFavoriteDoesNotTrackWhenPreferenceIsDisabled() {
        mockValidUserAndPlace();

        UserProfileSettings settings = new UserProfileSettings();
        settings.setTrackRecommendationInteractions(false);
        when(settingsRepository.findById(1L)).thenReturn(Optional.of(settings));
        when(placeService.summarize(List.of(place)))
                .thenReturn(List.of(summary()));

        favoriteService.addFavorite(1L, 10L);

        verify(favoriteRepository).save(any(Favorite.class));
        verify(interactionRepository, never()).save(any());
    }

    @Test
    void addFavoriteRejectsUnknownUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> favoriteService.addFavorite(1L, 10L));
    }

    @Test
    void addFavoriteRejectsInactiveOrUnknownPlace() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(placeRepository.findByPlaceIdAndActiveTrue(10L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> favoriteService.addFavorite(1L, 10L));
    }

    @Test
    void addFavoriteRejectsDuplicateFavorite() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(placeRepository.findByPlaceIdAndActiveTrue(10L))
                .thenReturn(Optional.of(place));
        when(favoriteRepository.existsByUser_UserIdAndPlace_PlaceId(1L, 10L))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> favoriteService.addFavorite(1L, 10L));

        verify(favoriteRepository, never()).save(any());
        verify(interactionRepository, never()).save(any());
    }

    @Test
    void getFavoritesReturnsOnlyActiveFavoritePlaces() {
        when(favoriteRepository.findByUser_UserIdAndPlace_ActiveTrue(1L))
                .thenReturn(List.of(createFavorite()));
        when(placeService.summarize(List.of(place)))
                .thenReturn(List.of(summary()));

        List<PlaceSummaryDto> result = favoriteService.getFavorites(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Test Place");
    }

    @Test
    void removeFavoriteDeletesFavorite() {
        when(favoriteRepository.deleteByUser_UserIdAndPlace_PlaceId(1L, 10L))
                .thenReturn(1L);

        favoriteService.removeFavorite(1L, 10L);

        verify(favoriteRepository)
                .deleteByUser_UserIdAndPlace_PlaceId(1L, 10L);
    }

    @Test
    void removeFavoriteThrowsWhenFavoriteDoesNotExist() {
        when(favoriteRepository.deleteByUser_UserIdAndPlace_PlaceId(1L, 10L))
                .thenReturn(0L);

        assertThrows(ResourceNotFoundException.class,
                () -> favoriteService.removeFavorite(1L, 10L));
    }

    private Favorite createFavorite() {
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setPlace(place);
        return favorite;
    }
}
