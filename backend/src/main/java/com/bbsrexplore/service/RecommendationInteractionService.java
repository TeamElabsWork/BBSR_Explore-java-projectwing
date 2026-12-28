
package com.bbsrexplore.service;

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
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecommendationInteractionService {

    private static final String ACCEPTED = "ACCEPTED";
    private static final String REJECTED = "REJECTED";
    private static final int DUPLICATE_WINDOW_HOURS = 24;

    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final UserProfileSettingsRepository settingsRepository;
    private final RecommendationInteractionRepository interactionRepository;

    public RecommendationInteractionService(
            UserRepository userRepository,
            PlaceRepository placeRepository,
            UserProfileSettingsRepository settingsRepository,
            RecommendationInteractionRepository interactionRepository) {

        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.settingsRepository = settingsRepository;
        this.interactionRepository = interactionRepository;
    }

    @Transactional
    public void recordInteraction(Long userId,
                                  RecommendationInteractionRequest request) {

        String interactionType = request.interactionType()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!ACCEPTED.equals(interactionType)
                && !REJECTED.equals(interactionType)) {
            throw new BadRequestException(
                    "Interaction type must be ACCEPTED or REJECTED");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));

        Place place = placeRepository.findByPlaceIdAndActiveTrue(request.placeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active place not found with id: " + request.placeId()));

        UserProfileSettings settings = settingsRepository.findById(userId)
                .orElseGet(UserProfileSettings::new);

        if (!settings.isTrackRecommendationInteractions()) {
            return;
        }

        LocalDateTime since = LocalDateTime.now()
                .minusHours(DUPLICATE_WINDOW_HOURS);

        boolean alreadyRecorded = interactionRepository
                .existsByUser_UserIdAndPlace_PlaceIdAndInteractionTypeAndInteractedAtGreaterThanEqual(
                        userId, request.placeId(), interactionType, since);

        if (alreadyRecorded) {
            return;
        }

        RecommendationInteraction interaction =
                new RecommendationInteraction();

        interaction.setUser(user);
        interaction.setPlace(place);
        interaction.setInteractionType(interactionType);
        interaction.setRecommendationSource(request.recommendationSource());

        interactionRepository.save(interaction);
    }
}
