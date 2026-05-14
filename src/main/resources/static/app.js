const state = {
    buildings: [],
    selectedBuilding: null,
    selectedFloorId: null,
    selectedRoomId: null,
    user: null,
    authMode: "login",
    pendingReservationAfterLogin: false
};

const userStorageKey = "roomReservationUser";

const buildingView = document.getElementById("buildingView");
const buildingMenuView = document.getElementById("buildingMenuView");
const reservationView = document.getElementById("reservationView");
const calendarView = document.getElementById("calendarView");

const buildingGrid = document.getElementById("buildingGrid");
const selectedBuildingTitle = document.getElementById("selectedBuildingTitle");
const reservationBuildingName = document.getElementById("reservationBuildingName");
const calendarBuildingName = document.getElementById("calendarBuildingName");

const floorSelect = document.getElementById("floorSelect");
const roomSelect = document.getElementById("roomSelect");
const reservationForm = document.getElementById("reservationForm");
const reservationMessage = document.getElementById("reservationMessage");
const weekCalendarGrid = document.getElementById("weekCalendarGrid");
const calendarWeekLabel = document.getElementById("calendarWeekLabel");
const emptyCalendarMessage = document.getElementById("emptyCalendarMessage");
const currentUserName = document.getElementById("currentUserName");
const loginButton = document.getElementById("loginButton");
const logoutButton = document.getElementById("logoutButton");
const authModal = document.getElementById("authModal");
const authForm = document.getElementById("authForm");
const authTitle = document.getElementById("authTitle");
const authSubtitle = document.getElementById("authSubtitle");
const authNameLabel = document.getElementById("authNameLabel");
const authNameInput = document.getElementById("authNameInput");
const authEmailInput = document.getElementById("authEmailInput");
const authPasswordInput = document.getElementById("authPasswordInput");
const authErrorMessage = document.getElementById("authErrorMessage");
const showLoginButton = document.getElementById("showLoginButton");
const showRegisterButton = document.getElementById("showRegisterButton");
const cancelAuthButton = document.getElementById("cancelAuthButton");
const userNameInput = document.getElementById("userNameInput");
const reservationDateInput = document.getElementById("reservationDateInput");
const startTimeInput = document.getElementById("startTimeInput");
const endTimeInput = document.getElementById("endTimeInput");

function showView(view) {
    buildingView.classList.add("hidden");
    buildingMenuView.classList.add("hidden");
    reservationView.classList.add("hidden");
    calendarView.classList.add("hidden");
    view.classList.remove("hidden");
}

function buildingSvg() {
    return `
        <svg class="building-outline" viewBox="0 0 120 130" aria-hidden="true">
            <path d="M18 112 L18 42 L48 24 L78 42 L78 112"></path>
            <path d="M78 58 L102 46 L102 112"></path>
            <line x1="10" y1="112" x2="110" y2="112"></line>
            <rect x="32" y="54" width="10" height="12"></rect>
            <rect x="54" y="54" width="10" height="12"></rect>
            <rect x="32" y="78" width="10" height="12"></rect>
            <rect x="54" y="78" width="10" height="12"></rect>
            <rect x="84" y="72" width="9" height="11"></rect>
        </svg>
    `;
}

async function fetchJson(url, options = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        let message = `Request failed with status ${response.status}`;
        try {
            const errorBody = await response.json();
            message = errorBody.message || errorBody.error || message;
        } catch (error) {
            // The backend usually returns JSON errors, but this keeps the UI safe.
        }
        throw new Error(message);
    }

    return response.json();
}

async function loadBuildings() {
    try {
        state.buildings = await fetchJson("/api/buildings");
        renderBuildings();
    } catch (error) {
        buildingGrid.innerHTML = `<div class="message error">Could not load buildings: ${error.message}</div>`;
    }
}

function loadSavedUser() {
    const savedUser = localStorage.getItem(userStorageKey);

    if (savedUser) {
        try {
            state.user = JSON.parse(savedUser);
        } catch (error) {
            localStorage.removeItem(userStorageKey);
            state.user = null;
        }
    }

    updateUserDisplay();
}

function saveUser(user) {
    state.user = user;
    localStorage.setItem(userStorageKey, JSON.stringify(user));
    updateUserDisplay();
    fillReservationUserName();
}

function updateUserDisplay() {
    currentUserName.textContent = state.user ? state.user.name : "Guest";
    loginButton.classList.toggle("hidden", Boolean(state.user));
    logoutButton.classList.toggle("hidden", !state.user);
}

function showAuthModal(mode = "login", message = "") {
    setAuthMode(mode);
    setAuthError(message);
    authModal.classList.remove("hidden");

    if (state.authMode === "register") {
        authNameInput.focus();
    } else {
        authEmailInput.focus();
    }
}

function hideAuthModal() {
    authModal.classList.add("hidden");
}

function logout() {
    localStorage.removeItem(userStorageKey);
    state.user = null;
    updateUserDisplay();
    fillReservationUserName();
}

