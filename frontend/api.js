(function () {
  "use strict";

  const authStorageKey = "ouvidoria-campus-admin-auth";
  const apiMeta = document.querySelector('meta[name="api-base-url"]');
  const apiBaseUrl = (apiMeta && apiMeta.content.trim()) || "http://localhost:8080";

  async function request(path, options) {
    const requestOptions = options || {};
    const headers = { Accept: "application/json" };
    const authorization = requestOptions.authorization || sessionStorage.getItem(authStorageKey);

    if (requestOptions.body) {
      headers["Content-Type"] = "application/json";
    }
    if (authorization) {
      headers.Authorization = authorization;
    }

    const response = await fetch(apiBaseUrl.replace(/\/+$/, "") + path, {
      method: requestOptions.method || "GET",
      headers: headers,
      body: requestOptions.body
    });

    if (response.status === 401) {
      sessionStorage.removeItem(authStorageKey);
      throw new Error("Usuário ou senha inválidos. Confira as credenciais configuradas no backend.");
    }
    if (response.status === 404) {
      throw new Error(path === "/api/chamados/consulta"
        ? "Protocolo não encontrado ou código de acesso incorreto."
        : "O relato solicitado não foi encontrado.");
    }
    if (!response.ok) {
      throw new Error("O backend retornou um erro (" + response.status + "). Tente novamente.");
    }

    if (response.status === 204) {
      return null;
    }
    return response.json();
  }

  function displayStatus(status) {
    return String(status || "").toLowerCase().replace(/_/g, " ");
  }

  function mapReport(report) {
    return Object.assign({}, report, {
      status: displayStatus(report.status),
      type: report.type || "Sem classificação",
      priority: report.priority || "Não definida",
      suggestedType: report.suggestedType || "",
      suggestedPriority: report.suggestedPriority || "",
      reviewedType: report.reviewedType || "",
      reviewedPriority: report.reviewedPriority || "",
      response: report.teamResponse || ""
    });
  }

  function basicAuthorization(username, password) {
    const bytes = new TextEncoder().encode(String(username).trim() + ":" + String(password));
    let binary = "";
    bytes.forEach(function (byte) {
      binary += String.fromCharCode(byte);
    });
    return "Basic " + btoa(binary);
  }

  async function createReport(input) {
    return request("/api/chamados", {
      method: "POST",
      body: JSON.stringify(input)
    });
  }

  function requestCode(protocol) {
    const normalizedProtocol = String(protocol || "").trim();
    if (!normalizedProtocol) {
      throw new Error("Informe o protocolo do relato.");
    }
    return { protocol: normalizedProtocol };
  }

  async function verifyCode(protocol, code) {
    const report = await request("/api/chamados/consulta", {
      method: "POST",
      body: JSON.stringify({
        protocol: String(protocol).trim(),
        accessCode: String(code).trim()
      })
    });
    return mapReport(report);
  }

  async function getQueue() {
    const reports = await request("/api/admin/chamados");
    return reports.map(mapReport);
  }

  async function updateReport(id, updates) {
    const status = String(updates.status).toUpperCase().replace(/ /g, "_");
    const report = await request("/api/admin/chamados/" + encodeURIComponent(id), {
      method: "PATCH",
      body: JSON.stringify({
        status: status,
        type: updates.type,
        priority: updates.priority,
        humanReviewConfirmed: updates.humanReviewConfirmed,
        teamResponse: updates.response
      })
    });
    return mapReport(report);
  }

  async function login(username, password) {
    const authorization = basicAuthorization(username, password);
    await request("/api/admin/chamados", { authorization: authorization });
    sessionStorage.setItem(authStorageKey, authorization);
  }

  function isAuthenticated() {
    return sessionStorage.getItem(authStorageKey) !== null;
  }

  function logout() {
    sessionStorage.removeItem(authStorageKey);
  }

  window.ComplaintDemoApi = Object.freeze({
    createReport: createReport,
    requestCode: requestCode,
    verifyCode: verifyCode,
    getQueue: getQueue,
    updateReport: updateReport,
    login: login,
    isAuthenticated: isAuthenticated,
    logout: logout
  });
}());
