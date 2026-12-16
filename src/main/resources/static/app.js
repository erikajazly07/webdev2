const API_BASE = (window.APP_CONFIG && window.APP_CONFIG.API_BASE) || "http://localhost:8080";
const state = {
    page: 0,
    size: 5,
    totalPages: 1,
    nameFilter: "",
    selectedProjectId: null,
    users: [],
    allProjects: [],
    allTasks: []
};

async function request(path, options = {}) {
    let response;
    try {
        response = await fetch(`${API_BASE}${path}`, options);
    } catch (err) {
        const netErr = new Error(`Network unreachable (${err.message}). Verify the Spring Boot backend is running, then retry.`);
        netErr.status = 0;
        throw netErr;
    }

    const contentType = response.headers.get("content-type") || "";
    const body = response.status === 204
        ? null
        : contentType.includes("application/json")
            ? await response.json()
            : await response.text();

    if (!response.ok) {
        let message = (typeof body === "object" && body !== null && body.message)
            ? body.message
            : `Request failed (${response.status})`;

        if (typeof body === "object" && body !== null && Array.isArray(body.fieldErrors) && body.fieldErrors.length > 0) {
            const details = body.fieldErrors.map(f => `${f.field}: ${f.message}`).join("; ");
            message = `${message} â€” ${details}`;
        }

        const error = new Error(message);
        error.status = response.status;
        error.details = body;
        throw error;
    }
    return body;
}

function setBanner(el, msg, type = "neutral") {
    el.textContent = msg;
    el.classList.remove("error", "success");
    if (type === "error") el.classList.add("error");
    if (type === "success") el.classList.add("success");
}

function getUserLabel(ownerId) {
    const found = state.users.find(u => u.id === ownerId);
    return found ? `${found.username} (#${found.id})` : `User #${ownerId}`;
}

async function loadDropdownOptions() {
    try {
        const [users, projPage, taskPage] = await Promise.all([
            request("/api/users"),
            request("/api/projects?page=0&size=100&sort=id,asc"),
            request("/api/tasks?page=0&size=100")
        ]);
        state.users = Array.isArray(users) ? users : [];
        state.allProjects = (projPage && Array.isArray(projPage.content)) ? projPage.content : [];
        state.allTasks = (taskPage && Array.isArray(taskPage.content)) ? taskPage.content : [];

        populateUserSelect();
        populateProjectSelects();
        populateTransferTaskSelect();
    } catch (err) {
        setBanner(document.querySelector("#project-form-status"), err.message, "error");
    }
}

function populateUserSelect(selectedId = null) {
    const select = document.querySelector("#project-owner-select");
    select.replaceChildren();
    const placeholder = document.createElement("option");
    placeholder.value = "";
    placeholder.textContent = "-- Select Project Owner --";
    select.append(placeholder);

    for (const u of state.users) {
        const opt = document.createElement("option");
        opt.value = String(u.id);
        opt.textContent = `${u.username} (${u.email})`;
        if (selectedId !== null && Number(selectedId) === u.id) opt.selected = true;
        select.append(opt);
    }
}

function populateProjectSelects() {
    const taskProjSelect = document.querySelector("#task-project-select");
    const targetProjSelect = document.querySelector("#transfer-target-select");
    const prevTaskProj = taskProjSelect.value;
    const prevTargetProj = targetProjSelect.value;

    for (const [sel, prev, label] of [
        [taskProjSelect, prevTaskProj, "-- Select Project --"],
        [targetProjSelect, prevTargetProj, "-- Select Target Project --"]
    ]) {
        sel.replaceChildren();
        const ph = document.createElement("option");
        ph.value = "";
        ph.textContent = label;
        sel.append(ph);

        for (const p of state.allProjects) {
            const opt = document.createElement("option");
            opt.value = String(p.id);
            opt.textContent = `#${p.id}: ${p.projectName}`;
            if (prev && String(p.id) === prev) opt.selected = true;
            sel.append(opt);
        }
    }

    if (!taskProjSelect.value && state.selectedProjectId) {
        taskProjSelect.value = String(state.selectedProjectId);
    }
}

