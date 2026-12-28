
package com.bbsrexplore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RecommendationInteractionRequest(

        @NotNull(message = "Place id is required")
        @Positive(message = "Place id must be positive")
        Long placeId,

        @NotBlank(message = "Interaction type is required")
        String interactionType,

        @Size(max = 100, message = "Recommendation source must be at most 100 characters")
        String recommendationSource) {
}
