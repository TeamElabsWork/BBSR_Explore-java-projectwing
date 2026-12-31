package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.HardConstraintRequest;
import com.bbsrexplore.entity.Place;
public interface ConstraintFilter {
    boolean matches(Place place, HardConstraintRequest request);
}