function populateTransferTaskSelect() {
    const sel = document.querySelector("#transfer-task-select");
    const prev = sel.value;
    sel.replaceChildren();

    const ph = document.createElement("option");
    ph.value = "";
    ph.textContent = "-- Select Task to Transfer --";
    sel.append(ph);

    for (const t of state.allTasks) {
        const opt = document.createElement("option");
        opt.value = String(t.id);
        opt.textContent = `#${t.id}: ${t.title} [${t.status}] (Project #${t.projectId})`;
        if (prev && String(t.id) === prev) opt.selected = true;
        sel.append(opt);
    }
}

async function loadProjects() {
    const statusEl = document.querySelector("#list-status");
    const listEl = document.querySelector("#projects-list");
    const pageInfoEl = document.querySelector("#page-info");
    const prevBtn = document.querySelector("#prev-page-btn");
    const nextBtn = document.querySelector("#next-page-btn");

    listEl.replaceChildren();
    setBanner(statusEl, "Loading projects from API...", "neutral");

    const params = new URLSearchParams({
        page: String(state.page),
        size: String(state.size),
        sort: "id,asc"
    });
    if (state.nameFilter) params.set("name", state.nameFilter);

    try {
        const pageData = await request(`/api/projects?${params.toString()}`);
        const rows = pageData && pageData.content;
        if (!Array.isArray(rows)) throw new Error("Unexpected response shape from /api/projects.");

        state.totalPages = Math.max(pageData.totalPages || 1, 1);

        // If deleting the last item on a non-zero page emptied this page, step back cleanly
        if (rows.length === 0 && state.page > 0) {
            state.page -= 1;
            return loadProjects();
        }

        pageInfoEl.textContent = `Page ${state.page + 1} of ${state.totalPages} (${pageData.totalElements ?? rows.length} total)`;
        prevBtn.disabled = state.page <= 0;
        nextBtn.disabled = state.page + 1 >= state.totalPages;

        if (rows.length === 0) {
            setBanner(statusEl, state.nameFilter ? `No projects matched filter "${state.nameFilter}".` : "No projects found.", "neutral");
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
            metaEl.textContent = `ID: #${project.id} | Owner: ${getUserLabel(project.ownerId)} | Tasks: ${project.taskCount}`;
            infoDiv.append(titleEl, metaEl);

            const actions = document.createElement("div");
            actions.className = "btn-group";

            const inspectBtn = document.createElement("button");
            inspectBtn.type = "button";
            inspectBtn.className = "sm";
            inspectBtn.textContent = "Inspect";
            inspectBtn.addEventListener("click", () => loadProjectDetail(project.id));

            const editBtn = document.createElement("button");
            editBtn.type = "button";
            editBtn.className = "secondary sm";
            editBtn.textContent = "Edit";
            editBtn.addEventListener("click", () => startEditProject(project));

            const delBtn = document.createElement("button");
            delBtn.type = "button";
            delBtn.className = "danger sm";
            delBtn.textContent = "Delete";
            delBtn.addEventListener("click", () => handleDeleteProject(project));

            actions.append(inspectBtn, editBtn, delBtn);
            li.append(infoDiv, actions);
            listEl.append(li);
        }
        setBanner(statusEl, `Loaded ${rows.length} project(s).`, "neutral");
    } catch (error) {
        setBanner(statusEl, error.message, "error");
    }
}

function startEditProject(project) {
    document.querySelector("#project-form-heading").textContent = `Edit Project #${project.id}`;
    document.querySelector("#project-edit-id").value = String(project.id);
    document.querySelector("#project-name-input").value = project.projectName;
    populateUserSelect(project.ownerId);
    document.querySelector("#project-submit-btn").textContent = "Update Project (PUT)";
    setBanner(document.querySelector("#project-form-status"), `Editing Project #${project.id}. Click Clear / Cancel to abort.`, "neutral");
}

