
package com.bbsrexplore.controller;

import com.bbsrexplore.dto.ApiResponse;
import com.bbsrexplore.dto.RecommendationInteractionRequest;
import com.bbsrexplore.security.CustomUserDetails;
import com.bbsrexplore.service.RecommendationInteractionService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recommendations/interactions")
@Tag(name = "Recommendation Feedback",
        description = "Record user feedback on recommended places")
public class RecommendationInteractionController {

    private final RecommendationInteractionService interactionService;

    public RecommendationInteractionController(
            RecommendationInteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @Operation(summary = "Record accepted or rejected recommendation feedback")
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> recordInteraction(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody RecommendationInteractionRequest request) {

        interactionService.recordInteraction(
                currentUser.getUserId(), request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Recommendation feedback recorded successfully",
                        null));
    }
}
