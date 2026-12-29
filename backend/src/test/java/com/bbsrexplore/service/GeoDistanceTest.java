package com.bbsrexplore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class GeoDistanceTest {

    @Test
    void samePoint_isZero() {
        assertThat(GeoDistance.haversineKm(20.3, 85.8, 20.3, 85.8)).isZero();
    }

    @Test
    void oneDegreeOfLongitudeAtTwentyDegreesNorth_isAbout104Km() {
        assertThat(GeoDistance.haversineKm(20, 85, 20, 86)).isCloseTo(104.4889, within(0.01));
    }

    @Test
    void oneDegreeOfLatitude_isAbout111Km() {
        assertThat(GeoDistance.haversineKm(20, 85, 21, 85)).isCloseTo(111.1949, within(0.01));
    }

    @Test
    void distanceIsSymmetric() {
        assertThat(GeoDistance.haversineKm(20.2961, 85.8245, 20.2382, 85.8338))
                .isCloseTo(GeoDistance.haversineKm(20.2382, 85.8338, 20.2961, 85.8245), within(1e-9));
    }
}
