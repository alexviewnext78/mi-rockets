const form = document.querySelector("#rocket-form");
const list = document.querySelector("#rocket-list");
const toast = document.querySelector("#toast");

function showToast(message) {
    toast.textContent = message;
    toast.style.display = "block";
    setTimeout(() => { toast.style.display = "none"; }, 3000);
}

async function api(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: { "Content-Type": "application/json", ...(options.headers || {}) }
    });
    if (!response.ok) {
        const body = await response.json().catch(() => ({ message: "Request failed" }));
        throw new Error(body.message || "Request failed");
    }
    if (response.status === 204) return null;
    const contentType = response.headers.get("content-type") || "";
    return contentType.includes("application/json") ? response.json() : null;
}

async function loadRockets() {
    try {
        const rockets = await api("/api/rockets");
        list.replaceChildren();
        rockets.forEach(rocket => {
            const row = document.createElement("tr");
            const values = [rocket.name, rocket.serial_number, rocket.capacity, rocket.range, rocket.status];
            values.forEach(value => {
                const cell = document.createElement("td");
                cell.textContent = value;
                row.appendChild(cell);
            });
            const actions = document.createElement("td");
            const edit = document.createElement("button");
            edit.textContent = "Edit";
            edit.addEventListener("click", () => populateForm(rocket));
            const deactivate = document.createElement("button");
            deactivate.textContent = "Deactivate";
            deactivate.addEventListener("click", () => deactivateRocket(rocket.id));
            actions.append(edit, deactivate);
            row.appendChild(actions);
            list.appendChild(row);
        });
    } catch (error) {
        showToast(error.message);
    }
}

function requestFromForm() {
    return {
        name: document.querySelector("#name").value,
        serial_number: document.querySelector("#serial-number").value,
        capacity: Number(document.querySelector("#capacity").value),
        range: document.querySelector("#range").value,
        status: document.querySelector("#status").value
    };
}

function populateForm(rocket) {
    document.querySelector("#rocket-id").value = rocket.id;
    document.querySelector("#name").value = rocket.name;
    document.querySelector("#serial-number").value = rocket.serial_number;
    document.querySelector("#capacity").value = rocket.capacity;
    document.querySelector("#range").value = rocket.range;
    document.querySelector("#status").value = rocket.status;
}

function resetForm() {
    form.reset();
    document.querySelector("#rocket-id").value = "";
}

form.addEventListener("submit", async event => {
    event.preventDefault();
    const id = document.querySelector("#rocket-id").value;
    try {
        if (id) {
            await api(`/api/rockets/${encodeURIComponent(id)}`, {
                method: "PUT",
                body: JSON.stringify(requestFromForm())
            });
            showToast("Rocket updated");
        } else {
            await api("/api/rockets", {
                method: "POST",
                body: JSON.stringify(requestFromForm())
            });
            showToast("Rocket added");
        }
        resetForm();
        await loadRockets();
    } catch (error) {
        showToast(error.message);
    }
});

async function deactivateRocket(id) {
    if (!window.confirm("Deactivate this rocket?")) return;
    try {
        await api(`/api/rockets/${encodeURIComponent(id)}`, { method: "DELETE" });
        showToast("Rocket deactivated");
        await loadRockets();
    } catch (error) {
        showToast(error.message);
    }
}

document.querySelector("#cancel-edit").addEventListener("click", resetForm);
loadRockets();
