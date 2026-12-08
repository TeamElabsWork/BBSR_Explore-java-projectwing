\# BBSR-Explore Entity Relationship Diagram



\## Overview



This ER diagram represents the relational database structure of BBSR-Explore.



It contains 11 core entities required for user management, place discovery, reviews, recommendations, and itinerary planning.



\## ER Diagram



```mermaid

erDiagram



&#x20;   ROLES ||--o{ USERS : has



&#x20;   USERS ||--o{ REVIEWS : writes

&#x20;   PLACES ||--o{ REVIEWS : receives



&#x20;   USERS ||--o{ FAVORITES : saves

&#x20;   PLACES ||--o{ FAVORITES : added\_to



&#x20;   CATEGORIES ||--o{ PLACES : classifies



&#x20;   PLACES ||--o{ PLACE\_IMAGES : contains



&#x20;   USERS ||--o{ USER\_PREFERENCES : has

&#x20;   CATEGORIES ||--o{ USER\_PREFERENCES : preferred\_by



&#x20;   USERS ||--o{ RECOMMENDATION\_INTERACTIONS : performs

&#x20;   PLACES ||--o{ RECOMMENDATION\_INTERACTIONS : receives



&#x20;   USERS ||--o{ ITINERARIES : creates



&#x20;   ITINERARIES ||--o{ ITINERARY\_STOPS : contains

&#x20;   PLACES ||--o{ ITINERARY\_STOPS : included\_in



&#x20;   ROLES {

&#x20;       INT role\_id PK

&#x20;       VARCHAR role\_name

&#x20;   }



&#x20;   USERS {

&#x20;       BIGINT user\_id PK

&#x20;       INT role\_id FK

&#x20;       VARCHAR username

&#x20;       VARCHAR email

&#x20;       VARCHAR password\_hash

&#x20;   }



&#x20;   CATEGORIES {

&#x20;       INT category\_id PK

&#x20;       VARCHAR category\_name

&#x20;       TEXT description

&#x20;   }



&#x20;   PLACES {

&#x20;       BIGINT place\_id PK

&#x20;       INT category\_id FK

&#x20;       VARCHAR place\_name

&#x20;       TEXT address

&#x20;       DECIMAL latitude

&#x20;       DECIMAL longitude

&#x20;       DECIMAL min\_price

&#x20;       DECIMAL max\_price

&#x20;       JSON opening\_hours

&#x20;       BOOLEAN is\_wheelchair\_accessible

&#x20;       BOOLEAN has\_parking

&#x20;       BOOLEAN has\_restroom

&#x20;   }



&#x20;   PLACE\_IMAGES {

&#x20;       BIGINT image\_id PK

&#x20;       BIGINT place\_id FK

&#x20;       VARCHAR image\_url

&#x20;       VARCHAR caption

&#x20;       BOOLEAN is\_primary

&#x20;   }



&#x20;   REVIEWS {

&#x20;       BIGINT review\_id PK

&#x20;       BIGINT user\_id FK

&#x20;       BIGINT place\_id FK

&#x20;       INT rating

&#x20;       TEXT review\_text

&#x20;   }



&#x20;   FAVORITES {

&#x20;       BIGINT favorite\_id PK

&#x20;       BIGINT user\_id FK

&#x20;       BIGINT place\_id FK

&#x20;   }



&#x20;   USER\_PREFERENCES {

&#x20;       BIGINT preference\_id PK

&#x20;       BIGINT user\_id FK

&#x20;       INT category\_id FK

&#x20;       DECIMAL preference\_score

&#x20;   }



&#x20;   RECOMMENDATION\_INTERACTIONS {

&#x20;       BIGINT interaction\_id PK

&#x20;       BIGINT user\_id FK

&#x20;       BIGINT place\_id FK

&#x20;       VARCHAR interaction\_type

&#x20;       VARCHAR recommendation\_source

&#x20;   }



&#x20;   ITINERARIES {

&#x20;       BIGINT itinerary\_id PK

&#x20;       BIGINT user\_id FK

&#x20;       VARCHAR itinerary\_name

&#x20;       DATE travel\_date

&#x20;       DECIMAL budget\_min

&#x20;       DECIMAL budget\_max

&#x20;   }



&#x20;   ITINERARY\_STOPS {

&#x20;       BIGINT stop\_id PK

&#x20;       BIGINT itinerary\_id FK

&#x20;       BIGINT place\_id FK

&#x20;       INT stop\_order

&#x20;       TIME planned\_arrival\_time

&#x20;       TIME planned\_departure\_time

&#x20;   }

```



\## Relationship Explanation



| Relationship | Description |

|---|---|

| Roles – Users | One role can be assigned to multiple users. |

| Users – Reviews | A user can write multiple reviews. |

| Places – Reviews | A place can receive multiple reviews. |

| Users – Favorites | A user can save multiple places. |

| Places – Favorites | A place can be favourited by multiple users. |

| Categories – Places | One category can contain multiple places. |

| Places – Place Images | A place can have multiple images. |

| Users – User Preferences | A user can have multiple preferences. |

| Categories – User Preferences | A category can be preferred by multiple users. |

| Users – Recommendation Interactions | A user can perform multiple interactions. |

| Places – Recommendation Interactions | A place can receive multiple interactions. |

| Users – Itineraries | A user can create multiple itineraries. |

| Itineraries – Itinerary Stops | An itinerary can contain multiple stops. |

| Places – Itinerary Stops | A place can appear in multiple itinerary stops. |



\## Conclusion



The ER diagram represents all 11 core entities and their relationships. It provides the foundation for implementing the BBSR-Explore relational MySQL database.

