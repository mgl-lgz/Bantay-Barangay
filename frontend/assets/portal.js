import { createHotlineItem } from "./emergency/hotline.js";
import { setupReport } from "./report.js";

const byId = (id) => document.getElementById(id);

for (const button of document.querySelectorAll("[data-open]")) {
  button.addEventListener("click", () => byId(button.dataset.open).showModal());
}
for (const button of document.querySelectorAll("[data-close]")) {
  button.addEventListener("click", () => button.closest("dialog").close());
}

function setupReportPhotos() {
  const viewer = byId("report-photo-viewer");
  if (!viewer) return;
  const fullPhoto = viewer.querySelector("img");
  let opener;
  function showDownload(button) {
    button.hidden = true;
    button.nextElementSibling.hidden = false;
  }
  for (const button of document.querySelectorAll(".photo-thumbnail")) {
    const thumbnail = button.querySelector("img");
    thumbnail.addEventListener("error", () => showDownload(button));
    if (thumbnail.complete && thumbnail.naturalWidth === 0) showDownload(button);
    button.addEventListener("click", () => {
      opener = button;
      byId("report-photo-title").textContent = "Report #" + button.dataset.reportNumber + " photo";
      fullPhoto.src = thumbnail.src;
      viewer.showModal();
    });
  }
  fullPhoto.addEventListener("error", () => {
    if (viewer.open) {
      showDownload(opener);
      viewer.close();
    }
  });
  viewer.addEventListener("close", () => {
    fullPhoto.removeAttribute("src");
    const returnTarget = opener.hidden ? opener.nextElementSibling.querySelector("a") : opener;
    returnTarget.focus({ preventScroll: true });
  });
}
setupReportPhotos();

for (const button of document.querySelectorAll("[data-email]")) {
  button.addEventListener("click", () => {
    byId("username").value = button.dataset.email;
    byId("password").value = button.dataset.password;
    button.closest("dialog").close();
    document.querySelector(".signin-form button").focus();
  });
}
document.querySelector("[data-go-back]")?.addEventListener("click", () => {
  if (document.referrer.startsWith(location.origin + "/")) history.back();
  else location.assign("/");
});

for (const placeholder of document.querySelectorAll("#hotlines [data-office]")) {
  placeholder.replaceWith(
    createHotlineItem({
      officeName: placeholder.dataset.office,
      phoneNumber: placeholder.dataset.number,
    }),
  );
}
for (const button of document.querySelectorAll("[data-slide]")) {
  button.addEventListener("click", () => {
    const notices = byId("notices");
    const step = notices.querySelector("article").getBoundingClientRect().width + 12;
    notices.scrollBy({ left: Number(button.dataset.slide) * step, behavior: "smooth" });
  });
}

function setupSearch() {
  const input = byId("home-search");
  if (!input) return;
  const results = byId("home-results");
  const items = [...results.querySelectorAll("a, button")];
  const publications = byId("published-results");
  let timer;
  let activeSearch;
  function filter() {
    const query = input.value.trim().toLocaleLowerCase();
    clearTimeout(timer);
    activeSearch?.abort();
    publications.replaceChildren();
    results.hidden = !query;
    for (const item of items) item.hidden = !item.textContent.toLocaleLowerCase().includes(query);
    byId("no-results").hidden = true;
    if (!query) return;
    const search = new AbortController();
    activeSearch = search;
    timer = setTimeout(async () => {
      try {
        const response = await fetch("/resident/search?q=" + encodeURIComponent(query), {
          signal: search.signal,
        });
        if (!response.ok) throw new Error();
        const matches = await response.json();
        if (search.signal.aborted) return;
        for (const match of matches) {
          const link = document.createElement("a");
          link.href = match.path;
          link.textContent = match.section + " · " + match.title;
          publications.append(link);
        }
        byId("no-results").textContent = "No matches found.";
      } catch {
        if (search.signal.aborted) return;
        byId("no-results").textContent = "Published records could not be searched. Try again.";
      }
      byId("no-results").hidden =
        publications.childElementCount > 0 || items.some((item) => !item.hidden);
    }, 180);
  }
  input.addEventListener("input", filter);
  input.addEventListener("focus", filter);
  input.addEventListener("keydown", (event) => {
    if (event.key === "Escape") results.hidden = true;
    if (event.key === "ArrowDown")
      results.querySelector("a:not([hidden]), button:not([hidden])")?.focus();
  });
  document.addEventListener("click", (event) => {
    if (!event.target.closest(".home-search")) results.hidden = true;
  });
}

function useFieldset(fields, visible) {
  fields.hidden = !visible;
  fields.disabled = !visible;
}

function setupRequests() {
  const dialog = byId("request-form");
  if (!dialog) return;
  const form = dialog.querySelector("form");
  const fields = form.elements;
  const categories = [...document.querySelectorAll("[data-service]")];
  function updateOther() {
    const needed = fields.category.value === "DOCUMENT" && fields.document.value === "OTHER";
    byId("other-document").hidden = !needed;
    fields.other.disabled = !needed;
    fields.other.required = needed;
  }
  function open(button) {
    form.reset();
    const isDocument = button.dataset.service === "DOCUMENT";
    fields.category.value = button.dataset.service;
    byId("service-title").textContent = button.querySelector("strong").textContent;
    useFieldset(byId("document-fields"), isDocument);
    updateOther();
    const available = fields.slot.querySelector("optgroup option:not(:disabled)") !== null;
    byId("no-slots").hidden = !isDocument || available;
    form.querySelector("[type=submit]").disabled = isDocument && !available;
    dialog.showModal();
  }
  fields.document.addEventListener("change", updateOther);
  categories.forEach((button) => button.addEventListener("click", () => open(button)));
  const requested = new URLSearchParams(location.search).get("category");
  const match = categories.find((button) => button.dataset.service === requested);
  if (match) open(match);
}

const kind = byId("record-kind");
kind?.addEventListener("change", () => {
  useFieldset(byId("project-fields"), kind.value === "PROJECT");
  useFieldset(byId("money-fields"), kind.value !== "PROJECT");
});
setupSearch();
setupRequests();
setupReport();

const linkedRecord = document.getElementById(location.hash.slice(1));
if (linkedRecord) {
  const detail = linkedRecord.closest("details") || linkedRecord.querySelector("details");
  if (detail) detail.open = true;
  linkedRecord.scrollIntoView({ block: "center" });
}
