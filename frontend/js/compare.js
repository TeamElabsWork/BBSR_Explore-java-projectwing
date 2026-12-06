(function () {
  const navCompareCount = document.getElementById("navCompareCount");
  const slotCounter = document.getElementById("slotCounter");
  const addVenueSelect = document.getElementById("addVenueSelect");
  const addVenueBtn = document.getElementById("addVenueBtn");
  const quickAddForm = document.getElementById("quickAddForm");
  const clearCompareBtn = document.getElementById("clearCompareBtn");
  const singleVenueNotice = document.getElementById("singleVenueNotice");
  const compareContainer = document.getElementById("compareContainer");

  let allPlaces = [];

  function formatBudget(place) {
    if (place.minBudget === 0 && place.maxBudget === 0) return "Free Entry";
    if (place.minBudget === 0) return `Free – ₹${place.maxBudget}`;
    return `₹${place.minBudget} – ₹${place.maxBudget}`;
  }

  function updateCounters(count) {
    if (navCompareCount) navCompareCount.textContent = String(count);
    if (slotCounter) slotCounter.textContent = `${count}/${CompareStore.MAX_ITEMS}`;
    if (clearCompareBtn) {
      clearCompareBtn.classList.toggle("d-none", count === 0);
    }
    if (singleVenueNotice) {
      singleVenueNotice.classList.toggle("d-none", count !== 1);
    }
  }

  function populateDropdown(selectedIds) {
    const selectedSet = new Set(selectedIds);
    const available = allPlaces.filter((p) => !selectedSet.has(p.id));
    const isFull = selectedIds.length >= CompareStore.MAX_ITEMS;

    if (isFull) {
      addVenueSelect.innerHTML = `<option value="">Maximum 4 venues selected (remove one to add another)</option>`;
      addVenueSelect.disabled = true;
      addVenueBtn.disabled = true;
      return;
    }

    addVenueSelect.disabled = false;
    addVenueBtn.disabled = false;

    const optionsHtml = available
      .map(
        (p) =>
          `<option value="${p.id}">${UI.escapeHtml(p.name)} — ${UI.escapeHtml(p.area)} (${UI.escapeHtml(formatBudget(p))})</option>`
      )
      .join("");

    addVenueSelect.innerHTML = `
      <option value="">Choose a Bhubaneswar venue to add...</option>
      ${optionsHtml}
    `;
  }

  function renderComparisonTable(places) {
    if (!places.length) {
      compareContainer.innerHTML = `
        <div class="bg-white border rounded-4 p-5 text-center">
          <h2 class="h5 fw-bold mb-2">No venues selected for comparison</h2>
          <p class="text-muted mb-3">Pick 2 to 4 places from the dropdown above—or browse the discovery page—to compare budget, ratings, distance, and amenities.</p>
          <a href="index.html" class="btn btn-bbsr btn-sm">Browse Bhubaneswar Places</a>
        </div>
      `;
      return;
    }

    const canHighlight = places.length >= 2;
    const highestRating = Math.max(...places.map((p) => Number(p.rating) || 0));
    const lowestMinBudget = Math.min(...places.map((p) => Number(p.minBudget) || 0));
    const closestDistance = Math.min(...places.map((p) => Number(p.straightLineDistanceKm) || Infinity));

    const headerCols = places
      .map(
        (p) => `
        <th scope="col" class="align-top p-3" style="min-width: 220px;">
          <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
            <span class="badge text-bg-secondary">${UI.escapeHtml(p.category)}</span>
            <button
              type="button"
              class="btn btn-sm btn-outline-danger py-0 px-2 remove-compare-btn"
              data-id="${p.id}"
              aria-label="Remove ${UI.escapeHtml(p.name)} from comparison"
              title="Remove"
            >
              ×
            </button>
          </div>
          <div class="fw-bold fs-6 mb-1">
            <a href="place.html?id=${p.id}" class="text-decoration-none text-dark">
              ${UI.escapeHtml(p.name)}
            </a>
          </div>
          <div class="small fw-normal text-muted mb-2">📍 ${UI.escapeHtml(p.area)}</div>
          <a href="place.html?id=${p.id}" class="btn btn-outline-dark btn-sm w-100">View Details</a>
        </th>
      `
      )
      .join("");

    const ratingCols = places
      .map((p) => {
        const isBest = canHighlight && Number(p.rating) === highestRating;
        return `
          <td class="p-3">
            <span class="fw-bold">★ ${UI.escapeHtml(p.rating)}</span>
            <span class="text-muted small">(${UI.escapeHtml(p.reviewCount)} reviews)</span>
            ${isBest ? '<div><span class="badge bg-success-subtle text-success-emphasis border border-success-subtle mt-1">Highest Rated</span></div>' : ""}
          </td>
        `;
      })
      .join("");

    const budgetCols = places
      .map((p) => {
        const isBest = canHighlight && Number(p.minBudget) === lowestMinBudget;
        return `
          <td class="p-3">
            <span class="fw-semibold">${UI.escapeHtml(formatBudget(p))}</span>
            ${isBest ? '<div><span class="badge bg-success-subtle text-success-emphasis border border-success-subtle mt-1">Most Budget-Friendly</span></div>' : ""}
          </td>
        `;
      })
      .join("");

    const distanceCols = places
      .map((p) => {
        const isBest = canHighlight && Number(p.straightLineDistanceKm) === closestDistance;
        return `
          <td class="p-3">
            <span>${UI.escapeHtml(p.straightLineDistanceKm)} km</span>
            ${isBest ? '<div><span class="badge bg-success-subtle text-success-emphasis border border-success-subtle mt-1">Closest</span></div>' : ""}
          </td>
        `;
      })
      .join("");

    const hoursCols = places
      .map(
        (p) => `
        <td class="p-3">
          <div class="small mb-1">${UI.escapeHtml(p.openingHours)}</div>
          ${p.isOpenNow ? '<span class="badge text-bg-success">Open Now</span>' : '<span class="badge text-bg-danger">Closed</span>'}
        </td>
      `
      )
      .join("");

    const moodCols = places
      .map((p) => {
        const badges = (p.moodTags || [])
          .map((tag) => `<span class="badge rounded-pill text-bg-light border me-1 mb-1">#${UI.escapeHtml(tag)}</span>`)
          .join("");
        return `<td class="p-3">${badges || '<span class="text-muted small">—</span>'}</td>`;
      })
      .join("");

    const amenityCols = places
      .map((p) => {
        const list = (p.amenities || [])
          .map((item) => `<li class="small">✓ ${UI.escapeHtml(item)}</li>`)
          .join("");
        return `<td class="p-3"><ul class="list-unstyled mb-0">${list || '<li class="text-muted small">Standard access</li>'}</ul></td>`;
      })
      .join("");

    const accessCols = places
      .map(
        (p) => `
        <td class="p-3">
          ${p.wheelchairAccessible ? '<span class="text-success fw-semibold small">♿ Yes</span>' : '<span class="text-muted small">Not specified</span>'}
        </td>
      `
      )
      .join("");

    compareContainer.innerHTML = `
      <div class="bg-white border rounded-4 overflow-hidden">
        <div class="table-responsive">
          <table class="table table-bordered align-middle mb-0">
            <thead class="table-light">
              <tr>
                <th scope="col" class="p-3 text-muted small text-uppercase" style="width: 170px;">Criteria</th>
                ${headerCols}
              </tr>
            </thead>
            <tbody>
              <tr>
                <th scope="row" class="p-3 bg-light-subtle small">Rating</th>
                ${ratingCols}
              </tr>
              <tr>
                <th scope="row" class="p-3 bg-light-subtle small">Est. Budget</th>
                ${budgetCols}
              </tr>
              <tr>
                <th scope="row" class="p-3 bg-light-subtle small">Distance</th>
                ${distanceCols}
              </tr>
              <tr>
                <th scope="row" class="p-3 bg-light-subtle small">Timings & Status</th>
                ${hoursCols}
              </tr>
              <tr>
                <th scope="row" class="p-3 bg-light-subtle small">Vibe & Moods</th>
                ${moodCols}
              </tr>
              <tr>
                <th scope="row" class="p-3 bg-light-subtle small">Amenities</th>
                ${amenityCols}
              </tr>
              <tr>
                <th scope="row" class="p-3 bg-light-subtle small">Accessibility</th>
                ${accessCols}
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    `;

    compareContainer.querySelectorAll(".remove-compare-btn").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = Number(btn.getAttribute("data-id"));
        CompareStore.remove(id);
        UI.showToast("Venue removed from comparison.");
        refreshView();
      });
    });
  }

  async function refreshView() {
    const ids = CompareStore.getIds();
    updateCounters(ids.length);
    populateDropdown(ids);

    if (!ids.length) {
      renderComparisonTable([]);
      return;
    }

    try {
      const unordered = await ApiClient.comparePlaces(ids);
      const placeMap = new Map(unordered.map((p) => [p.id, p]));
      const ordered = ids.map((id) => placeMap.get(id)).filter(Boolean);
      renderComparisonTable(ordered);
    } catch (err) {
      UI.renderErrorState(compareContainer, err.message || "Unable to load comparison data.", refreshView);
    }
  }

  if (quickAddForm) {
    quickAddForm.addEventListener("submit", (e) => {
      e.preventDefault();
      const chosenId = Number(addVenueSelect.value);
      if (!chosenId) {
        UI.showToast("Select a venue from the dropdown first.", "warning");
        return;
      }
      const result = CompareStore.toggle(chosenId);
      if (result.limitReached) {
        UI.showToast("Maximum 4 venues can be compared at once.", "warning");
        return;
      }
      UI.showToast("Venue added to comparison table.", "success");
      refreshView();
    });
  }

  if (clearCompareBtn) {
    clearCompareBtn.addEventListener("click", () => {
      CompareStore.clear();
      UI.showToast("Comparison list cleared.");
      refreshView();
    });
  }

  async function init() {
    try {
      allPlaces = await ApiClient.getPlaces();
      await refreshView();
    } catch (err) {
      UI.renderErrorState(compareContainer, err.message || "Could not initialize comparison page.", init);
    }
  }

  init();
})();