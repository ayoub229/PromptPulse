const element = id => document.getElementById(id);
const format = value => Number(value).toLocaleString("fr-FR");
let engineers = [];
let models = [];

async function api(path, options) {
    const response = await fetch(path, options);
    if (!response.ok) {
        throw new Error("Erreur HTTP " + response.status + " pour " + path);
    }
    return response.json();
}

function make(tag, text, className) {
    const node = document.createElement(tag);
    if (text !== undefined) node.textContent = text;
    if (className) node.className = className;
    return node;
}

function fillSelect(id, items, name) {
    const select = element(id);
    const previous = select.value;
    select.replaceChildren();
    items.filter(item => item.active).forEach(item => {
        const option = make("option", name(item));
        option.value = item.id;
        select.append(option);
    });
    if ([...select.options].some(option => option.value === previous)) select.value = previous;
}

async function loadDashboard() {
    element("notice").textContent = "";
    try {
        const [people, availableModels, usages] = await Promise.all([
            api("/api/engineers"), api("/api/models"), api("/api/usages")
        ]);
        engineers = people;
        models = availableModels;
        element("engineerCount").textContent = engineers.length;
        element("modelCount").textContent = models.length;
        element("usageCount").textContent = usages.length;
        fillSelect("engineerSelect", engineers, person => person.fullName);
        fillSelect("modelSelect", models, model => model.modelName);
        element("models").replaceChildren();
        models.forEach(model => {
            const item = make("div", undefined, "item");
            item.append(make("strong", model.modelName),
                make("small", model.provider + (model.active ? " · Actif" : " · Inactif")));
            element("models").append(item);
        });
        const quotas = await Promise.all(engineers.map(person => api("/api/engineers/" + person.id + "/quota")));
        element("engineers").replaceChildren();
        quotas.forEach(quota => {
            const item = make("div", undefined, "item");
            const bar = make("progress");
            bar.max = 100;
            bar.value = Math.min(100, quota.usagePercentage);
            bar.setAttribute("aria-label", "Quota de " + quota.engineerName);
            item.append(make("strong", quota.engineerName),
                make("small", format(quota.consumedTokens) + " / " + format(quota.monthlyTokenLimit)
                    + " tokens · " + format(quota.usagePercentage) + "% · " + quota.status), bar);
            element("engineers").append(item);
        });
        element("history").replaceChildren();
        usages.forEach(usage => {
            const row = make("tr");
            const person = engineers.find(item => item.id === usage.engineerId);
            const model = models.find(item => item.id === usage.modelId);
            const date = usage.usedAt ? new Date(usage.usedAt).toLocaleString("fr-FR") : "—";
            [date, person?.fullName ?? usage.engineerId, model?.modelName ?? usage.modelId,
                format(usage.inputTokens), format(usage.outputTokens), usage.purpose].forEach(value => {
                row.append(make("td", value ?? "—"));
            });
            element("history").append(row);
        });
    } catch (error) {
        element("notice").textContent = error.message;
    }
}

element("usageForm").addEventListener("submit", async event => {
    event.preventDefault();
    try {
        await api("/api/usages", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                engineerId: Number(element("engineerSelect").value),
                modelId: Number(element("modelSelect").value),
                inputTokens: Number(element("inputTokens").value),
                outputTokens: Number(element("outputTokens").value),
                purpose: element("purpose").value
            })
        });
        element("usageForm").reset();
        await loadDashboard();
    } catch (error) {
        element("notice").textContent = error.message;
    }
});

async function runAssistant(streaming) {
    if (!element("askForm").reportValidity()) return;
    const question = element("question").value;
    const conversationId = element("conversationId").value;
    const buttons = [...element("askForm").querySelectorAll("button")];
    buttons.forEach(button => button.disabled = true);
    element("answer").textContent = streaming ? "" : "Réponse en cours…";
    try {
        if (!streaming) {
            const result = await api("/api/ai/ask", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ question, conversationId })
            });
            element("answer").textContent = result.answer;
        } else {
            const params = new URLSearchParams({ question, conversationId });
            const response = await fetch("/api/ai/stream?" + params);
            if (!response.ok || !response.body) throw new Error("Streaming indisponible");
            const reader = response.body.getReader();
            const decoder = new TextDecoder();
            let buffer = "";
            const appendEvent = event => {
                const data = event.split("\n").filter(line => line.startsWith("data:"))
                    .map(line => line.slice(5).replace(/^ /, "")).join("\n");
                element("answer").textContent += data;
            };
            while (true) {
                const chunk = await reader.read();
                buffer += decoder.decode(chunk.value, { stream: !chunk.done });
                buffer = buffer.replace(/\r\n/g, "\n");
                let boundary;
                while ((boundary = buffer.indexOf("\n\n")) !== -1) {
                    appendEvent(buffer.slice(0, boundary));
                    buffer = buffer.slice(boundary + 2);
                }
                if (chunk.done) break;
            }
            if (buffer) appendEvent(buffer);
        }
    } catch (error) {
        element("answer").textContent = error.message;
    } finally {
        buttons.forEach(button => button.disabled = false);
    }
}

element("askForm").addEventListener("submit", event => {
    event.preventDefault();
    runAssistant(false);
});
element("stream").addEventListener("click", () => runAssistant(true));
element("refresh").addEventListener("click", loadDashboard);
element("conversationId").value = "web-" + Date.now();
loadDashboard();