function resetProjectForm() {
    document.querySelector("#project-form-heading").textContent = "Create New Project";
    document.querySelector("#project-edit-id").value = "";
    document.querySelector("#project-name-input").value = "";
    populateUserSelect(null);
    document.querySelector("#project-submit-btn").textContent = "Save Project";
}

async function handleProjectSubmit(e) {
    e.preventDefault();
    const statusEl = document.querySelector("#project-form-status");
    const submitBtn = document.querySelector("#project-submit-btn");
    const editId = document.querySelector("#project-edit-id").value.trim();
    const projectName = document.querySelector("#project-name-input").value.trim();
    const ownerIdRaw = document.querySelector("#project-owner-select").value;

    if (!projectName || projectName.length < 3) {
        setBanner(statusEl, "Client validation: Project name must be at least 3 characters.", "error");
        return;
    }
    if (!ownerIdRaw) {
        setBanner(statusEl, "Client validation: Please select a project owner.", "error");
        return;
    }

    const payload = { projectName, ownerId: Number(ownerIdRaw) };
    submitBtn.disabled = true;
    setBanner(statusEl, editId ? `Updating Project #${editId}...` : "Creating project...", "neutral");

    try {
        const saved = editId
            ? await request(`/api/projects/${encodeURIComponent(editId)}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            })
            : await request("/api/projects", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });

        resetProjectForm();
        setBanner(statusEl, `Saved Project #${saved.id}: "${saved.projectName}".`, "success");
        await loadDropdownOptions();
        await loadProjects();
        if (state.selectedProjectId === saved.id) {
            await loadProjectDetail(saved.id);
        }
    } catch (error) {
        // Keep user input intact so they can fix validation/conflict errors
        setBanner(statusEl, error.message, "error");
    } finally {
        submitBtn.disabled = false;
    }
}

async function handleDeleteProject(project) {
    const statusEl = document.querySelector("#list-status");
    const confirmed = window.confirm(
        `Delete Project #${project.id} ("${project.projectName}")?\nNote: Projects with assigned tasks will be rejected with 409 Conflict.`
    );
    if (!confirmed) return;

    try {
        await request(`/api/projects/${encodeURIComponent(project.id)}`, { method: "DELETE" });
        if (state.selectedProjectId === project.id) {
            state.selectedProjectId = null;
            document.querySelector("#project-detail-box").replaceChildren();
            document.querySelector("#tasks-list").replaceChildren();
            setBanner(document.querySelector("#detail-status"), "Selected project was deleted.", "neutral");
            setBanner(document.querySelector("#tasks-status"), "No project selected.", "neutral");
        }
        await loadDropdownOptions();
        await loadProjects();
        setBanner(statusEl, `Deleted Project #${project.id} ("${project.projectName}").`, "success");
    } catch (error) {
        setBanner(statusEl, error.message, "error");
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
    setBanner(detailStatusEl, `Loading project #${projectId}...`, "neutral");
    setBanner(tasksStatusEl, "Loading related tasks...", "neutral");

    try {
        const project = await request(`/api/projects/${encodeURIComponent(projectId)}`);
        const grid = document.createElement("div");
        grid.className = "detail-grid";

        for (const [label, value] of [
            ["Project ID", `#${project.id}`],
            ["Project Name", project.projectName],
            ["Owner", getUserLabel(project.ownerId)],
            ["Task Count", String(project.taskCount)]
        ]) {
            const lEl = document.createElement("div");
            lEl.className = "detail-label";
            lEl.textContent = label;
            const vEl = document.createElement("div");
            vEl.textContent = value;
            grid.append(lEl, vEl);
        }
        detailBoxEl.append(grid);
        setBanner(detailStatusEl, `Showing details for Project #${project.id}.`, "neutral");

        if (!document.querySelector("#task-edit-id").value) {
            document.querySelector("#task-project-select").value = String(project.id);
        }

        const taskPage = await request(`/api/tasks?page=0&size=50&projectId=${encodeURIComponent(projectId)}`);
        const tasks = taskPage && taskPage.content;
        if (!Array.isArray(tasks)) throw new Error("Unexpected tasks response shape.");

        if (tasks.length === 0) {
            setBanner(tasksStatusEl, "No tasks recorded for this project yet.", "neutral");
        } else {
            for (const task of tasks) {
                const li = document.createElement("li");
                li.className = "item-row";

                const left = document.createElement("div");
                const tTitle = document.createElement("strong");
                tTitle.textContent = `#${task.id}: ${task.title}`;

                const tMeta = document.createElement("div");
                tMeta.className = "item-meta";
                const badge = document.createElement("span");
                badge.className = `badge ${task.status}`;
                badge.textContent = task.status;

                const tagSpan = document.createElement("span");
                tagSpan.textContent = task.tags && task.tags.length > 0 ? `  Tags: ${task.tags.join(", ")}` : "";
                tMeta.append(badge, tagSpan);
                left.append(tTitle, tMeta);

                const right = document.createElement("div");
                right.className = "btn-group";

                const editTaskBtn = document.createElement("button");
                editTaskBtn.type = "button";
                editTaskBtn.className = "secondary sm";
                editTaskBtn.textContent = "Edit";
                editTaskBtn.addEventListener("click", () => startEditTask(task));

                const delTaskBtn = document.createElement("button");
                delTaskBtn.type = "button";
                delTaskBtn.className = "danger sm";
                delTaskBtn.textContent = "Delete";
                delTaskBtn.addEventListener("click", () => handleDeleteTask(task));

                right.append(editTaskBtn, delTaskBtn);
                li.append(left, right);
                tasksListEl.append(li);
            }
            setBanner(tasksStatusEl, `Loaded ${tasks.length} related task(s).`, "neutral");
        }
        await loadProjects();
    } catch (error) {
        setBanner(detailStatusEl, error.message, "error");
        setBanner(tasksStatusEl, "Related tasks unavailable.", "neutral");
    }
}

function startEditTask(task) {
    document.querySelector("#task-form-heading").textContent = `Edit Task #${task.id}`;
    document.querySelector("#task-edit-id").value = String(task.id);
    document.querySelector("#task-title-input").value = task.title;
    document.querySelector("#task-status-select").value = task.status;
    document.querySelector("#task-project-select").value = String(task.projectId);
    document.querySelector("#task-submit-btn").textContent = "Update Task (PUT)";
    setBanner(document.querySelector("#task-form-status"), `Editing Task #${task.id}. Click Clear / Cancel to abort.`, "neutral");
}

function resetTaskForm() {
    document.querySelector("#task-form-heading").textContent = "Create New Task";
    document.querySelector("#task-edit-id").value = "";
    document.querySelector("#task-title-input").value = "";
    document.querySelector("#task-status-select").value = "TODO";
    if (state.selectedProjectId) {
        document.querySelector("#task-project-select").value = String(state.selectedProjectId);
    }
    document.querySelector("#task-submit-btn").textContent = "Save Task";
}

async function handleTaskSubmit(e) {
    e.preventDefault();
    const statusEl = document.querySelector("#task-form-status");
    const submitBtn = document.querySelector("#task-submit-btn");
    const editId = document.querySelector("#task-edit-id").value.trim();
    const title = document.querySelector("#task-title-input").value.trim();
    const status = document.querySelector("#task-status-select").value;
    const projectIdRaw = document.querySelector("#task-project-select").value;

    if (!title || title.length < 2) {
        setBanner(statusEl, "Client validation: Task title must be at least 2 characters.", "error");
        return;
    }
    if (!projectIdRaw) {
        setBanner(statusEl, "Client validation: Please select an assigned project.", "error");
        return;
    }

    const payload = { title, status, projectId: Number(projectIdRaw) };
    submitBtn.disabled = true;
    setBanner(statusEl, editId ? `Updating Task #${editId}...` : "Creating task...", "neutral");

    try {
        const saved = editId
            ? await request(`/api/tasks/${encodeURIComponent(editId)}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            })
            : await request("/api/tasks", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });

        resetTaskForm();
        setBanner(statusEl, `Saved Task #${saved.id}: "${saved.title}" [${saved.status}].`, "success");
        await loadDropdownOptions();
        await loadProjectDetail(saved.projectId);
    } catch (error) {
        setBanner(statusEl, error.message, "error");
    } finally {
        submitBtn.disabled = false;
    }
}

async function handleDeleteTask(task) {
    const statusEl = document.querySelector("#tasks-status");
    const confirmed = window.confirm(`Delete Task #${task.id} ("${task.title}")?`);
    if (!confirmed) return;

    try {
        await request(`/api/tasks/${encodeURIComponent(task.id)}`, { method: "DELETE" });
        await loadDropdownOptions();
        if (state.selectedProjectId) {
            await loadProjectDetail(state.selectedProjectId);
        }
        setBanner(statusEl, `Deleted Task #${task.id} ("${task.title}").`, "success");
    } catch (error) {
        setBanner(statusEl, error.message, "error");
    }
}

async function handleTransferSubmit(e) {
    e.preventDefault();
    const statusEl = document.querySelector("#transfer-status");
    const submitBtn = document.querySelector("#transfer-submit-btn");
    const taskIdRaw = document.querySelector("#transfer-task-select").value;
    const targetProjectIdRaw = document.querySelector("#transfer-target-select").value;
    const note = document.querySelector("#transfer-note-input").value.trim();
    const markInProgress = document.querySelector("#transfer-inprogress-chk").checked;
    const simulateFailure = document.querySelector("#transfer-fail-chk").checked;

    if (!taskIdRaw || !targetProjectIdRaw) {
        setBanner(statusEl, "Client validation: Select both a task and a target project.", "error");
        return;
    }

    const payload = {
        targetProjectId: Number(targetProjectIdRaw),
        note: note || null,
        markInProgress,
        simulateFailure
    };

    submitBtn.disabled = true;
    setBanner(statusEl, `Executing atomic transfer for Task #${taskIdRaw}...`, "neutral");

    try {
        const res = await request(`/api/tasks/${encodeURIComponent(taskIdRaw)}/transfer`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        document.querySelector("#transfer-note-input").value = "";
        setBanner(
            statusEl,
            `Committed Transfer #${res.transferId}: Task #${res.taskId} moved from "${res.fromProjectName}" to "${res.toProjectName}" [${res.taskStatus}].`,
            "success"
        );
        await loadDropdownOptions();
        await loadProjectDetail(res.toProjectId);
    } catch (error) {
        setBanner(statusEl, `Transfer rolled back / rejected: ${error.message}`, "error");
    } finally {
        submitBtn.disabled = false;
    }
}

document.addEventListener("DOMContentLoaded", async () => {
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
    document.querySelector("#prev-page-btn").addEventListener("click", () => {
        if (state.page > 0) { state.page -= 1; loadProjects(); }
    });
    document.querySelector("#next-page-btn").addEventListener("click", () => {
        if (state.page + 1 < state.totalPages) { state.page += 1; loadProjects(); }
    });

    document.querySelector("#project-form").addEventListener("submit", handleProjectSubmit);
    document.querySelector("#project-cancel-btn").addEventListener("click", () => {
        resetProjectForm();
        setBanner(document.querySelector("#project-form-status"), "Form cleared.", "neutral");
    });

    document.querySelector("#task-form").addEventListener("submit", handleTaskSubmit);
    document.querySelector("#task-cancel-btn").addEventListener("click", () => {
        resetTaskForm();
        setBanner(document.querySelector("#task-form-status"), "Form cleared.", "neutral");
    });

    document.querySelector("#transfer-form").addEventListener("submit", handleTransferSubmit);

    await loadDropdownOptions();
    await loadProjects();
});