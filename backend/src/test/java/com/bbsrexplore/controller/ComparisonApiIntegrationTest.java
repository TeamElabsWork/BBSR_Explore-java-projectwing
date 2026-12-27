package com.bbsrexplore.controller;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.repository.CategoryRepository;
import com.bbsrexplore.repository.PlaceRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for GET /api/v1/places/compare. Runs on the H2 test configuration;
 * each test rolls back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ComparisonApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CategoryRepository categoryRepository;
    @Autowired PlaceRepository placeRepository;

    private Category category;
    private Place full;     // every attribute filled in
    private Place bare;     // only the mandatory fields
    private Place third;
    private Place fourth;
    private Place fifth;
    private Place inactive;

    @BeforeEach
    void setUp() {
        category = categoryRepository.saveAndFlush(new Category("Compare test", null));

        full = place("Full Place", "4.50", true);
        full.setAddress("Janpath Road");
        full.setMinPrice(new BigDecimal("100.00"));
        full.setMaxPrice(new BigDecimal("200.00"));
        full.setOpeningHours("{\"monday\": \"10:00-22:00\", \"tuesday\": \"10:00-22:00\"}");
        full.setHasParking(true);
        full.setWheelchairAccessible(true);
        full.setLatitude(new BigDecimal("20.0000000"));
        full.setLongitude(new BigDecimal("86.0000000"));
        placeRepository.saveAndFlush(full);

        bare = place("Bare Place", "0.00", true);
        third = place("Third", "3.00", true);
        fourth = place("Fourth", "3.50", true);
        fifth = place("Fifth", "4.00", true);
        inactive = place("Closed Place", "5.00", false);
    }

    private Place place(String name, String rating, boolean active) {
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName(name);
        place.setAverageRating(new BigDecimal(rating));
        place.setActive(active);
        return placeRepository.saveAndFlush(place);
    }

    private String ids(Place... places) {
        StringBuilder sb = new StringBuilder();
        for (Place p : places) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(p.getPlaceId());
        }
        return sb.toString();
    }

    // ---- success -------------------------------------------------------

    @Test
    void compare_returnsNormalizedAttributes_inTheRequestedOrder() throws Exception {
        mvc.perform(get("/api/v1/places/compare").param("ids", ids(bare, full)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Places compared successfully"))
                .andExpect(jsonPath("$.data.count").value(2))
                .andExpect(jsonPath("$.data.places[0].id").value(bare.getPlaceId()))
                .andExpect(jsonPath("$.data.places[1].id").value(full.getPlaceId()))
                .andExpect(jsonPath("$.data.places[1].name").value("Full Place"))
                .andExpect(jsonPath("$.data.places[1].categoryName").value("Compare test"))
                .andExpect(jsonPath("$.data.places[1].address").value("Janpath Road"))
                .andExpect(jsonPath("$.data.places[1].priceRange.available").value(true))
                .andExpect(jsonPath("$.data.places[1].priceRange.min").value(100.0))
                .andExpect(jsonPath("$.data.places[1].priceRange.max").value(200.0))
                .andExpect(jsonPath("$.data.places[1].rating.average").value(4.5))
                .andExpect(jsonPath("$.data.places[1].rating.reviewCount").value(0))
                .andExpect(jsonPath("$.data.places[1].amenities.parking").value(true))
                .andExpect(jsonPath("$.data.places[1].amenities.wheelchairAccessible").value(true))
                .andExpect(jsonPath("$.data.places[1].amenities.restroom").value(false))
                .andExpect(jsonPath("$.data.places[1].openingHoursAvailable").value(true))
                .andExpect(jsonPath("$.data.places[1].openingHours.monday").value("10:00-22:00"));
    }

    @Test
    void compare_acceptsUpToFourPlaces() throws Exception {
        mvc.perform(get("/api/v1/places/compare").param("ids", ids(full, bare, third, fourth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.count").value(4))
                .andExpect(jsonPath("$.data.places.length()").value(4));
    }

    @Test
    void compare_withMissingOptionalAttributes_stillSucceeds_andFlagsThem() throws Exception {
        mvc.perform(get("/api/v1/places/compare").param("ids", ids(full, bare)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.places[1].priceRange.available").value(false))
                .andExpect(jsonPath("$.data.places[1].openingHoursAvailable").value(false))
                .andExpect(jsonPath("$.data.places[1].openingHours").doesNotExist())
                .andExpect(jsonPath("$.data.places[1].address").doesNotExist())
                .andExpect(jsonPath("$.data.places[1].distanceAvailable").value(false))
                .andExpect(jsonPath("$.data.places[1].distanceKm").doesNotExist())
                .andExpect(jsonPath("$.data.places[1].amenities.parking").value(false));
    }

    // ---- distance ------------------------------------------------------

    @Test
    void compare_withAnOrigin_addsDistances_andSkipsPlacesWithoutCoordinates() throws Exception {
        mvc.perform(get("/api/v1/places/compare")
                        .param("ids", ids(full, bare))
                        .param("lat", "20.0")
                        .param("lng", "85.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.origin.latitude").value(20.0))
                .andExpect(jsonPath("$.data.origin.longitude").value(85.0))
                .andExpect(jsonPath("$.data.places[0].distanceAvailable").value(true))
                .andExpect(jsonPath("$.data.places[0].distanceKm", closeTo(104.49, 0.01)))
                .andExpect(jsonPath("$.data.places[1].distanceAvailable").value(false))
                .andExpect(jsonPath("$.data.places[1].distanceKm").doesNotExist());
    }

    @Test
    void compare_withoutAnOrigin_hasNoOriginAndNoDistances() throws Exception {
        mvc.perform(get("/api/v1/places/compare").param("ids", ids(full, bare)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.origin").doesNotExist())
                .andExpect(jsonPath("$.data.places[0].distanceAvailable").value(false));
    }

    // ---- 400 -----------------------------------------------------------

    @Test
    void compare_rejectsTooFewOrTooManyIds_with400() throws Exception {
        mvc.perform(get("/api/v1/places/compare").param("ids", ids(full)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("between 2 and 4")));

        mvc.perform(get("/api/v1/places/compare").param("ids", ids(full, bare, third, fourth, fifth)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("between 2 and 4")));
    }

    @Test
    void compare_rejectsMissingBlankMalformedAndDuplicateIds_with400() throws Exception {
        mvc.perform(get("/api/v1/places/compare")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", " ")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", "1,abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", "1,,2")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", "0,1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", "-3,1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", ids(full, full)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("duplicates")));
    }

    @Test
    void compare_rejectsAnInvalidOrigin_with400() throws Exception {
        String two = ids(full, bare);
        mvc.perform(get("/api/v1/places/compare").param("ids", two).param("lat", "20.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("together")));
        mvc.perform(get("/api/v1/places/compare").param("ids", two).param("lng", "85.0"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", two).param("lat", "91").param("lng", "85"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", two).param("lat", "20").param("lng", "181"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/compare").param("ids", two).param("lat", "abc").param("lng", "85"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.lat").exists());
    }

    // ---- 404 -----------------------------------------------------------

    @Test
    void compare_withAnUnknownId_returns404_namingTheMissingId() throws Exception {
        mvc.perform(get("/api/v1/places/compare").param("ids", full.getPlaceId() + ",999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Places not found with ids: 999999"));
    }

    @Test
    void compare_listsEveryMissingId() throws Exception {
        mvc.perform(get("/api/v1/places/compare").param("ids", "999998,999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Places not found with ids: 999998, 999999"));
    }

    @Test
    void compare_treatsInactivePlacesAsNotFound() throws Exception {
        mvc.perform(get("/api/v1/places/compare").param("ids", ids(full, inactive)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Places not found with ids: " + inactive.getPlaceId()));
    }

    // ---- routing -------------------------------------------------------

    @Test
    void placeDetails_stillWorksAlongsideTheComparePath() throws Exception {
        mvc.perform(get("/api/v1/places/{id}", full.getPlaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Full Place"));
    }
}
