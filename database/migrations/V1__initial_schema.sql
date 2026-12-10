-- V1: Initial database schema for BBSR Explore
-- Managed by Flyway
-- ROLES TABLE
CREATE TABLE roles (
    role_id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);
-- USERS TABLE
CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id INT NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_users_roles
        FOREIGN KEY (role_id)
        REFERENCES roles(role_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);
-- CATEGORIES TABLE
CREATE TABLE categories (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- PLACES TABLE
CREATE TABLE places (
    place_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id INT NOT NULL,
    place_name VARCHAR(200) NOT NULL,
    description TEXT,
    address TEXT,
    latitude DECIMAL(10,7),
    longitude DECIMAL(10,7),
    min_price DECIMAL(10,2),
    max_price DECIMAL(10,2),
    opening_hours JSON,
    is_wheelchair_accessible BOOLEAN DEFAULT FALSE,
    has_parking BOOLEAN DEFAULT FALSE,
    has_restroom BOOLEAN DEFAULT FALSE,
    contact_number VARCHAR(20),
    website_url VARCHAR(500),
    average_rating DECIMAL(3,2) DEFAULT 0.00,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_places_categories
        FOREIGN KEY (category_id)
        REFERENCES categories(category_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_latitude
        CHECK (
            latitude IS NULL
            OR latitude BETWEEN -90 AND 90
        ),
    CONSTRAINT chk_longitude
        CHECK (
            longitude IS NULL
            OR longitude BETWEEN -180 AND 180
        ),
    CONSTRAINT chk_place_price
        CHECK (
            min_price IS NULL
            OR max_price IS NULL
            OR min_price <= max_price
        ),
    CONSTRAINT chk_place_rating
        CHECK (average_rating BETWEEN 0 AND 5)
);
-- PLACES IMAGE
CREATE TABLE place_images (
    image_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    place_id BIGINT NOT NULL,

    image_url VARCHAR(500) NOT NULL,
    caption VARCHAR(255),

    is_primary BOOLEAN DEFAULT FALSE,

    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_images_places
        FOREIGN KEY (place_id)
        REFERENCES places(place_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);
-- REVIEWS
CREATE TABLE reviews (
    review_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    place_id BIGINT NOT NULL,
    rating TINYINT NOT NULL,
    review_text TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_place_review
        UNIQUE (user_id, place_id),
    CONSTRAINT chk_review_rating
        CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_reviews_users
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_reviews_places
        FOREIGN KEY (place_id)
        REFERENCES places(place_id)
        ON DELETE CASCADE
);
-- FAVORITES
CREATE TABLE favorites (
    favorite_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    place_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_favorite
        UNIQUE (user_id, place_id),
    CONSTRAINT fk_favorites_users
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_favorites_places
        FOREIGN KEY (place_id)
        REFERENCES places(place_id)
        ON DELETE CASCADE
);
-- USER PREFERENCES
CREATE TABLE user_preferences (
    preference_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    category_id INT NOT NULL,
    preference_score DECIMAL(4,2) DEFAULT 1.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_preference
        UNIQUE (user_id, category_id),
    CONSTRAINT chk_preference_score
        CHECK (preference_score >= 0),
    CONSTRAINT fk_preferences_users
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_preferences_categories
        FOREIGN KEY (category_id)
        REFERENCES categories(category_id)
        ON DELETE CASCADE
);
-- RECOMMENDATIONS/ INTERACTIONS
CREATE TABLE recommendation_interactions (
    interaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    place_id BIGINT NOT NULL,
    interaction_type VARCHAR(50) NOT NULL,
    recommendation_source VARCHAR(100),
    interacted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_interactions_users
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_interactions_places
        FOREIGN KEY (place_id)
        REFERENCES places(place_id)
        ON DELETE CASCADE
);
-- ITINERARIES
CREATE TABLE itineraries (
    itinerary_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    itinerary_name VARCHAR(200) NOT NULL,
    description TEXT,
    travel_date DATE,
    budget_min DECIMAL(10,2),
    budget_max DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_itinerary_budget
        CHECK (
            budget_min IS NULL
            OR budget_max IS NULL
            OR budget_min <= budget_max
        ),
    CONSTRAINT fk_itineraries_users
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);
-- ITENARARY STOPS
CREATE TABLE itinerary_stops (
    stop_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    itinerary_id BIGINT NOT NULL,
    place_id BIGINT NOT NULL,
    stop_order INT NOT NULL,
    planned_arrival_time TIME,
    planned_departure_time TIME,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_itinerary_stop_order
        UNIQUE (itinerary_id, stop_order),
    CONSTRAINT chk_stop_order
        CHECK (stop_order > 0),
    CONSTRAINT chk_stop_times
        CHECK (
            planned_arrival_time IS NULL
            OR planned_departure_time IS NULL
            OR planned_departure_time >= planned_arrival_time
        ),
    CONSTRAINT fk_stops_itineraries
        FOREIGN KEY (itinerary_id)
        REFERENCES itineraries(itinerary_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_stops_places
        FOREIGN KEY (place_id)
        REFERENCES places(place_id)
        ON DELETE RESTRICT
);
-- INDEXES
-- Users
CREATE INDEX idx_users_role
ON users(role_id);
-- Places
CREATE INDEX idx_places_category
ON places(category_id);
CREATE INDEX idx_places_price
ON places(min_price, max_price);
CREATE INDEX idx_places_coordinates
ON places(latitude, longitude);
CREATE INDEX idx_places_name
ON places(place_name);
-- Place Images
CREATE INDEX idx_images_place
ON place_images(place_id);
-- Reviews
CREATE INDEX idx_reviews_place
ON reviews(place_id);
CREATE INDEX idx_reviews_user
ON reviews(user_id);
-- Favorites
CREATE INDEX idx_favorites_user
ON favorites(user_id);
-- User Preferences
CREATE INDEX idx_preferences_user
ON user_preferences(user_id);
-- Recommendation Interactions
CREATE INDEX idx_interactions_user
ON recommendation_interactions(user_id);
CREATE INDEX idx_interactions_place
ON recommendation_interactions(place_id);
-- Itineraries
CREATE INDEX idx_itineraries_user
ON itineraries(user_id);
-- Itinerary Stops
CREATE INDEX idx_stops_itinerary
ON itinerary_stops(itinerary_id);
CREATE INDEX idx_stops_place
ON itinerary_stops(place_id);
