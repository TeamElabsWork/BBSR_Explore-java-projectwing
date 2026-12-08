\# BBSR-Explore Database Schema Specification



\## 1. Introduction



This document describes the relational MySQL database schema designed for the BBSR-Explore project.



The database supports user management, place discovery, categories, reviews, favourites, recommendations, and itinerary planning.



The schema consists of 11 core tables.



\## 2. Database Information



| Property | Value |

|---|---|

| Database Name | bbsr\_explore |

| Database Type | MySQL |

| Number of Tables | 11 |

| Data Model | Relational |

| Primary Keys | Auto-increment IDs |

| Relationships | Foreign Keys |



\## 3. Table Specifications



\### 3.1 ROLES



Stores different access-control roles.



| Column | Data Type | Constraint |

|---|---|---|

| role\_id | INT | Primary Key, Auto Increment |

| role\_name | VARCHAR(50) | NOT NULL, UNIQUE |



\### 3.2 USERS



Stores registered user information.



| Column | Data Type | Constraint |

|---|---|---|

| user\_id | BIGINT | Primary Key, Auto Increment |

| role\_id | INT | Foreign Key |

| username | VARCHAR(100) | NOT NULL, UNIQUE |

| email | VARCHAR(150) | NOT NULL, UNIQUE |

| password\_hash | VARCHAR(255) | NOT NULL |

| created\_at | TIMESTAMP | Default Current Timestamp |

| updated\_at | TIMESTAMP | Automatically Updated |



Foreign Key: role\_id references roles(role\_id).



\### 3.3 CATEGORIES



Stores different categories of places.



| Column | Data Type | Constraint |

|---|---|---|

| category\_id | INT | Primary Key, Auto Increment |

| category\_name | VARCHAR(100) | NOT NULL, UNIQUE |

| description | TEXT | Optional |



\### 3.4 PLACES



Stores information about places in Bhubaneswar.



| Column | Data Type | Constraint |

|---|---|---|

| place\_id | BIGINT | Primary Key, Auto Increment |

| category\_id | INT | Foreign Key, NOT NULL |

| place\_name | VARCHAR(200) | NOT NULL |

| description | TEXT | Optional |

| address | TEXT | Optional |

| latitude | DECIMAL(10,7) | Optional |

| longitude | DECIMAL(10,7) | Optional |

| min\_price | DECIMAL(10,2) | Optional |

| max\_price | DECIMAL(10,2) | Optional |

| opening\_hours | JSON | Optional |

| is\_wheelchair\_accessible | BOOLEAN | Default FALSE |

| has\_parking | BOOLEAN | Default FALSE |

| has\_restroom | BOOLEAN | Default FALSE |

| contact\_number | VARCHAR(20) | Optional |

| website | VARCHAR(255) | Optional |

| average\_rating | DECIMAL(3,2) | Default 0.00 |

| is\_active | BOOLEAN | Default TRUE |

| created\_at | TIMESTAMP | Default Current Timestamp |

| updated\_at | TIMESTAMP | Automatically Updated |



Foreign Key: category\_id references categories(category\_id).



\### 3.5 PLACE\_IMAGES



Stores images associated with places.



| Column | Data Type | Constraint |

|---|---|---|

| image\_id | BIGINT | Primary Key, Auto Increment |

| place\_id | BIGINT | Foreign Key, NOT NULL |

| image\_url | VARCHAR(500) | NOT NULL |

| caption | VARCHAR(255) | Optional |

| is\_primary | BOOLEAN | Default FALSE |

| created\_at | TIMESTAMP | Default Current Timestamp |



Foreign Key: place\_id references places(place\_id).



\### 3.6 REVIEWS



Stores reviews and ratings submitted by users.



| Column | Data Type | Constraint |

|---|---|---|

| review\_id | BIGINT | Primary Key, Auto Increment |

| user\_id | BIGINT | Foreign Key, NOT NULL |

| place\_id | BIGINT | Foreign Key, NOT NULL |

| rating | INT | NOT NULL, CHECK 1–5 |

| review\_text | TEXT | Optional |

| created\_at | TIMESTAMP | Default Current Timestamp |

| updated\_at | TIMESTAMP | Automatically Updated |



Foreign Keys:

\- user\_id references users(user\_id).

\- place\_id references places(place\_id).



Unique Constraint: A user can submit only one review per place.



\### 3.7 FAVORITES



Stores places saved by users.



| Column | Data Type | Constraint |

|---|---|---|

| favorite\_id | BIGINT | Primary Key, Auto Increment |

| user\_id | BIGINT | Foreign Key, NOT NULL |

| place\_id | BIGINT | Foreign Key, NOT NULL |

| created\_at | TIMESTAMP | Default Current Timestamp |



Foreign Keys:

\- user\_id references users(user\_id).

\- place\_id references places(place\_id).



Unique Constraint: A user cannot favourite the same place more than once.



\### 3.8 USER\_PREFERENCES



Stores user interests and category preferences.



| Column | Data Type | Constraint |