function setAuthMode(mode) {
    state.authMode = mode;
    const isRegister = mode === "register";

    authTitle.textContent = isRegister ? "Create Account" : "Login";
    authSubtitle.textContent = isRegister
        ? "Create a simple local account stored in PostgreSQL."
        : "Login to create room reservations.";

    authNameLabel.classList.toggle("hidden", !isRegister);
    authNameInput.required = isRegister;
    showLoginButton.classList.toggle("active", !isRegister);
    showRegisterButton.classList.toggle("active", isRegister);
    setAuthError("");
}

function setAuthError(message) {
    authErrorMessage.textContent = message;
    authErrorMessage.classList.toggle("hidden", !message);
}

async function submitAuth(event) {
    event.preventDefault();
    setAuthError("");

    const isRegister = state.authMode === "register";
    const requestBody = isRegister
        ? {
            name: authNameInput.value.trim(),
            email: authEmailInput.value.trim(),
            password: authPasswordInput.value
        }
        : {
            email: authEmailInput.value.trim(),
            password: authPasswordInput.value
        };

    try {
        const user = await fetchJson(`/api/auth/${state.authMode}`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestBody)
        });

        saveUser(user);
        authForm.reset();
        hideAuthModal();

        if (state.pendingReservationAfterLogin) {
            state.pendingReservationAfterLogin = false;
            await openReservationView();
        }
    } catch (error) {
        setAuthError(error.message);
    }
}

function renderBuildings() {
    buildingGrid.innerHTML = "";

    state.buildings.forEach((building) => {
        const card = document.createElement("button");
        card.className = "building-card";
        card.type = "button";
        card.innerHTML = `
            <div>
                <h3 class="building-name">${building.name}</h3>
                <p class="building-address">${building.address || "No address"}</p>
            </div>
            ${buildingSvg()}
        `;
        card.addEventListener("click", () => selectBuilding(building));
        buildingGrid.appendChild(card);
    });
}

function selectBuilding(building) {
    state.selectedBuilding = building;
    selectedBuildingTitle.textContent = building.name;
    showView(buildingMenuView);
}

async function openReservationView() {
    if (!state.user) {
        state.pendingReservationAfterLogin = true;
        showAuthModal("login", "Please login or register before creating a reservation.");
        return;
    }

    resetReservationForm();
    reservationBuildingName.textContent = state.selectedBuilding.name;
    showView(reservationView);
    await loadFloors();
}

async function loadFloors() {
    floorSelect.innerHTML = `<option value="">Select floor</option>`;
    roomSelect.innerHTML = `<option value="">Select room</option>`;
    roomSelect.disabled = true;

    const floors = await fetchJson(`/api/floors?buildingId=${state.selectedBuilding.id}`);
    floors.forEach((floor) => {
        const option = document.createElement("option");
        option.value = floor.id;
        option.textContent = `Floor ${floor.number}`;
        floorSelect.appendChild(option);
    });
}

async function loadRooms(floorId) {
    roomSelect.innerHTML = `<option value="">Select room</option>`;
    roomSelect.disabled = true;

    if (!floorId) {
        return;
    }

    const rooms = await fetchJson(`/api/rooms?floorId=${floorId}`);
    rooms.forEach((room) => {
        const option = document.createElement("option");
        option.value = room.id;
        option.textContent = `${room.name} (${room.capacity} seats, ${room.status})`;
        roomSelect.appendChild(option);
    });

    roomSelect.disabled = false;
}

function combineDateAndTime(dateValue, timeValue) {
    if (!dateValue || !timeValue) {
        return "";
    }

    const normalizedTime = timeValue.length === 5 ? `${timeValue}:00` : timeValue;
    return `${dateValue}T${normalizedTime}`;
}

async function createReservation(event) {
    event.preventDefault();
    setReservationMessage("", "");

    if (!state.user) {
        state.pendingReservationAfterLogin = true;
        showAuthModal("login", "Please login or register before creating a reservation.");
        return;
    }

    const requestBody = {
        roomId: Number(roomSelect.value),
        userName: state.user.name,
        startTime: combineDateAndTime(reservationDateInput.value, startTimeInput.value),
        endTime: combineDateAndTime(reservationDateInput.value, endTimeInput.value)
    };

    try {
        await fetchJson("/api/reservations", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(requestBody)
        });

        setReservationMessage("Reservation created successfully.", "success");
        reservationForm.reset();
        roomSelect.disabled = true;
        fillReservationUserName();
        setDefaultReservationDate();
    } catch (error) {
        setReservationMessage(error.message, "error");
    }
}

function setReservationMessage(text, type) {
    reservationMessage.textContent = text;
    reservationMessage.className = "message hidden";

    if (text) {
        reservationMessage.classList.remove("hidden");
        reservationMessage.classList.add(type);
    }
}

