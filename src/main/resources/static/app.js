const API_BASE = (window.APP_CONFIG && window.APP_CONFIG.API_BASE) || "http://localhost:8080";
const state = { page: 0, size: 5, totalPages: 1, nameFilter: "", selectedProjectId: null };

async function getJson(path) {
    let response;
    try {
        response = await fetch(`${API_BASE}${path}`, { method: "GET", headers: { "Accept": "application/json" } });
    } catch (err) {
        throw new Error(`Network or CORS error: ${err.message}`);
    }
    let payload = null;
    try { payload = await response.json(); } catch (_) {}
    if (!response.ok) {
        const msg = payload && payload.message ? `: ${payload.message}` : "";
        throw new Error(`Request failed (${response.status})${msg}`);
    }
    return payload;
}

function setBanner(el, msg, isError = false) {
    el.textContent = msg;
    el.classList.toggle("error", isError);
}

async function loadProjects() {
    const statusEl = document.querySelector("#list-status");
    const listEl = document.querySelector("#projects-list");
    const pageInfoEl = document.querySelector("#page-info");
    const prevBtn = document.querySelector("#prev-page-btn");
    const nextBtn = document.querySelector("#next-page-btn");

    listEl.replaceChildren();
    setBanner(statusEl, "Loading projects from API...", false);

    const params = new URLSearchParams({ page: String(state.page), size: String(state.size), sort: "id,asc" });
    if (state.nameFilter) params.set("name", state.nameFilter);

    try {
        const pageData = await getJson(`/api/projects?${params.toString()}`);
        const rows = pageData && pageData.content;
        if (!Array.isArray(rows)) throw new Error("Unexpected response shape: expected 'content' array.");

        state.totalPages = Math.max(pageData.totalPages || 1, 1);
        pageInfoEl.textContent = `Page ${state.page + 1} of ${state.totalPages} (${pageData.totalElements ?? rows.length} total)`;
        prevBtn.disabled = state.page <= 0;
        nextBtn.disabled = state.page + 1 >= state.totalPages;

        if (rows.length === 0) {
            setBanner(statusEl, state.nameFilter ? `No projects matched filter "${state.nameFilter}".` : "No projects found.", false);
            return;
        }

        for (const project of rows) {
            const li = document.createElement("li");
            li.className = "item-row" + (project.id === state.selectedProjectId ? " active" : "");

            const infoDiv = document.createElement("div");
            const titleEl = document.createElement("strong");
            titleEl.textContent = project.projectName;

            const metaEl = document.createElement("div");
            metaEl.className = "item-meta";
            metaEl.textContent = `ID: #${project.id} | Owner ID: ${project.ownerId} | Tasks: ${project.taskCount}`;
            infoDiv.append(titleEl, metaEl);

            const btn = document.createElement("button");
            btn.type = "button";
            btn.textContent = "Inspect";
            btn.addEventListener("click", () => loadProjectDetail(project.id));

            li.append(infoDiv, btn);
            listEl.append(li);
        }
        setBanner(statusEl, `Loaded ${rows.length} project(s).`, false);
    } catch (error) {
        setBanner(statusEl, error.message, true);
    }
}

async function loadProjectDetail(projectId) {
    const detailStatusEl = document.querySelector("#detail-status");
    const detailBoxEl = document.querySelector("#project-detail-box");
    const tasksStatusEl = document.querySelector("#tasks-status");
    const tasksListEl = document.querySelector("#tasks-list");

    state.selectedProjectId = Number(projectId);
    detailBoxEl.replaceChildren();
    tasksListEl.replaceChildren();
    setBanner(detailStatusEl, `Loading project #${projectId}...`, false);
    setBanner(tasksStatusEl, "Loading related tasks...", false);

    try {
        const project = await getJson(`/api/projects/${encodeURIComponent(projectId)}`);
        const grid = document.createElement("div");
        grid.className = "detail-grid";

        for (const [label, value] of [["Project ID", `#${project.id}`], ["Project Name", project.projectName], ["Owner User ID", String(project.ownerId)], ["Task Count", String(project.taskCount)]]) {
            const lEl = document.createElement("div"); lEl.className = "detail-label"; lEl.textContent = label;
            const vEl = document.createElement("div"); vEl.textContent = value;
            grid.append(lEl, vEl);
        }
        detailBoxEl.append(grid);
        setBanner(detailStatusEl, `Showing details for Project #${project.id}.`, false);

        const taskPage = await getJson(`/api/tasks?page=0&size=20&projectId=${encodeURIComponent(projectId)}`);
        const tasks = taskPage && taskPage.content;
        if (!Array.isArray(tasks)) throw new Error("Unexpected tasks response shape.");

        if (tasks.length === 0) {
            setBanner(tasksStatusEl, "No tasks recorded for this project yet.", false);
        } else {
            for (const task of tasks) {
                const li = document.createElement("li");
                li.className = "item-row";
                const left = document.createElement("div");
                const tTitle = document.createElement("strong"); tTitle.textContent = `#${task.id}: ${task.title}`;
                const tTags = document.createElement("div"); tTags.className = "item-meta";
                tTags.textContent = task.tags && task.tags.length > 0 ? `Tags: ${task.tags.join(", ")}` : "Tags: none";
                left.append(tTitle, tTags);

                const badge = document.createElement("span");
                badge.className = `badge ${task.status}`;
                badge.textContent = task.status;
                li.append(left, badge);
                tasksListEl.append(li);
            }
            setBanner(tasksStatusEl, `Loaded ${tasks.length} related task(s).`, false);
        }
        loadProjects();
    } catch (error) {
        setBanner(detailStatusEl, error.message, true);
        setBanner(tasksStatusEl, "Related tasks unavailable.", false);
    }
}

document.addEventListener("DOMContentLoaded", () => {
    document.querySelector("#filter-form").addEventListener("submit", (e) => {
        e.preventDefault();
        state.nameFilter = document.querySelector("#search-input").value.trim();
        state.page = 0;
        loadProjects();
    });
    document.querySelector("#reset-btn").addEventListener("click", () => {
        document.querySelector("#search-input").value = "";
        state.nameFilter = "";
        state.page = 0;
        loadProjects();
    });
    document.querySelector("#lookup-form").addEventListener("submit", (e) => {
        e.preventDefault();
        const idVal = document.querySelector("#lookup-id-input").value.trim();
        if (idVal) loadProjectDetail(idVal);
    });
    document.querySelector("#prev-page-btn").addEventListener("click", () => { if (state.page > 0) { state.page -= 1; loadProjects(); } });
    document.querySelector("#next-page-btn").addEventListener("click", () => { if (state.page + 1 < state.totalPages) { state.page += 1; loadProjects(); } });
    loadProjects();
});