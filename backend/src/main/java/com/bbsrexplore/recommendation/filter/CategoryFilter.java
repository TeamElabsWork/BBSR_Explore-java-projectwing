package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.HardConstraintRequest;
import com.bbsrexplore.entity.Place;
import org.springframework.stereotype.Component;
@Component
public class CategoryFilter implements ConstraintFilter {
    @Override
    public boolean matches(Place place, HardConstraintRequest request) {
        if (request.requiredCategoryIds() == null
                || request.requiredCategoryIds().isEmpty()) {
            return true;
        }
        if (place.getCategory() == null
                || place.getCategory().getCategoryId() == null) {
            return false;
        }
        return request.requiredCategoryIds()
                .contains(place.getCategory().getCategoryId());
    }
}