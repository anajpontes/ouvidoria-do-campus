const API_URL = "http://localhost:8080/api/chamados";
const form = document.querySelector("#report-form");
const submitButton = form.querySelector('button[type="submit"]');
const feedback = document.querySelector("#form-feedback");

function showFeedback(message, state) {
  feedback.textContent = message;
  feedback.dataset.state = state;
  feedback.hidden = false;
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  feedback.hidden = true;
  submitButton.disabled = true;
  submitButton.textContent = "Enviando...";

  const formData = new FormData(form);
  const payload = {
    title: formData.get("title").trim(),
    description: formData.get("description").trim(),
    location: formData.get("location").trim(),
    email: formData.get("email").trim(),
  };

  try {
    let response;
    try {
      response = await fetch(API_URL, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
    } catch {
      showFeedback(
        "Não foi possível conectar à API. Verifique se o backend está em execução e tente novamente.",
        "error",
      );
      return;
    }

    let result;
    try {
      result = await response.json();
    } catch {
      showFeedback("O servidor retornou uma resposta inválida. Tente novamente.", "error");
      return;
    }

    if (!response.ok) {
      const message =
        response.status < 500 && typeof result.detail === "string"
          ? result.detail
          : response.status < 500
            ? "Confira os dados informados e tente novamente."
            : "Não foi possível registrar o relato agora. Tente novamente mais tarde.";
      showFeedback(message, "error");
      return;
    }

    if (typeof result.protocol !== "string" || result.protocol.length === 0) {
      showFeedback("O relato foi enviado, mas o servidor não retornou o protocolo.", "error");
      return;
    }

    showFeedback(`Relato registrado. Guarde seu protocolo: ${result.protocol}`, "success");
    form.reset();
  } finally {
    submitButton.disabled = false;
    submitButton.textContent = "Enviar relato";
  }
});
