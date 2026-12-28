
package com.bbsrexplore.service;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final PlaceService placeService;
    private final UserProfileSettingsRepository settingsRepository;
    private final RecommendationInteractionRepository interactionRepository;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            UserRepository userRepository,
            PlaceRepository placeRepository,
            PlaceService placeService,
            UserProfileSettingsRepository settingsRepository,
            RecommendationInteractionRepository interactionRepository) {

        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.placeService = placeService;
        this.settingsRepository = settingsRepository;
        this.interactionRepository = interactionRepository;
    }

    @Transactional
    public PlaceSummaryDto addFavorite(Long userId, Long placeId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));

        Place place = placeRepository.findByPlaceIdAndActiveTrue(placeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active place not found with id: " + placeId));

        if (favoriteRepository.existsByUser_UserIdAndPlace_PlaceId(userId, placeId)) {
            throw new DuplicateResourceException(
                    "Place is already in your favorites");
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setPlace(place);
        favoriteRepository.save(favorite);

        UserProfileSettings settings = settingsRepository.findById(userId)
                .orElseGet(UserProfileSettings::new);

        if (settings.isTrackRecommendationInteractions()) {
            RecommendationInteraction interaction =
                    new RecommendationInteraction();

            interaction.setUser(user);
            interaction.setPlace(place);
            interaction.setInteractionType("SAVED");

            interactionRepository.save(interaction);
        }

        return placeService.summarize(List.of(place)).get(0);
    }

    @Transactional(readOnly = true)
    public List<PlaceSummaryDto> getFavorites(Long userId) {

        List<Place> places = favoriteRepository
                .findByUser_UserIdAndPlace_ActiveTrue(userId)
                .stream()
                .map(Favorite::getPlace)
                .toList();

        return placeService.summarize(places);
    }

    @Transactional
    public void removeFavorite(Long userId, Long placeId) {

        long deleted = favoriteRepository
                .deleteByUser_UserIdAndPlace_PlaceId(userId, placeId);

        if (deleted == 0) {
            throw new ResourceNotFoundException(
                    "Favorite not found for place id: " + placeId);
        }
    }
}
