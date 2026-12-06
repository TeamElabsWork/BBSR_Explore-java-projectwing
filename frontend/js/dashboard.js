(function () {
  const FAVORITES_KEY = "bbsr_favorites";

  if (typeof AuthStore === "undefined" || !AuthStore.isLoggedIn()) {
    window.location.replace("auth.html");
    return;
  }

  let currentUser = AuthStore.getCurrentUser();

  const navCompareCount = document.getElementById("navCompareCount");
  const navUserEmail = document.getElementById("navUserEmail");
  const logoutBtn = document.getElementById("logoutBtn");

  const welcomeHeading = document.getElementById("welcomeHeading");
  const memberMetaText = document.getElementById("memberMetaText");
  const statSavedCount = document.getElementById("statSavedCount");
  const statCompareCount = document.getElementById("statCompareCount");

  const profileForm = document.getElementById("profileForm");
  const profileName = document.getElementById("profileName");
  const profileEmail = document.getElementById("profileEmail");
  const profileArea = document.getElementById("profileArea");

  const preferencesForm = document.getElementById("preferencesForm");
  const prefBudget = document.getElementById("prefBudget");
  const prefMood = document.getElementById("prefMood");
  const prefDistance = document.getElementById("prefDistance");

  const savedVenuesList = document.getElementById("savedVenuesList");

  function getFavoriteIds() {
    try {
      const raw = JSON.parse(localStorage.getItem(FAVORITES_KEY) || "[]");
      return Array.isArray(raw) ? raw.map(Number) : [];
    } catch {
      return [];
    }
  }

  function removeFavoriteId(id) {
    const updated = getFavoriteIds().filter((item) => item !== Number(id));
    localStorage.setItem(FAVORITES_KEY, JSON.stringify(updated));
    return updated;
  }

  function formatBudget(place) {
    if (place.minBudget === 0 && place.maxBudget === 0) return "Free Entry";
    if (place.minBudget === 0) return `Free – ₹${place.maxBudget}`;
    return `₹${place.minBudget} – ₹${place.maxBudget}`;
  }

  function populateUserHeaderAndForms() {
    currentUser = AuthStore.getCurrentUser();
    if (!currentUser) return;

    const firstName = currentUser.name.split(" ")[0] || currentUser.name;
    welcomeHeading.textContent = `Welcome back, ${firstName}!`;
    memberMetaText.textContent = `Starting Hub: ${currentUser.homeArea} • Member since ${currentUser.joinedAt}`;
    if (navUserEmail) navUserEmail.textContent = currentUser.email;

    profileName.value = currentUser.name;
    profileEmail.value = currentUser.email;
    profileArea.value = currentUser.homeArea || "Patia / KIIT Square";

    const prefs = currentUser.preferences || {};
    prefBudget.value = prefs.maxBudget || "";
    prefMood.value = prefs.preferredMood || "";
    prefDistance.value = prefs.maxDistance || "";

    const compareCount = typeof CompareStore !== "undefined" ? CompareStore.getIds().length : 0;
    if (navCompareCount) navCompareCount.textContent = String(compareCount);
    if (statCompareCount) statCompareCount.textContent = String(compareCount);
  }

  async function renderSavedVenues() {
    const favIds = getFavoriteIds();
    if (statSavedCount) statSavedCount.textContent = String(favIds.length);

    if (!favIds.length) {
      savedVenuesList.innerHTML = `
        <div class="border rounded-3 p-4 text-center text-muted">
          <p class="mb-2 fw-semibold">No saved venues yet</p>
          <p class="small mb-3">Tap the heart icon on any Bhubaneswar café, temple, or park to bookmark it here.</p>
          <a href="index.html" class="btn btn-bbsr btn-sm">Discover Venues</a>
        </div>
      `;
      return;
    }

    try {
      const allPlaces = await ApiClient.getPlaces();
      const favSet = new Set(favIds);
      const savedPlaces = allPlaces.filter((p) => favSet.has(p.id));

      savedVenuesList.innerHTML = savedPlaces
        .map(
          (place) => `
          <div class="border rounded-3 p-3 d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
              <div class="d-flex align-items-center gap-2 mb-1">
                <span class="badge text-bg-secondary">${UI.escapeHtml(place.category)}</span>
                <span class="small text-muted">★ ${UI.escapeHtml(place.rating)}</span>
              </div>
              <h3 class="h6 fw-bold mb-1">
                <a href="place.html?id=${place.id}" class="text-decoration-none text-dark">
                  ${UI.escapeHtml(place.name)}
                </a>
              </h3>
              <div class="small text-muted">
                📍 ${UI.escapeHtml(place.area)} • ${UI.escapeHtml(formatBudget(place))} • ~${UI.escapeHtml(place.straightLineDistanceKm)} km
              </div>
            </div>
            <div class="d-flex gap-2">
              <a href="place.html?id=${place.id}" class="btn btn-outline-dark btn-sm">Details</a>
              <button
                type="button"
                class="btn btn-outline-danger btn-sm remove-saved-btn"
                data-id="${place.id}"
                aria-label="Remove ${UI.escapeHtml(place.name)} from saved list"
              >
                Remove
              </button>
            </div>
          </div>
        `
        )
        .join("");

      savedVenuesList.querySelectorAll(".remove-saved-btn").forEach((btn) => {
        btn.addEventListener("click", () => {
          const id = Number(btn.getAttribute("data-id"));
          removeFavoriteId(id);
          UI.showToast("Removed from saved venues.");
          renderSavedVenues();
        });
      });
    } catch (err) {
      UI.renderErrorState(savedVenuesList, err.message || "Could not load saved venues.", renderSavedVenues);
    }
  }

  profileForm.addEventListener("submit", (e) => {
    e.preventDefault();
    try {
      AuthStore.updateProfile({
        name: profileName.value,
        homeArea: profileArea.value
      });
      populateUserHeaderAndForms();
      UI.showToast("Profile updated successfully.", "success");
    } catch (err) {
      UI.showToast(err.message, "warning");
    }
  });

  preferencesForm.addEventListener("submit", (e) => {
    e.preventDefault();
    try {
      AuthStore.updatePreferences({
        maxBudget: prefBudget.value,
        preferredMood: prefMood.value,
        maxDistance: prefDistance.value
      });
      UI.showToast("Default outing preferences saved!", "success");
    } catch (err) {
      UI.showToast(err.message, "warning");
    }
  });

  logoutBtn.addEventListener("click", () => {
    AuthStore.logout();
    window.location.href = "index.html";
  });

  populateUserHeaderAndForms();
  renderSavedVenues();
})();