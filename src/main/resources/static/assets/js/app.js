/**
 * SafeLog - Sistema de Registro de Ocorrências SST
 * JavaScript mínimo para interações básicas
 */

document.addEventListener("DOMContentLoaded", function () {
  initSelectionCards();
  initDateCards();
  initSafetyRuleCards();
  initImpactCheckboxes();
  initCollapsibleSections();
});

/**
 * Inicializa os cards de seleção (tipo de evento, modo de reporte, etc.)
 */
function initSelectionCards() {
  const cardGroups = document.querySelectorAll(".selection-cards");

  cardGroups.forEach(function (group) {
    const cards = group.querySelectorAll(".selection-card");
    const isMultiple = group.dataset.multiple === "true";

    cards.forEach(function (card) {
      card.addEventListener("click", function () {
        if (!isMultiple) {
          cards.forEach(function (c) {
            c.classList.remove("selected");
          });
        }
        card.classList.toggle("selected");
        updateHiddenInput(group);
      });

      card.addEventListener("keydown", function (e) {
        if (e.key === "Enter" || e.key === " ") {
          e.preventDefault();
          card.click();
        }
      });
    });
  });
}

/**
 * Inicializa os cards de seleção de data
 */
function initDateCards() {
  const dateGroups = document.querySelectorAll(".date-selection");

  dateGroups.forEach(function (group) {
    const cards = group.querySelectorAll(".date-card");

    cards.forEach(function (card) {
      card.addEventListener("click", function () {
        cards.forEach(function (c) {
          c.classList.remove("selected");
        });
        card.classList.add("selected");

        const datePicker = group.querySelector(".date-picker-input");
        if (datePicker) {
          if (card.dataset.value === "other") {
            datePicker.style.display = "block";
            const input = datePicker.querySelector("input");
            if (input) input.focus();
          } else {
            datePicker.style.display = "none";
          }
        }
      });

      card.addEventListener("keydown", function (e) {
        if (e.key === "Enter" || e.key === " ") {
          e.preventDefault();
          card.click();
        }
      });
    });
  });
}

/**
 * Inicializa os cards de regras de segurança
 * Regra correta:
 * - checkbox é a fonte da verdade
 * - classe visual depende do checked
 * - sem toggle duplo manual
 */
function initSafetyRuleCards() {
  const cards = document.querySelectorAll(".safety-rule-card");

  cards.forEach(function (card) {
    const checkbox = card.querySelector('input[type="checkbox"]');
    if (!checkbox) return;

    syncSafetyRuleCard(card, checkbox);

    checkbox.addEventListener("change", function () {
      syncSafetyRuleCard(card, checkbox);
    });

    card.addEventListener("keydown", function (e) {
      if (e.key === "Enter" || e.key === " ") {
        e.preventDefault();
        checkbox.click();
      }
    });
  });
}

function syncSafetyRuleCard(card, checkbox) {
  card.classList.toggle("selected", checkbox.checked);
}

/**
 * Inicializa checkboxes de impacto
 */
function initImpactCheckboxes() {
  const impactCheckboxes = document.querySelectorAll(
    '.impact-checkbox input[type="checkbox"]'
  );

  impactCheckboxes.forEach(function (checkbox) {
    checkbox.addEventListener("change", function () {
      if (checkbox.value === "dano-patrimonial") {
        const danoPropSection = document.querySelector(
          ".dano-patrimonial-section"
        );
        if (danoPropSection) {
          danoPropSection.style.display = checkbox.checked ? "block" : "none";
        }

        const stepperItem = document.querySelector(
          '.stepper-item[data-step="dano-patrimonial"]'
        );
        if (stepperItem) {
          stepperItem.style.display = checkbox.checked ? "block" : "none";
        }
      }
    });
  });
}

/**
 * Inicializa seções colapsáveis na página de revisão
 */
function initCollapsibleSections() {
  const sectionHeaders = document.querySelectorAll(".review-section-header");

  sectionHeaders.forEach(function (header) {
    header.addEventListener("click", function () {
      const content = header.nextElementSibling;
      const icon = header.querySelector(".collapse-icon");

      if (content && content.classList.contains("review-section-content")) {
        const isHidden = content.style.display === "none";
        content.style.display = isHidden ? "block" : "none";

        if (icon) {
          icon.classList.toggle("bi-chevron-down", isHidden);
          icon.classList.toggle("bi-chevron-up", !isHidden);
        }
      }
    });
  });
}

/**
 * Atualiza input hidden com valores selecionados
 */
function updateHiddenInput(group) {
  const hiddenInput = group.querySelector('input[type="hidden"]');
  if (!hiddenInput) return;

  const selectedCards = group.querySelectorAll(".selection-card.selected");
  const values = Array.from(selectedCards).map(function (card) {
    return card.dataset.value;
  });

  hiddenInput.value = values.join(",");
}

/**
 * Função para limpar input
 */
function clearInput(inputId) {
  const input = document.getElementById(inputId);
  if (input) {
    input.value = "";
    input.focus();
  }
}

/**
 * Função para imprimir a página
 */
function printPage() {
  window.print();
}

/**
 * Função para expandir/colapsar todas as seções
 */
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
