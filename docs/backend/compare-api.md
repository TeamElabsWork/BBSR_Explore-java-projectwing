# Venue comparison API (Module 4)

Base path: `/api/v1/places`. Public, read-only `GET`. Follows
[`api-conventions.md`](./api-conventions.md) and reuses the DTOs from [`places-api.md`](./places-api.md).

## GET /api/v1/places/compare

Side-by-side comparison of **2 to 4** active places.

| Param | Required | Notes |
|-------|----------|-------|
| `ids` | yes      | Comma-separated place ids, 2 to 4, no duplicates. Example: `?ids=3,7,12` |
| `lat`, `lng` | no | Origin coordinates. Send both or neither. When given, each place gets a distance in km. |

The places come back in the same order as `ids`, so the columns line up with the caller's selection.

```json
{
  "success": true,
  "message": "Places compared successfully",
  "data": {
    "count": 2,
    "origin": { "latitude": 20.0, "longitude": 85.0 },
    "places": [{
      "id": 3, "name": "BOCCA Cafe",
      "categoryId": 1, "categoryName": "Cafes and restaurants",
      "address": "108/B, Janpath Road",
      "priceRange": { "min": 250.00, "max": 850.00, "available": true },
      "rating": { "average": 4.50, "reviewCount": 12 },
      "amenities": { "wheelchairAccessible": true, "parking": true, "restroom": true },
      "openingHours": { "monday": "10:00-22:00" },
      "openingHoursAvailable": true,
      "distanceKm": 104.49,
      "distanceAvailable": true
    }]
  },
  "timestamp": "2026-12-23T12:00:00"
}
```

### Missing optional attributes

A place that lacks an attribute never fails the comparison. The value is `null` and its flag is `false`:

| Field | Indicator |
|-------|-----------|
| `priceRange.min` / `max` | `priceRange.available` |
| `openingHours` | `openingHoursAvailable` |
| `distanceKm` | `distanceAvailable` (false when no origin was sent, or the place has no coordinates) |

`openingHours` is the stored `opening_hours` JSON. Distances use the haversine (great-circle) formula, in km, rounded to 2 decimals.

### Errors

Errors use the standard `ErrorResponse`.

| Status | When |
|--------|------|
| 400 | `ids` missing or blank, not numbers, not positive, fewer than 2 or more than 4, or duplicated |
| 400 | only one of `lat` / `lng`, a value out of range (lat -90..90, lng -180..180), or not a number |
| 404 | one or more ids do not exist or the place is inactive. The message lists every missing id, for example `Places not found with ids: 9, 12` |
