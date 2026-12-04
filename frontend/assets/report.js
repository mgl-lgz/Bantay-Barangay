// Opening the native picker inside the original tap also works on phones using local Wi-Fi HTTP.
export function setupReport() {
  const screen = document.getElementById("report-screen");
  if (!screen) return;
  const element = (id) => document.getElementById(id);
  const content = element("resident-content");
  const camera = element("camera-input");
  const library = element("library-input");
  const form = element("report-form");
  const errorBox = element("media-error");
  const instruction = element("report-instruction");
  const categories = element("report-categories");
  const details = element("report-details");
  const photo = element("photo-preview");
  const video = element("video-preview");
  const reportTab = document.querySelector(".report-tab");
  const previousTab = document.querySelector(".resident-nav [aria-current=page]");
  let attachment;
  let previewUrl;
  let sending = false;

  function showReport() {
    content.hidden = true;
    screen.hidden = false;
    previousTab?.removeAttribute("aria-current");
    reportTab.setAttribute("aria-current", "page");
    window.scrollTo(0, 0);
  }
  for (const link of document.querySelectorAll("[data-report]")) {
    link.addEventListener("click", (event) => {
      if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
      event.preventDefault();
      if (screen.hidden) history.pushState({ report: true }, "", link.href);
      showReport();
      if (!attachment) camera.click();
    });
  }
  window.addEventListener("popstate", () => {
    if (location.pathname === "/resident/report") showReport();
    else {
      content.hidden = false;
      screen.hidden = true;
      reportTab.removeAttribute("aria-current");
      previousTab?.setAttribute("aria-current", "page");
    }
  });
  screen
    .querySelectorAll("[data-camera]")
    .forEach((button) => button.addEventListener("click", () => camera.click()));
  screen
    .querySelectorAll("[data-library]")
    .forEach((button) => button.addEventListener("click", () => library.click()));
  function showError(message) {
    errorBox.textContent = message;
    errorBox.hidden = !message;
  }
  function showCategories() {
    details.hidden = true;
    categories.hidden = false;
    instruction.textContent = "Choose the category that best fits what happened.";
    window.scrollTo(0, 0);
  }
  for (const input of [camera, library]) {
    input.addEventListener("change", () => {
      const file = input.files[0];
      input.value = "";
      if (!file) return;
      if (
        !/^(image|video)\//.test(file.type) ||
        file.size === 0 ||
        file.size > Number(screen.dataset.limit)
      ) {
        showError("Choose a photo or video up to 25 MB.");
        return;
      }
      showError("");
      attachment = file;
      if (previewUrl) URL.revokeObjectURL(previewUrl);
      previewUrl = URL.createObjectURL(file);
      const isPhoto = file.type.startsWith("image/");
      photo.hidden = !isPhoto;
      video.hidden = isPhoto;
      photo.removeAttribute("src");
      video.removeAttribute("src");
      (isPhoto ? photo : video).src = previewUrl;
      element("report-start").hidden = true;
      if (details.hidden) showCategories();
    });
  }
  for (const button of categories.querySelectorAll("[data-category]")) {
    button.addEventListener("click", () => {
      form.elements.category.value = button.dataset.category;
      element("report-category-title").textContent = button.dataset.label;
      instruction.textContent = "Describe what happened and where.";
      categories.hidden = true;
      details.hidden = false;
      window.scrollTo(0, 0);
      form.elements.severity.focus({ preventScroll: true });
    });
  }
  element("change-category").addEventListener("click", showCategories);
  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (!attachment || sending) return;
    sending = true;
    const button = form.querySelector("[type=submit]");
    const feedback = element("report-feedback");
    button.disabled = true;
    feedback.textContent = "Sending report…";
    const data = new FormData(form);
    data.set("media", attachment);
    try {
      const response = await fetch(form.action, {
        method: "POST",
        body: data,
        headers: { Accept: "application/json", "X-CSRF-TOKEN": data.get("_csrf") },
      });
      if (response.redirected || response.status === 403)
        throw new Error("Your session expired. Sign in again to submit.");
      if (!response.headers.get("content-type")?.includes("application/json"))
        throw new Error("The report could not be saved. Please try again.");
      const receipt = await response.json();
      if (!response.ok) throw new Error(receipt.message || "Check your report and try again.");
      location.replace("/resident/report-history#report-" + receipt.reportId);
    } catch (error) {
      feedback.textContent = error.message;
      button.disabled = false;
      sending = false;
    }
  });
}
