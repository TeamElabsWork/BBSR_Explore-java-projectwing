(function () {
  const FAVORITES_KEY = "bbsr_favorites";
  const detailContainer = document.getElementById("placeDetailContainer");
  const reviewsSection = document.getElementById("reviewsSection");
  const reviewsList = document.getElementById("reviewsList");
  const reviewsCountBadge = document.getElementById("reviewsCountBadge");
  const reviewForm = document.getElementById("reviewForm");
  const navCompareCount = document.getElementById("navCompareCount");

  const params = new URLSearchParams(window.location.search);
  const rawId = Number(params.get("id"));
  const placeId = Number.isFinite(rawId) && rawId > 0 ? rawId : 1;

  function getFavorites() {
    try {
      const saved = JSON.parse(localStorage.getItem(FAVORITES_KEY) || "[]");
      return Array.isArray(saved) ? saved.map(Number) : [];
    } catch {
      return [];
    }
  }

  function toggleFavorite(id) {
    const favorites = getFavorites();
    const index = favorites.indexOf(id);
    let saved;
    if (index === -1) {
      favorites.push(id);
      saved = true;
    } else {
      favorites.splice(index, 1);
      saved = false;
    }
    localStorage.setItem(FAVORITES_KEY, JSON.stringify(favorites));
    return saved;
  }

  function updateCompareBadge() {
    if (navCompareCount) {
      navCompareCount.textContent = String(CompareStore.getIds().length);
    }
  }

  function formatBudget(place) {
    if (place.minBudget === 0 && place.maxBudget === 0) return "Free Entry";
    if (place.minBudget === 0) return `Free – ₹${place.maxBudget}`;
    return `₹${place.minBudget} – ₹${place.maxBudget}`;
  }

  function renderStars(rating) {
    const rounded = Math.max(1, Math.min(5, Math.round(Number(rating) || 0)));
    return "★".repeat(rounded) + "☆".repeat(5 - rounded);
  }

  function renderPlace(place) {
    document.title = `${place.name} — BBSR-explore`;
    const isFav = getFavorites().includes(place.id);
    const isCompared = CompareStore.has(place.id);

    const bannerHtml = place.imageUrl
      ? `<img src="${UI.escapeHtml(place.imageUrl)}" alt="${UI.escapeHtml(place.name)}" class="w-100 rounded-4 mb-4" style="max-height: 320px; object-fit: cover;" />`
      : `<div class="venue-fallback-banner rounded-4 mb-4" style="height: 220px;">
           <span class="fw-semibold fs-5">${UI.escapeHtml(place.category)}</span>
           <span class="small mt-1">${UI.escapeHtml(place.area)}</span>
         </div>`;

    const amenitiesHtml = (place.amenities || [])
      .map(
        (item) =>
          `<span class="badge rounded-pill text-bg-light border px-3 py-2">${UI.escapeHtml(item)}</span>`
      )
      .join("");

    const moodsHtml = (place.moodTags || [])
      .map(
        (tag) =>
          `<span class="badge rounded-pill bg-success-subtle text-success-emphasis border border-success-subtle px-3 py-2">#${UI.escapeHtml(tag)}</span>`
      )
      .join("");

    detailContainer.innerHTML = `
      <article class="bg-white border rounded-4 p-4 p-md-5">
        ${bannerHtml}

        <div class="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-3">
          <div>
            <div class="d-flex flex-wrap gap-2 mb-2">
              <span class="badge text-bg-secondary">${UI.escapeHtml(place.category)}</span>
              ${place.isOpenNow ? '<span class="badge text-bg-success">Open Now</span>' : '<span class="badge text-bg-danger">Closed</span>'}
              ${place.isTrending ? '<span class="badge text-bg-warning">Trending</span>' : ""}
              ${place.isHiddenGem ? '<span class="badge text-bg-info">Hidden Gem</span>' : ""}
              ${place.wheelchairAccessible ? '<span class="badge text-bg-light border">♿ Wheelchair Accessible</span>' : ""}
            </div>
            <h1 class="h2 fw-bold mb-1">${UI.escapeHtml(place.name)}</h1>
            <p class="text-muted mb-0">📍 ${UI.escapeHtml(place.area)}</p>
          </div>

          <div class="d-flex flex-wrap gap-2">
            <button type="button" class="btn ${isFav ? "btn-danger" : "btn-outline-danger"}" id="detailFavBtn">
              ${isFav ? "♥ Saved" : "♡ Save"}
            </button>
            <button type="button" class="btn ${isCompared ? "btn-dark" : "btn-outline-dark"}" id="detailCompareBtn">
              ${isCompared ? "✓ In Compare" : "⚖ Add to Compare"}
            </button>
          </div>
        </div>

        <p class="lead fs-6 text-secondary mb-4">${UI.escapeHtml(place.description)}</p>

        <!-- Key Metrics -->
        <div class="row g-3 mb-4">
          <div class="col-6 col-md-3">
            <div class="border rounded-3 p-3 h-100 bg-light-subtle">
              <div class="small text-muted">Rating</div>
              <div class="fw-bold fs-5">★ ${UI.escapeHtml(place.rating)} <span class="small fw-normal text-muted">(${UI.escapeHtml(place.reviewCount)})</span></div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="border rounded-3 p-3 h-100 bg-light-subtle">
              <div class="small text-muted">Est. Budget</div>
              <div class="fw-bold fs-5">${UI.escapeHtml(formatBudget(place))}</div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="border rounded-3 p-3 h-100 bg-light-subtle">
              <div class="small text-muted">Distance</div>
              <div class="fw-bold fs-5">${UI.escapeHtml(place.straightLineDistanceKm)} km</div>
            </div>
          </div>
          <div class="col-6 col-md-3">
            <div class="border rounded-3 p-3 h-100 bg-light-subtle">
              <div class="small text-muted">Timings</div>
              <div class="fw-bold small mt-1">${UI.escapeHtml(place.openingHours)}</div>
            </div>
          </div>
        </div>

        <div class="row g-4">
          <div class="col-md-6">
            <h2 class="h6 fw-bold text-uppercase text-muted mb-2">Amenities & Facilities</h2>
            <div class="d-flex flex-wrap gap-2">
              ${amenitiesHtml || '<span class="text-muted small">Standard public access</span>'}
            </div>
          </div>
          <div class="col-md-6">
            <h2 class="h6 fw-bold text-uppercase text-muted mb-2">Vibe & Mood Tags</h2>
            <div class="d-flex flex-wrap gap-2">
              ${moodsHtml || '<span class="text-muted small">General outing</span>'}
            </div>
          </div>
        </div>
      </article>
    `;

    const favBtn = document.getElementById("detailFavBtn");
    if (favBtn) {
      favBtn.addEventListener("click", () => {
        const nowSaved = toggleFavorite(place.id);
        favBtn.className = `btn ${nowSaved ? "btn-danger" : "btn-outline-danger"}`;
        favBtn.textContent = nowSaved ? "♥ Saved" : "♡ Save";
        UI.showToast(nowSaved ? `Saved ${place.name} to favorites.` : `Removed ${place.name} from favorites.`);
      });
    }

    const compareBtn = document.getElementById("detailCompareBtn");
    if (compareBtn) {
      compareBtn.addEventListener("click", () => {
        const result = CompareStore.toggle(place.id);
        if (result.limitReached) {
          UI.showToast("You can compare up to 4 venues at once. Remove one on the Compare page.", "warning");
          return;
        }
        compareBtn.className = `btn ${result.added ? "btn-dark" : "btn-outline-dark"}`;
        compareBtn.textContent = result.added ? "✓ In Compare" : "⚖ Add to Compare";
        updateCompareBadge();
        UI.showToast(
          result.added ? `Added ${place.name} to comparison (${result.ids.length}/4).` : `Removed ${place.name} from comparison.`
        );
      });
    }
  }

  function renderReviews(reviews) {
    if (reviewsCountBadge) {
      reviewsCountBadge.textContent = `${reviews.length} ${reviews.length === 1 ? "review" : "reviews"}`;
    }

    if (!reviews.length) {
      reviewsList.innerHTML = `
        <div class="text-center text-muted border rounded-3 p-4">
          No reviews yet. Be the first to share your tips for this venue!
        </div>
      `;
      return;
    }

    reviewsList.innerHTML = reviews
      .map(
        (rev) => `
        <div class="border rounded-3 p-3">
          <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
            <div>
              <strong class="d-block">${UI.escapeHtml(rev.author)}</strong>
              <span class="badge text-bg-light border small">${UI.escapeHtml(rev.visitType)}</span>
            </div>
            <div class="text-end">
              <div class="text-warning fw-semibold">${renderStars(rev.rating)}</div>
              <small class="text-muted">${UI.escapeHtml(rev.date)}</small>
            </div>
          </div>
          <p class="mb-0 mt-2 small text-secondary">${UI.escapeHtml(rev.comment)}</p>
        </div>
      `
      )
      .join("");
  }

  async function init() {
    updateCompareBadge();
    try {
      const [place, reviews] = await Promise.all([
        ApiClient.getPlaceById(placeId),
        ApiClient.getReviewsByPlaceId(placeId)
      ]);
      renderPlace(place);
      renderReviews(reviews);
      if (reviewsSection) reviewsSection.classList.remove("d-none");
    } catch (err) {
      UI.renderErrorState(detailContainer, err.message || "Could not load venue details.", init);
    }
  }

  if (reviewForm) {
    reviewForm.addEventListener("submit", async (e) => {
      e.preventDefault();
      const authorInput = document.getElementById("reviewAuthor");
      const ratingInput = document.getElementById("reviewRating");
      const visitTypeInput = document.getElementById("reviewVisitType");
      const commentInput = document.getElementById("reviewComment");

      if (!authorInput.value.trim() || !commentInput.value.trim()) {
        UI.showToast("Please enter your name and a short review.", "warning");
        return;
      }

      await ApiClient.addPlaceReview(placeId, {
        author: authorInput.value,
        rating: ratingInput.value,
        visitType: visitTypeInput.value,
        comment: commentInput.value
      });

      reviewForm.reset();
      const updatedReviews = await ApiClient.getReviewsByPlaceId(placeId);
      renderReviews(updatedReviews);
      UI.showToast("Thank you! Your review has been posted.", "success");
    });
  }

  init();
})();