|---|---|---|

| preference\_id | BIGINT | Primary Key, Auto Increment |

| user\_id | BIGINT | Foreign Key, NOT NULL |

| category\_id | INT | Foreign Key, NOT NULL |

| preference\_score | DECIMAL(5,2) | Default 0.00 |



Foreign Keys:

\- user\_id references users(user\_id).

\- category\_id references categories(category\_id).



Unique Constraint: One preference record per user and category.



\### 3.9 RECOMMENDATION\_INTERACTIONS



Tracks how users interact with recommended places.



| Column | Data Type | Constraint |

|---|---|---|

| interaction\_id | BIGINT | Primary Key, Auto Increment |

| user\_id | BIGINT | Foreign Key, NOT NULL |

| place\_id | BIGINT | Foreign Key, NOT NULL |

| interaction\_type | VARCHAR(50) | NOT NULL |

| recommendation\_source | VARCHAR(100) | Optional |

| interacted\_at | TIMESTAMP | Default Current Timestamp |



Foreign Keys:

\- user\_id references users(user\_id).

\- place\_id references places(place\_id).



\### 3.10 ITINERARIES



Stores travel plans created by users.



| Column | Data Type | Constraint |

|---|---|---|

| itinerary\_id | BIGINT | Primary Key, Auto Increment |

| user\_id | BIGINT | Foreign Key, NOT NULL |

| itinerary\_name | VARCHAR(200) | NOT NULL |

| description | TEXT | Optional |

| travel\_date | DATE | Optional |

| budget\_min | DECIMAL(10,2) | Optional |

| budget\_max | DECIMAL(10,2) | Optional |

| created\_at | TIMESTAMP | Default Current Timestamp |

| updated\_at | TIMESTAMP | Automatically Updated |



Foreign Key: user\_id references users(user\_id).



Check Constraint: budget\_min must not exceed budget\_max when both values are provided.



\### 3.11 ITINERARY\_STOPS



Stores individual places included in an itinerary.



| Column | Data Type | Constraint |

|---|---|---|

| stop\_id | BIGINT | Primary Key, Auto Increment |

| itinerary\_id | BIGINT | Foreign Key, NOT NULL |

| place\_id | BIGINT | Foreign Key, NOT NULL |

| stop\_order | INT | NOT NULL, CHECK greater than 0 |

| planned\_arrival\_time | TIME | Optional |

| planned\_departure\_time | TIME | Optional |

| notes | TEXT | Optional |

| created\_at | TIMESTAMP | Default Current Timestamp |



Foreign Keys:

\- itinerary\_id references itineraries(itinerary\_id).

\- place\_id references places(place\_id).



Unique Constraint: Each stop order must be unique within an itinerary.



Check Constraint: Departure time must not be earlier than arrival time when both are provided.



\## 4. Relationships Between Tables



| Parent Table | Child Table | Relationship |

|---|---|---|

| roles | users | One-to-Many |

| categories | places | One-to-Many |

| places | place\_images | One-to-Many |

| users | reviews | One-to-Many |

| places | reviews | One-to-Many |

| users | favorites | One-to-Many |

| places | favorites | One-to-Many |

| users | user\_preferences | One-to-Many |

| categories | user\_preferences | One-to-Many |

| users | recommendation\_interactions | One-to-Many |

| places | recommendation\_interactions | One-to-Many |

| users | itineraries | One-to-Many |

| itineraries | itinerary\_stops | One-to-Many |

| places | itinerary\_stops | One-to-Many |



\## 5. Indexes



The schema includes indexes to improve query performance.



| Index | Table | Purpose |

|---|---|---|

| idx\_places\_category | places | Filter places by category |

| idx\_places\_price | places | Filter places by price |

| idx\_places\_coordinates | places | Search using coordinates |

| idx\_places\_name | places | Search places by name |

| idx\_images\_place | place\_images | Retrieve images by place |

| idx\_reviews\_place | reviews | Retrieve reviews by place |

| idx\_interactions\_user | recommendation\_interactions | Find interactions by user |

| idx\_interactions\_place | recommendation\_interactions | Find interactions by place |

| idx\_itineraries\_user | itineraries | Retrieve user itineraries |

| idx\_stops\_place | itinerary\_stops | Find itineraries containing a place |



\## 6. Constraints and Data Integrity



The database uses:



\- Primary Keys to uniquely identify records.

\- Foreign Keys to maintain relationships.

\- UNIQUE constraints to prevent duplicate entries.

\- NOT NULL constraints for mandatory fields.

\- CHECK constraints to validate ratings, prices, coordinates, and itinerary ordering.

\- DEFAULT values for selected fields.

\- ON DELETE CASCADE where dependent records should be removed with their parent.

\- ON DELETE RESTRICT to prevent deleting places that are still used in itinerary stops.



\## 7. Conclusion



The proposed database schema provides a relational foundation for BBSR-Explore.



It supports user management, city-wide place discovery, reviews, favourites, recommendations, and multi-stop itinerary planning.

