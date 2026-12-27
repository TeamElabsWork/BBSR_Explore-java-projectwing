package com.bbsrexplore.controller;

import com.bbsrexplore.dto.ApiResponse;
import com.bbsrexplore.dto.ErrorResponse;
import com.bbsrexplore.dto.PlaceComparisonDto;
import com.bbsrexplore.service.ComparisonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/places")
@Tag(name = "Comparison", description = "Side-by-side comparison of 2 to 4 places")
public class ComparisonController {

    private final ComparisonService comparisonService;

    public ComparisonController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @Operation(
            summary = "Compare 2 to 4 places side by side",
            description = "Returns price range, rating, amenities, opening hours and, when an origin "
                    + "(lat and lng) is supplied, the distance in km from that origin to each place.",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "400",
                            description = "Fewer than 2 or more than 4 ids, bad or duplicate ids, or an invalid origin",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "404",
                            description = "One or more ids do not exist or the place is inactive",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    @GetMapping("/compare")
    public ApiResponse<PlaceComparisonDto> compare(
            @Parameter(description = "Comma-separated place ids (2 to 4), e.g. 3,7,12")
            @RequestParam(required = false) String ids,
            @Parameter(description = "Origin latitude; send together with lng to get distances")
            @RequestParam(required = false) Double lat,
            @Parameter(description = "Origin longitude; send together with lat")
            @RequestParam(required = false) Double lng) {

        return new ApiResponse<>(true, "Places compared successfully",
                comparisonService.compare(ids, lat, lng));
    }
}
