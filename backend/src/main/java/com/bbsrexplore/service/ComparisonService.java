package com.bbsrexplore.service;

import com.bbsrexplore.dto.AmenitiesDto;
import com.bbsrexplore.dto.ComparedPlaceDto;
import com.bbsrexplore.dto.OriginDto;
import com.bbsrexplore.dto.PlaceComparisonDto;
import com.bbsrexplore.dto.PriceRangeDto;
import com.bbsrexplore.dto.RatingSummaryDto;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.exception.BadRequestException;
import com.bbsrexplore.exception.ResourceNotFoundException;
import com.bbsrexplore.repository.PlaceRepository;
import com.bbsrexplore.repository.ReviewRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Builds the side-by-side comparison of 2 to 4 places. */
@Service
@Transactional(readOnly = true)
public class ComparisonService {

    public static final int MIN_PLACES = 2;
    public static final int MAX_PLACES = 4;

    private final PlaceRepository placeRepository;
    private final ReviewRepository reviewRepository;
    private final OpeningHoursParser openingHoursParser;

    public ComparisonService(PlaceRepository placeRepository,
                             ReviewRepository reviewRepository,
                             OpeningHoursParser openingHoursParser) {
        this.placeRepository = placeRepository;
        this.reviewRepository = reviewRepository;
        this.openingHoursParser = openingHoursParser;
    }

    /**
     * @param idsParam comma-separated place ids, for example "3,7,12"
     * @param lat      optional origin latitude, used to compute distances (needs lng)
     * @param lng      optional origin longitude (needs lat)
     */
    public PlaceComparisonDto compare(String idsParam, Double lat, Double lng) {
        List<Long> ids = parseIds(idsParam);
        OriginDto origin = parseOrigin(lat, lng);

        Map<Long, Place> found = placeRepository.findAllById(ids).stream()
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .collect(Collectors.toMap(Place::getPlaceId, Function.identity()));

        List<Long> missing = ids.stream().filter(id -> !found.containsKey(id)).toList();
        if (!missing.isEmpty()) {
            throw new ResourceNotFoundException("Places not found with ids: "
                    + missing.stream().map(String::valueOf).collect(Collectors.joining(", ")));
        }

        // Keep the order the caller asked for, so the columns line up with their selection.
        List<ComparedPlaceDto> places = new ArrayList<>();
        for (Long id : ids) {
            places.add(toCompared(found.get(id), origin));
        }
        return new PlaceComparisonDto(places.size(), origin, places);
    }

    // ---- validation ----------------------------------------------------

    private List<Long> parseIds(String idsParam) {
        if (idsParam == null || idsParam.isBlank()) {
            throw new BadRequestException("ids is required: provide " + MIN_PLACES + " to "
                    + MAX_PLACES + " place ids, for example ?ids=1,2,3");
        }
        List<Long> ids = new ArrayList<>();
        for (String part : idsParam.split(",", -1)) {
            ids.add(parseId(part.trim()));
        }
        if (ids.size() < MIN_PLACES || ids.size() > MAX_PLACES) {
            throw new BadRequestException("Provide between " + MIN_PLACES + " and " + MAX_PLACES
                    + " place ids to compare, but got " + ids.size());
        }
        if (new HashSet<>(ids).size() != ids.size()) {
            throw new BadRequestException("ids must not contain duplicates");
        }
        return ids;
    }

    private Long parseId(String text) {
        long value;
        try {
            value = Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new BadRequestException("ids must be a comma-separated list of numbers");
        }
        if (value <= 0) {
            throw new BadRequestException("ids must be positive numbers");
        }
        return value;
    }

    private OriginDto parseOrigin(Double lat, Double lng) {
        if (lat == null && lng == null) {
            return null;
        }
        if (lat == null || lng == null) {
            throw new BadRequestException("lat and lng must be provided together");
        }
        if (!Double.isFinite(lat) || lat < -90 || lat > 90) {
            throw new BadRequestException("lat must be between -90 and 90");
        }
        if (!Double.isFinite(lng) || lng < -180 || lng > 180) {
            throw new BadRequestException("lng must be between -180 and 180");
        }
        return new OriginDto(lat, lng);
    }

    // ---- mapping -------------------------------------------------------

    private ComparedPlaceDto toCompared(Place p, OriginDto origin) {
        boolean hasPrice = p.getMinPrice() != null || p.getMaxPrice() != null;
        Map<String, Object> hours = openingHoursParser.parse(p.getOpeningHours());

        Double distance = null;
        if (origin != null && p.getLatitude() != null && p.getLongitude() != null) {
            double km = GeoDistance.haversineKm(origin.latitude(), origin.longitude(),
                    p.getLatitude().doubleValue(), p.getLongitude().doubleValue());
            distance = Math.round(km * 100.0) / 100.0;
        }

        return new ComparedPlaceDto(
                p.getPlaceId(),
                p.getPlaceName(),
                p.getCategory().getCategoryId(),
                p.getCategory().getCategoryName(),
                p.getAddress(),
                new PriceRangeDto(p.getMinPrice(), p.getMaxPrice(), hasPrice),
                new RatingSummaryDto(p.getAverageRating(), reviewRepository.countByPlace_PlaceId(p.getPlaceId())),
                new AmenitiesDto(
                        Boolean.TRUE.equals(p.getWheelchairAccessible()),
                        Boolean.TRUE.equals(p.getHasParking()),
                        Boolean.TRUE.equals(p.getHasRestroom())),
                hours,
                hours != null,
                distance,
                distance != null);
    }
}
