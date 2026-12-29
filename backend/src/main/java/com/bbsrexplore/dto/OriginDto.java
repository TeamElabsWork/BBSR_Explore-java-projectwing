package com.bbsrexplore.dto;

/** The point distances were measured from (only present when lat and lng were supplied). */
public record OriginDto(double latitude, double longitude) {}
