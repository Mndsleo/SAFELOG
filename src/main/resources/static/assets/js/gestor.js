document.addEventListener("DOMContentLoaded", function () {
  initGestorAutoResizeTextarea();
  initCollapsibleSectionsGestor();
});

function initGestorAutoResizeTextarea() {
  const textarea = document.getElementById("decisaoGestor");
  if (!textarea) return;

  const resize = function () {
    textarea.style.height = "auto";
    textarea.style.height = textarea.scrollHeight + "px";
  };

  textarea.addEventListener("input", resize);
  resize();
}

function initCollapsibleSectionsGestor() {
  const headers = document.querySelectorAll(".review-section-header");

  headers.forEach(function (header) {
    header.addEventListener("click", function () {
      const content = header.nextElementSibling;
      const icon = header.querySelector(".collapse-icon");

      if (!content || !content.classList.contains("review-section-content")) return;

      const isHidden = content.style.display === "none";
      content.style.display = isHidden ? "block" : "none";

      if (icon) {
        icon.classList.toggle("bi-chevron-down", isHidden);
        icon.classList.toggle("bi-chevron-up", !isHidden);
      }
    });
  });
}

function toggleAllSections(expand) {
  const contents = document.querySelectorAll(".review-section-content");
  const icons = document.querySelectorAll(".collapse-icon");

  contents.forEach(function (content) {
    content.style.display = expand ? "block" : "none";
  });

  icons.forEach(function (icon) {
    icon.classList.toggle("bi-chevron-down", expand);
    icon.classList.toggle("bi-chevron-up", !expand);
  });
}
