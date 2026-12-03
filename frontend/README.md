# Frontend — BBSR-explore

Frontend web interface for **BBSR-explore**, a city discovery and outing planner for Bhubaneswar, Odisha.

## Current Status
- **Implemented (Issues #14 & #15):** Responsive Bootstrap 5 layout, custom theme, category chips, keyword search, multi-criteria filtering, Trending/Hidden Gems views, quick-view venue details modal, and local favorites persistence.
- **Planned:** Full venue detail and comparison page (Issue #16), authentication and user dashboard (Issue #17), and smart exploration / AI chatbot / itinerary planner UI (Issue #18).

## Directory Structure
```text
frontend/
├── index.html          # Landing page, search bar, filters, and venue discovery grid
├── README.md           # Frontend setup and architecture documentation
├── css/
│   └── style.css       # Custom theme variables, cards, chips, and skeleton animations
├── js/
│   ├── mock-data.js    # Sample Bhubaneswar venues and the 9 official categories
│   ├── ui.js           # Shared UI helpers (XSS escaping, skeletons, empty/error states, toasts)
│   ├── api.js          # REST API client wrapper (/api/v1/*) with mock-mode toggle
│   └── main.js         # Discovery page controller and event handlers
└── assets/             # Static images and local icons