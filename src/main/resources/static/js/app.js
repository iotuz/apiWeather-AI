const askBtn = document.getElementById("askBtn");
const logoutBtn = document.getElementById("logoutBtn");
const cityInput = document.getElementById("city");
const questionInput = document.getElementById("question");
const weatherEl = document.getElementById("weather");
const answerEl = document.getElementById("answer");

async function askAssistant() {
    const city = cityInput.value.trim();
    const question = questionInput.value.trim();

    if (!city || !question) {
        answerEl.textContent = "Please provide both city and question.";
        return;
    }

    askBtn.disabled = true;
    askBtn.textContent = "Thinking...";
    answerEl.textContent = "Loading response...";

    try {
        const response = await fetch("/api/assistant/ask", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ city, question })
        });

        if (!response.ok) {
            const text = await response.text();
            throw new Error(text || "Request failed");
        }

        const data = await response.json();
        weatherEl.textContent = data.weatherSummary || "No weather summary received.";
        answerEl.textContent = data.answer || "No answer received.";
    } catch (error) {
        answerEl.textContent = "Error: " + (error.message || "Unknown error");
    } finally {
        askBtn.disabled = false;
        askBtn.textContent = "Ask Assistant";
    }
}

async function logout() {
    await fetch("/logout", {
        method: "POST"
    });
    window.location.href = "/login.html?logout";
}

askBtn.addEventListener("click", askAssistant);
logoutBtn.addEventListener("click", logout);
