const ApiClient = {
  USE_MOCK_API: true,
  BASE_URL: "http://localhost:8080/api/v1",
  USER_REVIEWS_KEY: "bbsr_user_reviews",

  async _simulateDelay(ms = 250) {
    return new Promise((resolve) => setTimeout(resolve, ms));
  },

  async _fetchJson(endpoint, options = {}) {
    const response = await fetch(`${this.BASE_URL}${endpoint}`, {
      headers: { "Content-Type": "application/json", ...(options.headers || {}) },
      ...options
    });
    if (!response.ok) {
      throw new Error(`API Error (${response.status}): ${response.statusText}`);
    }
    return response.json();
  },

  async getCategories() {
    if (!this.USE_MOCK_API) {
      return this._fetchJson("/categories");
    }
    await this._simulateDelay(120);
    return [...MOCK_CATEGORIES];
  },

  async getPlaces(filters = {}) {
    if (!this.USE_MOCK_API) {
      const params = new URLSearchParams();
      Object.entries(filters).forEach(([key, val]) => {
        if (val !== "" && val !== null && val !== undefined && val !== false) {
          params.append(key, val);
        }
      });
      return this._fetchJson(`/places?${params.toString()}`);
    }

    await this._simulateDelay(260);
    let results = [...MOCK_PLACES];

    if (filters.keyword) {
      const q = filters.keyword.trim().toLowerCase();
      results = results.filter(
        (p) =>
          p.name.toLowerCase().includes(q) ||
          p.area.toLowerCase().includes(q) ||
          p.description.toLowerCase().includes(q) ||
          p.moodTags.some((tag) => tag.toLowerCase().includes(q))
      );
    }

    if (filters.category && filters.category !== "ALL") {
      results = results.filter((p) => p.category === filters.category);
    }

    if (filters.maxBudget !== "" && filters.maxBudget !== undefined) {
      const cap = Number(filters.maxBudget);
      if (!Number.isNaN(cap)) {
        results = results.filter((p) => p.minBudget <= cap);
      }
    }

    if (filters.minRating) {
      results = results.filter((p) => p.rating >= Number(filters.minRating));
    }

    if (filters.maxDistance) {
      results = results.filter((p) => p.straightLineDistanceKm <= Number(filters.maxDistance));
    }

    if (filters.mood) {
      results = results.filter((p) => p.moodTags.includes(filters.mood));
    }

    if (filters.openNow) {
      results = results.filter((p) => p.isOpenNow === true);
    }

    if (filters.onlyTrending) {
      results = results.filter((p) => p.isTrending === true);
    }

    if (filters.onlyHiddenGems) {
      results = results.filter((p) => p.isHiddenGem === true);
    }

    return results;
  },

  async getPlaceById(id) {
    if (!this.USE_MOCK_API) {
      return this._fetchJson(`/places/${encodeURIComponent(id)}`);
    }
    await this._simulateDelay(150);
    const place = MOCK_PLACES.find((p) => p.id === Number(id));
    if (!place) throw new Error("Venue not found.");
    return place;
  },

  async comparePlaces(ids = []) {
    if (!this.USE_MOCK_API) {
      return this._fetchJson(`/places/compare?ids=${ids.join(",")}`);
    }
    await this._simulateDelay(180);
    const idSet = new Set(ids.map(Number));
    return MOCK_PLACES.filter((p) => idSet.has(p.id));
  },

  async getReviewsByPlaceId(placeId) {
    const numericId = Number(placeId);
    if (!this.USE_MOCK_API) {
      return this._fetchJson(`/places/${encodeURIComponent(numericId)}/reviews`);
    }
    await this._simulateDelay(140);
    const baseReviews = (typeof MOCK_REVIEWS !== "undefined" && MOCK_REVIEWS[numericId]) || [];
    const savedMap = JSON.parse(localStorage.getItem(this.USER_REVIEWS_KEY) || "{}");
    const userReviews = savedMap[numericId] || [];
    return [...userReviews, ...baseReviews];
  },

  async addPlaceReview(placeId, review) {
    const numericId = Number(placeId);
    if (!this.USE_MOCK_API) {
      return this._fetchJson(`/places/${encodeURIComponent(numericId)}/reviews`, {
        method: "POST",
        body: JSON.stringify(review)
      });
    }
    await this._simulateDelay(180);
    const newReview = {
      id: Date.now(),
      author: review.author.trim() || "Bhubaneswar Explorer",
      rating: Number(review.rating),
      visitType: review.visitType || "General Visit",
      date: new Date().toISOString().split("T")[0],
      comment: review.comment.trim()
    };
    const savedMap = JSON.parse(localStorage.getItem(this.USER_REVIEWS_KEY) || "{}");
    savedMap[numericId] = [newReview, ...(savedMap[numericId] || [])];
    localStorage.setItem(this.USER_REVIEWS_KEY, JSON.stringify(savedMap));
    return newReview;
  }
};

const CompareStore = {
  STORAGE_KEY: "bbsr_compare_ids",
  MAX_ITEMS: 4,

  getIds() {
    try {
      const raw = JSON.parse(localStorage.getItem(this.STORAGE_KEY) || "[]");
      return Array.isArray(raw) ? raw.map(Number) : [];
    } catch {
      return [];
    }
  },

  has(id) {
    return this.getIds().includes(Number(id));
  },

  toggle(id) {
    const numericId = Number(id);
    const ids = this.getIds();
    const index = ids.indexOf(numericId);

    if (index !== -1) {
      ids.splice(index, 1);
      localStorage.setItem(this.STORAGE_KEY, JSON.stringify(ids));
      return { added: false, ids };
    }

    if (ids.length >= this.MAX_ITEMS) {
      return { added: false, limitReached: true, ids };
    }

    ids.push(numericId);
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify(ids));
    return { added: true, ids };
  },

  remove(id) {
    const numericId = Number(id);
    const ids = this.getIds().filter((item) => item !== numericId);
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify(ids));
    return ids;
  },

  clear() {
    localStorage.setItem(this.STORAGE_KEY, JSON.stringify([]));
  }
};