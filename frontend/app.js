(function () {
  "use strict";

  const api = window.ComplaintDemoApi;
  const categories = [
    "Equipamento de sala",
    "Elétrico",
    "Limpeza",
    "Acessibilidade",
    "Hidráulica",
    "Sem classificação"
  ];
  const priorities = ["Alta", "Média", "Baixa", "Não definida"];
  const statuses = ["recebido", "em andamento", "resolvido"];
  const statusLabels = {
    recebido: "Recebido",
    "em andamento": "Em andamento",
    resolvido: "Resolvido"
  };

  function initTheme() {
    const storageKey = "ouvidoria-campus-theme";
    const savedTheme = localStorage.getItem(storageKey);
    const preferredTheme = window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
    const theme = savedTheme === "dark" || savedTheme === "light" ? savedTheme : preferredTheme;

    function applyTheme(nextTheme) {
      document.documentElement.dataset.theme = nextTheme;
      const metaTheme = document.querySelector('meta[name="theme-color"]');
      if (metaTheme) {
        metaTheme.content = nextTheme === "dark" ? "#0b171f" : "#f3f7fa";
      }
      const toggle = document.querySelector("[data-theme-toggle]");
      if (toggle) {
        const isDark = nextTheme === "dark";
        toggle.textContent = isDark ? "☀" : "☾";
        toggle.setAttribute("aria-label", isDark ? "Ativar modo claro" : "Ativar modo escuro");
        toggle.setAttribute("title", isDark ? "Ativar modo claro" : "Ativar modo escuro");
        toggle.setAttribute("aria-pressed", String(isDark));
      }
    }

    applyTheme(theme);

    const nav = document.querySelector(".header-nav");
    if (!nav || nav.querySelector("[data-theme-toggle]")) {
      return;
    }

    const toggle = document.createElement("button");
    toggle.type = "button";
    toggle.className = "theme-toggle";
    toggle.dataset.themeToggle = "";
    nav.appendChild(toggle);

    toggle.addEventListener("click", function () {
      const nextTheme = document.documentElement.dataset.theme === "dark" ? "light" : "dark";
      localStorage.setItem(storageKey, nextTheme);
      applyTheme(nextTheme);
    });

    applyTheme(document.documentElement.dataset.theme);
  }

  function escapeHtml(value) {
    return String(value == null ? "" : value).replace(/[&<>"']/g, function (character) {
      return {
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
      }[character];
    });
  }

  function setFeedback(element, message, kind) {
    element.className = "feedback " + (kind || "info");
    element.textContent = message;
    element.hidden = false;
  }

  function formatDate(value) {
    return new Intl.DateTimeFormat("pt-BR", {
      dateStyle: "medium",
      timeStyle: "short"
    }).format(new Date(value));
  }

  function statusClass(status) {
    return status.replace(/\s+/g, "-");
  }

  function initReportForm() {
    const form = document.getElementById("report-form");
    if (!form) {
      return;
    }

    const result = document.getElementById("report-result");
    form.addEventListener("submit", async function (event) {
      event.preventDefault();
      if (!form.reportValidity()) {
        return;
      }

      const data = new FormData(form);
      try {
        const report = await api.createReport({
          title: data.get("title"),
          description: data.get("description"),
          location: data.get("location"),
          email: data.get("email")
        });
        result.innerHTML =
          '<div class="success-heading"><span class="success-icon" aria-hidden="true">✓</span><div><p class="step-label">RELATO REGISTRADO</p><h3>Seu protocolo está pronto</h3></div></div>' +
          '<p>Guarde o protocolo e o código individual. O código é exibido somente agora e não é enviado por e-mail.</p>' +
          '<p class="field-hint">Protocolo</p>' +
          '<p class="protocol-value">' + escapeHtml(report.protocol) + '</p>' +
          '<p class="field-hint">Código de acesso individual</p>' +
          '<p class="protocol-value">' + escapeHtml(report.accessCode) + '</p>' +
          '<a class="button-link" href="consulta.html?protocolo=' + encodeURIComponent(report.protocol) + '">Acompanhar relato</a>';
        result.className = "feedback success report-success";
        result.hidden = false;
        form.reset();
      } catch (error) {
        setFeedback(result, error.message || "Não foi possível registrar o relato.", "error");
      }
    });
  }

  function renderTracking(report, target) {
    const response = report.response
      ? '<div class="response-box"><strong>Resposta da equipe</strong><p>' + escapeHtml(report.response) + '</p></div>'
      : '<p class="field-hint">Ainda não há uma resposta registrada para este relato.</p>';
    target.innerHTML =
      '<div class="tracking-heading"><div><p class="step-label">ACOMPANHAMENTO DO RELATO</p><h3>Protocolo ' + escapeHtml(report.protocol) + '</h3></div>' +
      '<span class="status-badge ' + escapeHtml(statusClass(report.status)) + '">' + escapeHtml(statusLabels[report.status] || report.status) + '</span></div>' +
      '<div class="tracking-meta"><span><strong>Recebido:</strong> ' + escapeHtml(formatDate(report.createdAt)) + '</span><span><strong>Atualizado:</strong> ' + escapeHtml(formatDate(report.updatedAt)) + '</span></div>' +
      response;
    target.hidden = false;
  }

  function initTracking() {
    const protocolForm = document.getElementById("protocol-form");
    if (!protocolForm) {
      return;
    }

    const protocolInput = document.getElementById("protocol");
    const protocolResult = document.getElementById("protocol-result");
    const codeForm = document.getElementById("code-form");
    const trackingResult = document.getElementById("tracking-result");

    const queryProtocol = new URLSearchParams(window.location.search).get("protocolo");
    if (queryProtocol) {
      protocolInput.value = queryProtocol;
    }

    protocolForm.addEventListener("submit", function (event) {
      event.preventDefault();
      if (!protocolForm.reportValidity()) {
        return;
      }

      try {
        const result = api.requestCode(protocolInput.value);
        protocolForm.dataset.protocol = result.protocol;
        setFeedback(
          protocolResult,
          "Informe o código individual exibido quando o relato foi registrado. Ele não é enviado por e-mail.",
          "info"
        );
        codeForm.hidden = false;
        trackingResult.hidden = true;
        document.getElementById("verification-code").focus();
      } catch (error) {
        codeForm.hidden = true;
        setFeedback(protocolResult, error.message || "Não foi possível localizar o protocolo.", "error");
      }
    });

    codeForm.addEventListener("submit", async function (event) {
      event.preventDefault();
      if (!codeForm.reportValidity()) {
        return;
      }

      try {
        const report = await api.verifyCode(protocolForm.dataset.protocol, new FormData(codeForm).get("code"));
        renderTracking(report, trackingResult);
      } catch (error) {
        setFeedback(protocolResult, error.message || "Não foi possível consultar o relato.", "error");
      }
    });
  }

  function optionList(values, selected) {
    return values.map(function (value) {
      return '<option value="' + escapeHtml(value) + '"' + (value === selected ? " selected" : "") + ">" + escapeHtml(value) + "</option>";
    }).join("");
  }

  function reviewOptionList(values, selected, placeholder) {
    const placeholderOption = '<option value="" disabled' + (selected ? "" : " selected") + '>' + placeholder + "</option>";
    return placeholderOption + optionList(values, selected);
  }

  function renderQueueCard(report) {
    const hasSuggestion = report.suggestedType && report.suggestedPriority;
    const suggestionNote = hasSuggestion
      ? "Sugestão da IA: " + escapeHtml(report.suggestedType) + " · " +
        escapeHtml(report.suggestedPriority) + ". Revise, confirme ou altere antes de salvar."
      : "A IA não forneceu sugestão. A equipe deve escolher tipo e prioridade manualmente.";
    const confirmationLabel = hasSuggestion
      ? "Revisei e confirmo ou ajustei as sugestões de tipo e prioridade."
      : "Revisei e confirmo o tipo e a prioridade.";
    const selectedType = report.reviewedType || report.suggestedType;
    const selectedPriority = report.reviewedPriority || report.suggestedPriority;
    return '<article class="ticket-card">' +
      '<div class="ticket-topline"><span class="ticket-protocol">' + escapeHtml(report.protocol) + '</span><span class="status-badge ' + escapeHtml(statusClass(report.status)) + '">' + escapeHtml(statusLabels[report.status] || report.status) + '</span></div>' +
      '<div class="ticket-title-row"><div><h3>' + escapeHtml(report.title) + '</h3><p class="ticket-location">' + escapeHtml(report.location) + ' · ' + escapeHtml(formatDate(report.createdAt)) + '</p></div></div>' +
      '<p class="ticket-description">' + escapeHtml(report.description) + '</p>' +
      '<p class="suggestion-note">' + suggestionNote + '</p>' +
      '<form class="ticket-review" data-review-form data-id="' + escapeHtml(report.id) + '">' +
      '<div class="field"><label for="status-' + escapeHtml(report.id) + '">Status</label><select id="status-' + escapeHtml(report.id) + '" name="status">' + optionList(statuses, report.status) + '</select></div>' +
      '<div class="field"><label for="type-' + escapeHtml(report.id) + '">Tipo revisado</label><select id="type-' + escapeHtml(report.id) + '" name="type" required>' + reviewOptionList(categories, selectedType, "Escolha o tipo") + '</select></div>' +
      '<div class="field"><label for="priority-' + escapeHtml(report.id) + '">Prioridade revisada</label><select id="priority-' + escapeHtml(report.id) + '" name="priority" required>' + reviewOptionList(priorities, selectedPriority, "Escolha a prioridade") + '</select></div>' +
      '<div class="field review-confirmation"><label for="review-confirmed-' + escapeHtml(report.id) + '"><input id="review-confirmed-' + escapeHtml(report.id) + '" type="checkbox" name="humanReviewConfirmed" required> ' + confirmationLabel + '</label></div>' +
      '<div class="field response-field"><label for="response-' + escapeHtml(report.id) + '">Resposta curta</label><textarea id="response-' + escapeHtml(report.id) + '" name="response" rows="2" maxlength="240" placeholder="Ex.: Manutenção agendada para avaliação.">' + escapeHtml(report.response) + '</textarea></div>' +
      '<div class="ticket-actions"><span class="field-hint">Sem dados de e-mail do reclamante.</span><button type="submit">Salvar revisão</button></div>' +
      '<p class="save-feedback" data-save-feedback aria-live="polite" hidden></p>' +
      '</form></article>';
  }

  async function initQueue() {
    const list = document.getElementById("queue-list");
    if (!list) {
      return;
    }
    if (!api.isAuthenticated()) {
      window.location.replace("equipe-login.html");
      return;
    }

    const filterForm = document.getElementById("filter-form");
    const visibleCount = document.getElementById("visible-count");
    const logoutButton = document.getElementById("logout-button");
    let reports;

    logoutButton.addEventListener("click", function () {
      api.logout();
      window.location.replace("equipe-login.html");
    });

    function render() {
      const status = filterForm.elements.status.value;
      const type = filterForm.elements.type.value;
      const priority = filterForm.elements.priority.value;
      const visible = reports.filter(function (report) {
        return (!status || report.status === status) &&
          (!type || report.type === type) &&
          (!priority || report.priority === priority);
      });

      visibleCount.textContent = "(" + visible.length + ")";
      list.innerHTML = visible.length
        ? visible.map(renderQueueCard).join("")
        : '<div class="empty-state"><strong>Nenhum relato encontrado</strong><p>Altere ou limpe os filtros para ver outros relatos.</p></div>';
    }

    try {
      reports = await api.getQueue();
      document.getElementById("total-count").textContent = reports.length;
      document.getElementById("received-count").textContent = reports.filter(function (item) { return item.status === "recebido"; }).length;
      document.getElementById("progress-count").textContent = reports.filter(function (item) { return item.status === "em andamento"; }).length;
      document.getElementById("resolved-count").textContent = reports.filter(function (item) { return item.status === "resolvido"; }).length;
      render();
    } catch (error) {
      setFeedback(list, error.message || "Não foi possível carregar os relatos.", "error");
    }

    filterForm.addEventListener("change", render);
    filterForm.addEventListener("reset", function () {
      window.setTimeout(render, 0);
    });

    list.addEventListener("submit", async function (event) {
      const form = event.target.closest("[data-review-form]");
      if (!form) {
        return;
      }
      event.preventDefault();

      const data = new FormData(form);
      const feedback = form.querySelector("[data-save-feedback]");
      try {
        await api.updateReport(form.dataset.id, {
          status: data.get("status"),
          type: data.get("type"),
          priority: data.get("priority"),
          humanReviewConfirmed: data.get("humanReviewConfirmed") === "on",
          response: data.get("response")
        });
        reports = await api.getQueue();
        document.getElementById("received-count").textContent = reports.filter(function (item) { return item.status === "recebido"; }).length;
        document.getElementById("progress-count").textContent = reports.filter(function (item) { return item.status === "em andamento"; }).length;
        document.getElementById("resolved-count").textContent = reports.filter(function (item) { return item.status === "resolvido"; }).length;
        render();
        const updated = list.querySelector('[data-id="' + CSS.escape(form.dataset.id) + '"] [data-save-feedback]');
        if (updated) {
          setFeedback(updated, "Revisão salva no backend.", "success");
        }
      } catch (error) {
        setFeedback(feedback, error.message || "Não foi possível salvar a revisão.", "error");
      }
    });
  }

  function initTeamLogin() {
    const form = document.getElementById("team-login-form");
    if (!form) {
      return;
    }

    if (api.isAuthenticated()) {
      window.location.replace("fila.html");
      return;
    }

    const result = document.getElementById("login-result");
    form.addEventListener("submit", async function (event) {
      event.preventDefault();
      if (!form.reportValidity()) {
        return;
      }

      const data = new FormData(form);
      try {
        await api.login(data.get("username"), data.get("password"));
        window.location.replace("fila.html");
      } catch (error) {
        setFeedback(result, error.message || "Não foi possível iniciar a sessão demonstrativa.", "error");
      }
    });
  }

  function initializeApp() {
    initTheme();
    initReportForm();
    initTracking();
    initTeamLogin();
    initQueue();
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", initializeApp);
  } else {
    initializeApp();
  }
}());
