-- BBSR-EXPLORE DATABASE TEST QUERIES
USE bbsr_explore;
-- 1. CHECK ALL TABLES
SHOW TABLES;
-- 2. CHECK TABLE STRUCTURES
DESCRIBE roles;
DESCRIBE users;
DESCRIBE categories;
DESCRIBE places;
DESCRIBE place_images;
DESCRIBE reviews;
DESCRIBE favorites;
DESCRIBE user_preferences;
DESCRIBE recommendation_interactions;
DESCRIBE itineraries;
DESCRIBE itinerary_stops;
-- 3. CHECK USER ROLES
SELECT * FROM roles;
-- 4. CHECK ALL CATEGORIES
SELECT * FROM categories;
-- 5. DISPLAY PLACES WITH THEIR CATEGORIES
SELECT
p.place_id,
p.place_name,
c.category_name,
p.address
FROM places p
JOIN categories c
ON p.category_id = c.category_id;
-- 6. DISPLAY PLACES WITH THEIR RATINGS
SELECT
place_name,
average_rating
FROM places
ORDER BY average_rating DESC;
-- 7. DISPLAY USER REVIEWS
SELECT
u.username,
p.place_name,
r.rating,
r.review_text
FROM reviews r
JOIN users u
ON r.user_id = u.user_id
JOIN places p
ON r.place_id = p.place_id;
-- 8. DISPLAY USER FAVOURITES
SELECT
u.username,
p.place_name
FROM favorites f
JOIN users u
ON f.user_id = u.user_id
JOIN places p
ON f.place_id = p.place_id;
-- 9. DISPLAY USER PREFERENCES
SELECT
u.username,
c.category_name,
up.preference_score
FROM user_preferences up
JOIN users u
ON up.user_id = u.user_id
JOIN categories c
ON up.category_id = c.category_id;
-- 10. DISPLAY USER ITINERARIES
SELECT
u.username,
i.itinerary_name,
i.travel_date,
i.budget_min,
i.budget_max
FROM itineraries i
JOIN users u
ON i.user_id = u.user_id;
-- 11. DISPLAY ITINERARY STOPS IN ORDER
SELECT
i.itinerary_name,
p.place_name,
s.stop_order,
s.planned_arrival_time,
s.planned_departure_time
FROM itinerary_stops s
JOIN itineraries i
ON s.itinerary_id = i.itinerary_id
JOIN places p
ON s.place_id = p.place_id
ORDER BY i.itinerary_id, s.stop_order;
-- 12. CHECK RECOMMENDATION INTERACTIONS
SELECT
u.username,
p.place_name,
ri.interaction_type,
ri.interacted_at
FROM recommendation_interactions ri
JOIN users u
ON ri.user_id = u.user_id
JOIN places p
ON ri.place_id = p.place_id;
-- 13. CHECK PLACES WITHIN A BUDGET RANGE
SELECT
place_name,
min_price,
max_price
FROM places
WHERE (min_price IS NULL OR min_price <= 500)
AND (max_price IS NULL OR max_price >= 100);