package com.bbsrexplore.controller;

import com.bbsrexplore.dto.ApiResponse;
import com.bbsrexplore.dto.PlaceSummaryDto;
import com.bbsrexplore.security.CustomUserDetails;
import com.bbsrexplore.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/favorites")
@Tag(name = "Favorites", description = "Manage the logged-in user's favorite places")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @Operation(summary = "Add a place to the logged-in user's favorites")
    @PostMapping("/{placeId}")
    public ResponseEntity<ApiResponse<PlaceSummaryDto>> addFavorite(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long placeId) {
        PlaceSummaryDto favorite = favoriteService.addFavorite(
                currentUser.getUserId(), placeId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Favorite added successfully", favorite));
    }

    @Operation(summary = "Get the logged-in user's favorite places")
    @GetMapping
    public ResponseEntity<ApiResponse<List<PlaceSummaryDto>>> getFavorites(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Favorites retrieved successfully",
                favoriteService.getFavorites(currentUser.getUserId())));
    }

    @Operation(summary = "Remove a place from the logged-in user's favorites")
    @DeleteMapping("/{placeId}")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long placeId) {
        favoriteService.removeFavorite(currentUser.getUserId(), placeId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Favorite removed successfully", null));
    }
}
