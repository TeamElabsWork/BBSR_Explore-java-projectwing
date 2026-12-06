(function () {
  if (typeof AuthStore !== "undefined" && AuthStore.isLoggedIn()) {
    window.location.replace("dashboard.html");
    return;
  }

  const navCompareCount = document.getElementById("navCompareCount");
  const showLoginTabBtn = document.getElementById("showLoginTabBtn");
  const showRegisterTabBtn = document.getElementById("showRegisterTabBtn");
  const loginForm = document.getElementById("loginForm");
  const registerForm = document.getElementById("registerForm");
  const authErrorAlert = document.getElementById("authErrorAlert");
  const demoLoginBtn = document.getElementById("demoLoginBtn");

  if (navCompareCount && typeof CompareStore !== "undefined") {
    navCompareCount.textContent = String(CompareStore.getIds().length);
  }

  function showError(message) {
    if (!authErrorAlert) return;
    authErrorAlert.textContent = message;
    authErrorAlert.classList.remove("d-none");
  }

  function clearError() {
    if (!authErrorAlert) return;
    authErrorAlert.textContent = "";
    authErrorAlert.classList.add("d-none");
  }

  function switchMode(mode) {
    clearError();
    const isRegister = mode === "register";

    showLoginTabBtn.classList.toggle("active", !isRegister);
    showLoginTabBtn.setAttribute("aria-selected", String(!isRegister));

    showRegisterTabBtn.classList.toggle("active", isRegister);
    showRegisterTabBtn.setAttribute("aria-selected", String(isRegister));

    loginForm.classList.toggle("d-none", isRegister);
    registerForm.classList.toggle("d-none", !isRegister);
  }

  const params = new URLSearchParams(window.location.search);
  if (params.get("mode") === "register") {
    switchMode("register");
  }

  showLoginTabBtn.addEventListener("click", () => switchMode("login"));
  showRegisterTabBtn.addEventListener("click", () => switchMode("register"));

  loginForm.addEventListener("submit", (e) => {
    e.preventDefault();
    clearError();

    const email = document.getElementById("loginEmail").value;
    const password = document.getElementById("loginPassword").value;

    try {
      const user = AuthStore.login({ email, password });
      UI.showToast(`Welcome back, ${user.name}!`, "success");
      setTimeout(() => {
        window.location.href = "dashboard.html";
      }, 300);
    } catch (err) {
      showError(err.message);
    }
  });

  registerForm.addEventListener("submit", (e) => {
    e.preventDefault();
    clearError();

    const name = document.getElementById("registerName").value;
    const email = document.getElementById("registerEmail").value;
    const password = document.getElementById("registerPassword").value;
    const homeArea = document.getElementById("registerArea").value;

    try {
      const user = AuthStore.register({ name, email, password, homeArea });
      UI.showToast(`Account created! Welcome, ${user.name}.`, "success");
      setTimeout(() => {
        window.location.href = "dashboard.html";
      }, 300);
    } catch (err) {
      showError(err.message);
    }
  });

  demoLoginBtn.addEventListener("click", () => {
    clearError();
    const demoUser = AuthStore.loginAsDemo();
    UI.showToast(`Signed in as ${demoUser.name}.`, "success");
    setTimeout(() => {
      window.location.href = "dashboard.html";
    }, 300);
  });
})();