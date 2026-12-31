package com.bbsrexplore.dto;

import java.util.List;

public record PlaceComparisonDto(int count, OriginDto origin, List<ComparedPlaceDto> places) {}
