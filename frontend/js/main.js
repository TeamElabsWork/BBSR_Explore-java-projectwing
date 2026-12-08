/**
 * Main controller for BBSR-explore Landing & Discovery Page (Issues #16, #17, #18 & #19).
 */
document.addEventListener("DOMContentLoaded", () => {
  const state = {
    keyword: "",
    category: "ALL",
    maxBudget: "",
    minRating: "",
    maxDistance: "",
    mood: "",
    openNow: false,
    onlyTrending: false,
    onlyHiddenGems: false,
    favorites: new Set(JSON.parse(localStorage.getItem("bbsr_favorites") || "[]"))
  };

  let currentPlaces = [];

  // DOM Elements
  const categoryContainer = document.getElementById("categoryChipsContainer");
  const venuesGrid = document.getElementById("venuesGrid");
  const resultsHeading = document.getElementById("resultsHeading");
  const resultsSubtext = document.getElementById("resultsSubtext");
  const resultsCountBadge = document.getElementById("resultsCountBadge");
  const savedCountBadge = document.getElementById("savedCountBadge");
  const navCompareCount = document.getElementById("navCompareCount");
  const navAuthBtn = document.getElementById("navAuthBtn");

  const searchForm = document.getElementById("searchForm");
  const keywordInput = document.getElementById("keywordInput");
  const budgetFilter = document.getElementById("budgetFilter");
  const ratingFilter = document.getElementById("ratingFilter");
  const distanceFilter = document.getElementById("distanceFilter");
  const moodFilter = document.getElementById("moodFilter");
  const openNowFilter = document.getElementById("openNowFilter");
  const resetFiltersBtn = document.getElementById("resetFiltersBtn");

  const navTrendingBtn = document.getElementById("navTrendingBtn");
  const navHiddenGemsBtn = document.getElementById("navHiddenGemsBtn");

  function formatBudget(min, max) {
    if (min === 0 && max === 0) return "Free Entry";
    if (min === 0) return `Free – ₹${max}`;
    return `₹${min} – ₹${max}`;
  }

  function updateSavedBadge() {
    savedCountBadge.textContent = `Saved: ${state.favorites.size}`;
  }

  function updateCompareBadge() {
    if (navCompareCount && typeof CompareStore !== "undefined") {
      navCompareCount.textContent = String(CompareStore.getIds().length);
    }
  }

  function syncAuthNavAndPreferences(applyDefaults = false) {
    if (typeof AuthStore === "undefined") return;
    const user = AuthStore.getCurrentUser();

    if (navAuthBtn) {
      if (user) {
        const firstName = user.name.split(" ")[0] || "Dashboard";
        navAuthBtn.textContent = `Hi, ${firstName} • Dashboard`;
        navAuthBtn.href = "dashboard.html";
        navAuthBtn.className = "btn btn-dark btn-sm";
      } else {
        navAuthBtn.textContent = "Sign In";
        navAuthBtn.href = "auth.html";
        navAuthBtn.className = "btn btn-outline-secondary btn-sm";
      }
    }

    if (applyDefaults && user && user.preferences) {
      if (user.preferences.maxBudget) {
        state.maxBudget = user.preferences.maxBudget;
        budgetFilter.value = user.preferences.maxBudget;
      }
      if (user.preferences.preferredMood) {
        state.mood = user.preferences.preferredMood;
        moodFilter.value = user.preferences.preferredMood;
      }
      if (user.preferences.maxDistance) {
        state.maxDistance = user.preferences.maxDistance;
        distanceFilter.value = user.preferences.maxDistance;
      }
    }
  }

  function saveFavoritesToStorage() {
    localStorage.setItem("bbsr_favorites", JSON.stringify([...state.favorites]));
    updateSavedBadge();
  }

  function updateSectionHeading() {
    if (state.onlyTrending) {
      resultsHeading.textContent = "Trending in Bhubaneswar";
      resultsSubtext.textContent = "Popular spots based on community ratings and visits";
    } else if (state.onlyHiddenGems) {
      resultsHeading.textContent = "Bhubaneswar Hidden Gems";
      resultsSubtext.textContent = "Lesser-known local spots with high ratings";
    } else if (state.category !== "ALL") {
      resultsHeading.textContent = state.category;
      resultsSubtext.textContent = "Filtered by selected category";
    } else {
      resultsHeading.textContent = "All Bhubaneswar Venues";
      resultsSubtext.textContent = "Showing curated places across the city";
    }
  }

  async function initCategories() {
    try {
      const categories = await ApiClient.getCategories();
      const allCategories = ["ALL", ...categories];

      categoryContainer.innerHTML = allCategories
        .map((cat) => {
          const label = cat === "ALL" ? "All Places" : cat;
          const activeClass = state.category === cat ? "active" : "";
          return `<button type="button" class="category-chip ${activeClass}" data-category="${UI.escapeHtml(cat)}">${UI.escapeHtml(label)}</button>`;
        })
        .join("");
    } catch (err) {
      categoryContainer.innerHTML = `<span class="text-danger small">Could not load categories.</span>`;
    }
  }

  function renderVenueCards(places) {
    currentPlaces = places;
    resultsCountBadge.textContent = `${places.length} ${places.length === 1 ? "place" : "places"}`;

    if (!places.length) {
      UI.renderEmptyState(
        venuesGrid,
        "No matching venues found",
        "Try clearing one or more filters, increasing your budget, or searching another Bhubaneswar area.",
        resetAllFilters
      );
      return;
    }

    venuesGrid.innerHTML = places
      .map((place) => {
        const isFav = state.favorites.has(place.id);
        const isCompared = typeof CompareStore !== "undefined" && CompareStore.has(place.id);

        const mediaHtml = place.imageUrl
          ? `<img src="${UI.escapeHtml(place.imageUrl)}" alt="${UI.escapeHtml(place.name)}" class="venue-card-img" loading="lazy" />`
          : `<div class="venue-fallback-banner">
               <span class="fw-semibold">${UI.escapeHtml(place.category)}</span>
               <span class="small">Photo coming soon</span>
             </div>`;

        const badges = [];
        if (place.isTrending) badges.push(`<span class="badge text-bg-warning">Trending</span>`);
        if (place.isHiddenGem) badges.push(`<span class="badge text-bg-success">Hidden Gem</span>`);

        return `
          <div class="col-md-6 col-lg-4">
            <article class="venue-card d-flex flex-column">
              <div class="position-relative">
                <a href="place.html?id=${place.id}" class="text-decoration-none">
                  ${mediaHtml}
                </a>
                <div class="position-absolute top-0 start-0 p-2 d-flex gap-1 flex-wrap">
                  ${badges.join("")}
                </div>
              </div>

              <div class="p-3 d-flex flex-column flex-grow-1">
                <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
                  <span class="small text-muted">${UI.escapeHtml(place.category)}</span>
                  <span class="badge text-bg-light border text-dark">★ ${UI.escapeHtml(place.rating)} (${UI.escapeHtml(place.reviewCount)})</span>
                </div>

                <h3 class="h5 fw-bold mb-1">
                  <a href="place.html?id=${place.id}" class="text-decoration-none text-dark">
                    ${UI.escapeHtml(place.name)}
                  </a>
                </h3>
                <p class="small text-muted mb-2">${UI.escapeHtml(place.area)}</p>
                <p class="small mb-3 flex-grow-1">${UI.escapeHtml(place.description)}</p>

                <div class="d-flex flex-wrap gap-2 small text-muted border-top pt-2 mb-3">
                  <span><strong>${UI.escapeHtml(formatBudget(place.minBudget, place.maxBudget))}</strong></span>
                  <span>•</span>
                  <span>~${UI.escapeHtml(place.straightLineDistanceKm)} km straight-line</span>
                </div>

                <div class="d-flex gap-2">
                  <a
                    href="place.html?id=${place.id}"
                    class="btn btn-bbsr btn-sm flex-grow-1"
                  >
                    View Details
                  </a>
                  <button
                    type="button"
                    class="btn btn-outline-secondary btn-sm"
                    data-action="quickview"
                    data-id="${place.id}"
                    title="Quick Preview"
                  >
                    Quick View
                  </button>
                  <button
                    type="button"
                    class="btn ${isCompared ? "btn-dark" : "btn-outline-dark"} btn-sm"
                    data-action="compare"
                    data-id="${place.id}"
                    aria-label="${isCompared ? "Remove from comparison" : "Add to comparison"}"
                    title="${isCompared ? "In Compare" : "Add to Compare"}"
                  >
                    ${isCompared ? "✓" : "⚖"}
                  </button>
                  <button
                    type="button"
                    class="btn ${isFav ? "btn-danger" : "btn-outline-secondary"} btn-sm"
                    data-action="favorite"
                    data-id="${place.id}"
                    aria-label="${isFav ? "Remove from favorites" : "Save to favorites"}"
                    title="${isFav ? "Saved" : "Save"}"
                  >
                    ${isFav ? "♥" : "♡"}
                  </button>
                </div>
              </div>
            </article>
          </div>
        `;
      })
      .join("");
  }

  async function loadVenues() {
    updateSectionHeading();
    UI.renderSkeletonCards(venuesGrid, 6);

    try {
      const places = await ApiClient.getPlaces(state);
      renderVenueCards(places);
    } catch (error) {
      UI.renderErrorState(
        venuesGrid,
        error.message || "Something went wrong while fetching venues.",
        loadVenues
      );
    }
  }

  async function openVenueModal(placeId) {
    const modalTitle = document.getElementById("modalVenueTitle");
    const modalBody = document.getElementById("modalVenueBody");
    const modalFullDetailsLink = document.getElementById("modalFullDetailsLink");

    modalTitle.textContent = "Loading...";
    modalBody.innerHTML = `<p class="text-muted mb-0">Fetching venue details...</p>`;
    if (modalFullDetailsLink) {
      modalFullDetailsLink.href = `place.html?id=${placeId}`;
    }

    const modalEl = document.getElementById("venueDetailModal");
    const modal = window.bootstrap.Modal.getOrCreateInstance(modalEl);
    modal.show();

    try {
      const p = await ApiClient.getPlaceById(placeId);
      modalTitle.textContent = p.name;

      const amenitiesHtml = (p.amenities || [])
        .map((item) => `<span class="badge text-bg-light border text-dark me-1 mb-1">${UI.escapeHtml(item)}</span>`)
        .join("");

      const moodsHtml = (p.moodTags || [])
        .map((tag) => `<span class="badge rounded-pill text-bg-secondary me-1">#${UI.escapeHtml(tag)}</span>`)
        .join("");

      modalBody.innerHTML = `
        <p class="text-muted mb-2">${UI.escapeHtml(p.category)} • ${UI.escapeHtml(p.area)}</p>
        <p>${UI.escapeHtml(p.description)}</p>
        <div class="row g-3 small bg-light p-3 rounded-3 mb-3">
          <div class="col-sm-6"><strong>Estimated Cost:</strong> ${UI.escapeHtml(formatBudget(p.minBudget, p.maxBudget))}</div>
          <div class="col-sm-6"><strong>Opening Hours:</strong> ${UI.escapeHtml(p.openingHours)}</div>
          <div class="col-sm-6"><strong>Rating:</strong> ★ ${UI.escapeHtml(p.rating)} (${UI.escapeHtml(p.reviewCount)} reviews)</div>
          <div class="col-sm-6"><strong>Wheelchair Accessible:</strong> ${p.wheelchairAccessible ? "Yes" : "Limited / No"}</div>
        </div>
        <div class="mb-2"><strong class="small d-block mb-1">Amenities:</strong>${amenitiesHtml || "None listed"}</div>
        <div><strong class="small d-block mb-1">Vibe / Mood:</strong>${moodsHtml || "General"}</div>
      `;
    } catch (err) {
      modalTitle.textContent = "Error";
      modalBody.innerHTML = `<div class="alert alert-danger mb-0">${UI.escapeHtml(err.message)}</div>`;
    }
  }

  function resetAllFilters() {
    state.keyword = "";
    state.category = "ALL";
    state.maxBudget = "";
    state.minRating = "";
    state.maxDistance = "";
    state.mood = "";
    state.openNow = false;
    state.onlyTrending = false;
    state.onlyHiddenGems = false;

    keywordInput.value = "";
    budgetFilter.value = "";
    ratingFilter.value = "";
    distanceFilter.value = "";
    moodFilter.value = "";
    openNowFilter.checked = false;

    document.querySelectorAll(".category-chip").forEach((chip) => {
      chip.classList.toggle("active", chip.dataset.category === "ALL");
    });

    loadVenues();
  }

  // Event Listeners
  searchForm.addEventListener("submit", (e) => {
    e.preventDefault();
    state.keyword = keywordInput.value;
    loadVenues();
  });

  categoryContainer.addEventListener("click", (e) => {
    const chip = e.target.closest(".category-chip");
    if (!chip) return;
    state.category = chip.dataset.category;
    state.onlyTrending = false;
    state.onlyHiddenGems = false;

    document.querySelectorAll(".category-chip").forEach((c) => c.classList.remove("active"));
    chip.classList.add("active");
    loadVenues();
  });

  budgetFilter.addEventListener("change", () => {
    state.maxBudget = budgetFilter.value;
    loadVenues();
  });

  ratingFilter.addEventListener("change", () => {
    state.minRating = ratingFilter.value;
    loadVenues();
  });

  distanceFilter.addEventListener("change", () => {
    state.maxDistance = distanceFilter.value;
    loadVenues();
  });

  moodFilter.addEventListener("change", () => {
    state.mood = moodFilter.value;
    loadVenues();
  });

  openNowFilter.addEventListener("change", () => {
    state.openNow = openNowFilter.checked;
    loadVenues();
  });

  resetFiltersBtn.addEventListener("click", resetAllFilters);

  navTrendingBtn.addEventListener("click", () => {
    state.onlyTrending = true;
    state.onlyHiddenGems = false;
    loadVenues();
  });

  navHiddenGemsBtn.addEventListener("click", () => {
    state.onlyHiddenGems = true;
    state.onlyTrending = false;
    loadVenues();
  });

  venuesGrid.addEventListener("click", (e) => {
    const btn = e.target.closest("button[data-action]");
    if (!btn) return;

    const action = btn.dataset.action;
    const placeId = Number(btn.dataset.id);

    if (action === "quickview") {
      openVenueModal(placeId);
    } else if (action === "compare") {
      const result = CompareStore.toggle(placeId);
      if (result.limitReached) {
        UI.showToast("You can compare up to 4 venues at once.", "warning");
        return;
      }
      updateCompareBadge();
      renderVenueCards(currentPlaces);
      UI.showToast(
        result.added
          ? `Added to comparison (${result.ids.length}/4). Click Compare in the navbar to view.`
          : "Removed from comparison."
      );
    } else if (action === "favorite") {
      if (state.favorites.has(placeId)) {
        state.favorites.delete(placeId);
        UI.showToast("Removed from saved venues.");
      } else {
        state.favorites.add(placeId);
        UI.showToast("Saved to your Bhubaneswar list!", "success");
      }
      saveFavoritesToStorage();
      renderVenueCards(currentPlaces);
    }
  });

  window.addEventListener("pageshow", () => {
    state.favorites = new Set(JSON.parse(localStorage.getItem("bbsr_favorites") || "[]"));
    updateSavedBadge();
    updateCompareBadge();
    syncAuthNavAndPreferences(false);
    if (currentPlaces.length) {
      renderVenueCards(currentPlaces);
    }
  });

  // Initial Load
  updateSavedBadge();
  updateCompareBadge();
  syncAuthNavAndPreferences(true);
  initCategories();
  loadVenues();
});