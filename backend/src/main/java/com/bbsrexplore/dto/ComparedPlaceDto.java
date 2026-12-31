package com.bbsrexplore.dto;

import java.util.Map;

/**
 * One column of a side-by-side comparison. Attributes a place does not have are returned
 * as null together with a flag set to false, so the comparison never fails on missing data.
 */
public record ComparedPlaceDto(
        Long id,
        String name,
        Integer categoryId,
        String categoryName,
        String address,
        PriceRangeDto priceRange,
        RatingSummaryDto rating,
        AmenitiesDto amenities,
        Map<String, Object> openingHours,
        boolean openingHoursAvailable,
        Double distanceKm,
        boolean distanceAvailable) {
}