function resetReservationForm() {
    reservationForm.reset();
    setReservationMessage("", "");
    roomSelect.disabled = true;
    fillReservationUserName();
    setDefaultReservationDate();
}

function fillReservationUserName() {
    userNameInput.value = state.user ? state.user.name : "";
}

function setDefaultReservationDate() {
    const now = new Date();
    const localDate = new Date(now.getTime() - now.getTimezoneOffset() * 60000)
        .toISOString()
        .slice(0, 10);
    reservationDateInput.value = localDate;
}

async function openCalendarView() {
    calendarBuildingName.textContent = state.selectedBuilding.name;
    weekCalendarGrid.innerHTML = "";
    emptyCalendarMessage.classList.add("hidden");
    showView(calendarView);

    try {
        const reservations = await fetchJson(`/api/reservations/week?buildingId=${state.selectedBuilding.id}`);
        renderReservations(reservations);
    } catch (error) {
        weekCalendarGrid.innerHTML = `<div class="message error">Could not load reservations: ${error.message}</div>`;
    }
}

function renderReservations(reservations) {
    const weekDays = getCurrentWeekDays();
    calendarWeekLabel.textContent = `${formatShortDate(weekDays[0])} - ${formatShortDate(weekDays[6])}`;
    weekCalendarGrid.innerHTML = "";

    if (reservations.length === 0) {
        emptyCalendarMessage.classList.remove("hidden");
    }

    weekDays.forEach((day) => {
        const dayReservations = reservations.filter((reservation) => isSameDate(reservation.startTime, day));
        const dayColumn = document.createElement("div");
        dayColumn.className = "calendar-day";
        dayColumn.innerHTML = `
            <div class="calendar-day-header">
                <span class="calendar-day-name">${formatWeekday(day)}</span>
                <span class="calendar-day-date">${formatShortDate(day)}</span>
            </div>
            <div class="calendar-day-body"></div>
        `;
        const dayBody = dayColumn.querySelector(".calendar-day-body");

        dayReservations
            .sort((first, second) => first.startTime.localeCompare(second.startTime))
            .forEach((reservation) => {
                dayBody.appendChild(createReservationCard(reservation));
            });

        weekCalendarGrid.appendChild(dayColumn);
    });
}

function createReservationCard(reservation) {
    const card = document.createElement("article");
    card.className = "calendar-reservation-card";
    card.innerHTML = `
        <h3>${reservation.roomName}</h3>
        <p>${reservation.userName}</p>
        <p class="reservation-time">${formatTime(reservation.startTime)} - ${formatTime(reservation.endTime)}</p>
        <span class="calendar-status">${reservation.status}</span>
    `;
    return card;
}

function getCurrentWeekDays() {
    const today = new Date();
    const day = today.getDay();
    const distanceFromMonday = day === 0 ? -6 : 1 - day;
    const monday = new Date(today);
    monday.setHours(0, 0, 0, 0);
    monday.setDate(today.getDate() + distanceFromMonday);

    return Array.from({ length: 7 }, (_, index) => {
        const date = new Date(monday);
        date.setDate(monday.getDate() + index);
        return date;
    });
}

function isSameDate(dateTimeValue, date) {
    const reservationDate = new Date(dateTimeValue);
    return reservationDate.getFullYear() === date.getFullYear() &&
        reservationDate.getMonth() === date.getMonth() &&
        reservationDate.getDate() === date.getDate();
}

function formatWeekday(date) {
    return date.toLocaleDateString("en-US", { weekday: "long" });
}

function formatShortDate(date) {
    return date.toLocaleDateString("en-US", { month: "short", day: "numeric" });
}

function formatTime(value) {
    if (!value) {
        return "";
    }
    return value.slice(11, 16);
}

document.getElementById("backToBuildingsButton").addEventListener("click", () => showView(buildingView));
document.getElementById("backToMenuFromReservationButton").addEventListener("click", () => showView(buildingMenuView));
document.getElementById("backToMenuFromCalendarButton").addEventListener("click", () => showView(buildingMenuView));
document.getElementById("reservationButton").addEventListener("click", openReservationView);
document.getElementById("calendarButton").addEventListener("click", openCalendarView);
loginButton.addEventListener("click", () => {
    state.pendingReservationAfterLogin = false;
    showAuthModal("login");
});
logoutButton.addEventListener("click", logout);
showLoginButton.addEventListener("click", () => setAuthMode("login"));
showRegisterButton.addEventListener("click", () => setAuthMode("register"));
cancelAuthButton.addEventListener("click", () => {
    state.pendingReservationAfterLogin = false;
    hideAuthModal();
});

authForm.addEventListener("submit", submitAuth);

floorSelect.addEventListener("change", async (event) => {
    state.selectedFloorId = event.target.value;
    await loadRooms(state.selectedFloorId);
});

roomSelect.addEventListener("change", (event) => {
    state.selectedRoomId = event.target.value;
});

reservationForm.addEventListener("submit", createReservation);

loadSavedUser();
loadBuildings();
