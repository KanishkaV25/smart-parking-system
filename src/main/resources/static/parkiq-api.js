(() => {
  const API_BASE_URL = "http://localhost:9090";
  const page = window.location.pathname.split("/").pop() || "dashboard.html";

  const state = {
    token: localStorage.getItem("token") || localStorage.getItem("jwt_token"),
    role: localStorage.getItem("role") || localStorage.getItem("user_role"),
    selectedVehicleType: "CAR",
  };

  document.addEventListener("DOMContentLoaded", () => {
    if (!state.token && page !== "login.html") {
      window.location.href = "login.html";
      return;
    }

    wireNavigation();

    if (page === "dashboard.html") loadDashboard();
    if (page === "reservation.html") initReservations();
    if (page === "tickets.html") initTickets();
    if (page === "admin.html") initAdmin();
    if (page === "spotmap.html") initSpotMap();
  });

  function authHeaders(extra = {}) {
    return {
      ...extra,
      Authorization: `Bearer ${state.token}`,
    };
  }

  async function api(path, options = {}) {
    const response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers: authHeaders({
        "Content-Type": "application/json",
        ...(options.headers || {}),
      }),
    });
    const data = await readJson(response);
    if (response.status === 401 || response.status === 403) {
      if (path.startsWith("/admin")) {
        toast("Admin access required.");
      } else {
        logout();
      }
    }
    if (!response.ok) {
      throw new Error(data.message || data.error || "Request failed");
    }
    return data;
  }

  async function readJson(response) {
    try {
      return await response.json();
    } catch {
      return {};
    }
  }

  function wireNavigation() {
    document.querySelectorAll("a, button").forEach((element) => {
      const text = element.textContent.trim().toLowerCase();
      if (text === "dashboard" || text === "dash" || text === "home") element.onclick = () => go("dashboard.html");
      if (text === "reservations" || text === "book" || text === "resv") element.onclick = () => go("reservation.html");
      if (text === "spot map" || text === "map") element.onclick = () => go("spotmap.html");
      if (text === "tickets") element.onclick = () => go("tickets.html");
      if (text === "admin" || text === "settings") element.onclick = () => go("admin.html");
    });
  }

  function go(target) {
    window.location.href = target;
  }

  function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("jwt_token");
    localStorage.removeItem("user_role");
    window.location.href = "login.html";
  }

  function toast(message) {
    let node = document.getElementById("parkiq-inline-message");
    if (!node) {
      node = document.createElement("div");
      node.id = "parkiq-inline-message";
      node.className = "fixed top-4 right-4 z-50 bg-primary text-white px-4 py-3 rounded-lg shadow-xl text-sm font-bold";
      document.body.appendChild(node);
    }
    node.textContent = message;
    setTimeout(() => node.remove(), 3500);
  }

  function money(value) {
    return `$${Number(value || 0).toFixed(2)}`;
  }

  function formatDateTime(value) {
    if (!value) return "--";
    return new Date(value).toLocaleString();
  }

  function formatDurationFromTicket(ticket) {
    const start = ticket.entryTime ? new Date(ticket.entryTime) : null;
    const end = ticket.exitTime ? new Date(ticket.exitTime) : new Date();
    if (!start) return "--";
    const minutes = Math.max(0, Math.round((end - start) / 60000));
    const hours = Math.floor(minutes / 60);
    const mins = minutes % 60;
    return hours ? `${hours}h ${mins}m` : `${mins}m`;
  }

  function findCardValue(labelText) {
    const labels = Array.from(document.querySelectorAll("span, h4, p")).filter((node) =>
      node.textContent.trim().toLowerCase().includes(labelText.toLowerCase())
    );
    const label = labels[0];
    if (!label) return null;
    const card = label.closest("div[class*='rounded']");
    return card ? card.querySelector("h3, .text-4xl, .text-3xl, .text-2xl") : null;
  }

  async function loadDashboard() {
    const data = await api("/park/dashboard");
    const totalRevenue = (data.dailyRevenueLast7Days || []).reduce((sum, item) => sum + (item.revenue || 0), 0);
    const occupancyRate = data.totalSpots ? Math.round((data.occupiedSpots / data.totalSpots) * 100) : 0;

    setNode(findCardValue("Total Revenue"), money(totalRevenue));
    setNode(findCardValue("Active Tickets"), data.activeTickets);
    setNode(findCardValue("Occupied Spots"), data.occupiedSpots);
    setNode(findCardValue("Available Spots"), data.availableSpots);

    const loadText = Array.from(document.querySelectorAll("span")).find((node) =>
      node.textContent.includes("Facility Load")
    );
    if (loadText) loadText.textContent = `${occupancyRate}% Facility Load`;
    const loadBar = document.querySelector(".bg-secondary-container.h-full");
    if (loadBar) loadBar.style.width = `${occupancyRate}%`;

    renderRevenueBars(data.dailyRevenueLast7Days || []);
    renderVehicleBreakdown(data.vehicleTypeBreakdown || []);
    renderHourlyOccupancy(data.occupancyByHourToday || []);
    renderActivityTable(data.recentActivity || []);
  }

  function setNode(node, value) {
    if (node) node.textContent = value;
  }

  function renderRevenueBars(items) {
    const chart = Array.from(document.querySelectorAll("h4")).find((h) => h.textContent.includes("7-Day Revenue"))?.closest("div.rounded-xl");
    if (!chart) return;
    const bars = chart.querySelectorAll(".h-64 > div[class*='flex-1']");
    const max = Math.max(...items.map((item) => item.revenue || 0), 1);
    bars.forEach((bar, index) => {
      const item = items[index];
      const pct = item ? Math.max(6, Math.round(((item.revenue || 0) / max) * 100)) : 6;
      bar.style.height = `${pct}%`;
      bar.title = item ? `${item.date}: ${money(item.revenue)}` : "";
    });
  }

  function renderVehicleBreakdown(items) {
    const total = items.reduce((sum, item) => sum + (item.count || 0), 0);
    const totalNode = Array.from(document.querySelectorAll("span")).find((node) => node.textContent.trim() === "1.2k");
    if (totalNode) totalNode.textContent = total;
    const rows = Array.from(document.querySelectorAll("h4")).find((h) => h.textContent.includes("Vehicle Breakdown"))?.closest("div.rounded-xl")?.querySelector(".mt-8");
    if (!rows) return;
    rows.innerHTML = items.map((item) => {
      const pct = total ? Math.round((item.count / total) * 100) : 0;
      return `<div class="flex justify-between items-center text-xs">
        <span class="text-white/70">${item.vehicleType}</span>
        <span class="font-bold">${pct}%</span>
      </div>`;
    }).join("");
  }

  function renderHourlyOccupancy(items) {
    const section = Array.from(document.querySelectorAll("h4")).find((h) => h.textContent.includes("Hourly Occupancy"))?.closest("section");
    if (!section) return;
    const bars = section.querySelectorAll(".h-48 > div[class*='flex-1']");
    bars.forEach((bar, index) => {
      const item = items[index];
      const pct = item ? Math.max(4, Math.round(item.occupancyPercentage || 0)) : 4;
      bar.style.height = `${pct}%`;
      bar.classList.toggle("bg-secondary-container", pct >= 70);
      bar.title = item ? `${item.hour}:00 - ${item.occupancyPercentage}%` : "";
    });
  }

  function renderActivityTable(items) {
    const tbody = document.querySelector("tbody.text-sm");
    if (!tbody) return;
    tbody.innerHTML = items.map((item) => `<tr class="hover:bg-surface-bright border-b border-outline-variant/10">
      <td class="px-6 py-5">${item.action || "--"}</td>
      <td class="px-6 py-5 text-on-surface-variant">${item.username || "--"}</td>
      <td class="px-6 py-5 text-on-surface-variant">${item.timestamp || "--"}</td>
      <td class="px-6 py-5 text-on-surface-variant">${item.details || "--"}</td>
      <td class="px-6 py-5"><span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-[10px] font-bold bg-green-100 text-green-700 uppercase">Logged</span></td>
    </tr>`).join("");
  }

  async function initTickets() {
    const tickets = await api("/park/tickets");
    renderTickets(tickets);
    const search = document.querySelector("input[placeholder*='Search']");
    if (search) {
      search.addEventListener("input", () => {
        const query = search.value.toLowerCase();
        renderTickets(tickets.filter((ticket) =>
          String(ticket.ticketId).includes(query) ||
          (ticket.licensePlate || "").toLowerCase().includes(query) ||
          (ticket.spotNumber || "").toLowerCase().includes(query)
        ));
      });
    }
  }

  function renderTickets(tickets) {
    const grid = document.querySelector(".grid.grid-cols-1.lg\\:grid-cols-2.xl\\:grid-cols-3");
    if (!grid) return;
    grid.innerHTML = tickets.map(ticketCard).join("") || emptyCard("No tickets found");
    grid.querySelectorAll("[data-exit-ticket]").forEach((button) => {
      button.addEventListener("click", async () => {
        await api(`/park/exit/${button.dataset.exitTicket}`, { method: "POST" });
        toast("Ticket closed.");
        initTickets();
      });
    });
  }

  function ticketCard(ticket) {
    const active = ticket.status === "ACTIVE";
    return `<div class="group bg-surface-container-lowest p-6 rounded-xl shadow-sm hover:shadow-2xl transition-all duration-300 relative overflow-hidden flex flex-col gap-6">
      <div class="absolute top-0 right-0 p-4"><span class="px-3 py-1 ${active ? "bg-secondary-fixed text-on-secondary-fixed-variant" : "bg-surface-variant text-on-surface-variant"} text-xs font-black rounded-full uppercase tracking-widest">${ticket.status}</span></div>
      <div class="flex items-start gap-4"><div class="w-12 h-12 rounded-lg bg-secondary/10 flex items-center justify-center text-secondary"><span class="material-symbols-outlined text-3xl">confirmation_number</span></div><div><p class="text-xs font-bold text-outline uppercase tracking-wider">Ticket ID</p><h3 class="text-xl font-black text-primary">#${ticket.ticketId}</h3></div></div>
      <div class="grid grid-cols-2 gap-y-4">
        <div><p class="text-xs font-semibold text-on-surface-variant mb-1">Vehicle</p><p class="font-bold text-primary">${ticket.licensePlate}</p></div>
        <div><p class="text-xs font-semibold text-on-surface-variant mb-1">Spot</p><p class="font-bold text-primary">${ticket.spotNumber}</p></div>
        <div><p class="text-xs font-semibold text-on-surface-variant mb-1">In Time</p><p class="font-bold text-primary">${formatDateTime(ticket.entryTime)}</p></div>
        <div><p class="text-xs font-semibold text-on-surface-variant mb-1">Duration</p><p class="font-bold text-primary">${formatDurationFromTicket(ticket)}</p></div>
      </div>
      <div class="mt-auto pt-6 border-t border-outline-variant/20 flex items-center justify-between">
        <div><p class="text-xs font-semibold text-on-surface-variant">${active ? "Current Fee" : "Fee Paid"}</p><p class="text-2xl font-black text-primary">${money(ticket.fee)}</p></div>
        ${active ? `<button data-exit-ticket="${ticket.ticketId}" class="px-3 py-1 bg-error text-white text-[10px] font-bold rounded uppercase">Exit</button>` : `<span class="text-[10px] font-bold uppercase">Closed</span>`}
      </div>
    </div>`;
  }

  function emptyCard(message) {
    return `<div class="bg-surface-container-lowest p-6 rounded-xl shadow-sm">${message}</div>`;
  }

  async function initReservations() {
    wireVehicleButtons();
    await renderReservations();
    const confirm = Array.from(document.querySelectorAll("button")).find((button) =>
      button.textContent.includes("Confirm Reservation")
    );
    if (confirm) {
      confirm.addEventListener("click", async () => {
        const date = document.querySelector("input[type='date']")?.value;
        const time = document.querySelector("input[type='time']")?.value;
        const licensePlate = window.prompt("Enter license plate for this reservation:");
        if (!date || !time || !licensePlate) {
          toast("Date, time, and license plate are required.");
          return;
        }
        await api("/reserve", {
          method: "POST",
          body: JSON.stringify({
            licensePlate,
            vehicleType: state.selectedVehicleType,
            reservedFrom: `${date}T${time}:00`,
          }),
        });
        toast("Reservation created.");
        await renderReservations();
      });
    }
  }

  function wireVehicleButtons() {
    const vehicleMap = { Bike: "BIKE", Car: "CAR", SUV: "SUV", EV: "EV" };
    document.querySelectorAll("button").forEach((button) => {
      const label = button.textContent.trim();
      if (vehicleMap[label]) {
        button.addEventListener("click", () => {
          state.selectedVehicleType = vehicleMap[label];
          toast(`${label} selected.`);
        });
      }
    });
  }

  async function renderReservations() {
    const reservations = await api("/reserve");
    const tbody = document.querySelector("tbody.divide-y");
    if (!tbody) return;
    tbody.innerHTML = reservations.map((reservation) => `<tr class="hover:bg-surface-bright transition-colors">
      <td class="px-8 py-6"><p class="font-bold text-on-surface">#${reservation.reservationId}</p><p class="text-[10px] text-on-surface-variant">${reservation.licensePlate}</p></td>
      <td class="px-8 py-6"><p class="font-bold text-on-surface">Central Plaza</p><p class="text-sm text-secondary font-medium">Spot ${reservation.spotNumber} (${reservation.vehicleType})</p></td>
      <td class="px-8 py-6"><p class="text-sm font-medium">${formatDateTime(reservation.reservedFrom)}</p><p class="text-sm text-on-surface-variant">Expires ${formatDateTime(reservation.expiresAt)}</p></td>
      <td class="px-8 py-6"><span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-bold bg-secondary-fixed text-on-secondary-fixed">${reservation.status}</span></td>
      <td class="px-8 py-6 text-right">${reservation.status === "ACTIVE" ? `<button data-checkin="${reservation.reservationId}" class="px-3 py-2 text-xs font-bold text-secondary border border-secondary rounded-lg mr-2">Check in</button><button data-cancel="${reservation.reservationId}" class="px-4 py-2 text-xs font-bold text-error border border-error rounded-lg">Cancel</button>` : ""}</td>
    </tr>`).join("");

    tbody.querySelectorAll("[data-cancel]").forEach((button) => button.addEventListener("click", async () => {
      await api(`/reserve/${button.dataset.cancel}/cancel`, { method: "DELETE" });
      toast("Reservation cancelled.");
      renderReservations();
    }));
    tbody.querySelectorAll("[data-checkin]").forEach((button) => button.addEventListener("click", async () => {
      await api(`/reserve/${button.dataset.checkin}/checkin`, { method: "POST" });
      toast("Reservation checked in.");
      renderReservations();
    }));
  }

  async function initAdmin() {
    if (state.role !== "ADMIN") {
      toast("Admin access required.");
      return;
    }
    await Promise.all([renderAdminSpots(), renderAdminPricing(), renderAdminUsers(), renderAuditLogs()]);
    const addSpot = Array.from(document.querySelectorAll("button")).find((button) => button.textContent.includes("Allocate New Spot"));
    if (addSpot) addSpot.addEventListener("click", addAdminSpot);
  }

  async function renderAdminSpots() {
    const spots = await api("/admin/spots");
    const tbody = Array.from(document.querySelectorAll("tbody")).find((body) => body.closest("table")?.textContent.includes("Spot ID"));
    if (!tbody) return;
    tbody.innerHTML = spots.map((spot) => `<tr class="hover:bg-surface-bright transition-colors">
      <td class="px-8 py-6 font-bold text-primary">${spot.spotNumber}</td>
      <td class="px-8 py-6 text-on-surface-variant">Main Facility</td>
      <td class="px-8 py-6"><span class="inline-flex items-center px-3 py-1 rounded-full text-xs font-bold bg-surface-container-high text-on-surface-variant">${spot.status}</span></td>
      <td class="px-8 py-6 text-on-surface-variant">${spot.type}</td>
      <td class="px-8 py-6 text-right space-x-2">
        <button data-spot-status="${spot.id}" class="p-2 text-on-surface-variant hover:text-secondary">status</button>
        <button data-spot-delete="${spot.id}" class="p-2 text-on-surface-variant hover:text-error">delete</button>
      </td>
    </tr>`).join("");
    tbody.querySelectorAll("[data-spot-status]").forEach((button) => button.addEventListener("click", async () => {
      const status = window.prompt("Status: AVAILABLE, DISABLED, MAINTENANCE", "AVAILABLE");
      if (!status) return;
      await api(`/admin/spots/${button.dataset.spotStatus}/status`, { method: "PUT", body: JSON.stringify({ status }) });
      renderAdminSpots();
    }));
    tbody.querySelectorAll("[data-spot-delete]").forEach((button) => button.addEventListener("click", async () => {
      if (!window.confirm("Delete this spot?")) return;
      await api(`/admin/spots/${button.dataset.spotDelete}`, { method: "DELETE" });
      renderAdminSpots();
    }));
  }

  async function addAdminSpot() {
    const spotNumber = window.prompt("Spot number:");
    const type = window.prompt("Vehicle type: BIKE, CAR, SUV, EV", "CAR");
    if (!spotNumber || !type) return;
    await api("/admin/spots", {
      method: "POST",
      body: JSON.stringify({ spotNumber, type, status: "AVAILABLE" }),
    });
    renderAdminSpots();
  }

  async function renderAdminPricing() {
    const pricing = await api("/admin/pricing");
    const container = Array.from(document.querySelectorAll("h3")).find((h) => h.textContent.includes("Dynamic Pricing"))?.parentElement?.nextElementSibling;
    if (!container) return;
    container.innerHTML = pricing.map((rule) => `<div class="bg-surface-container-lowest p-6 rounded-xl custom-shadow">
      <h4 class="font-bold text-lg mb-1">${rule.vehicleType}</h4>
      <p class="text-on-surface-variant text-sm mb-6">${rule.gracePeriodMinutes} min grace, ${rule.peakMultiplier}x peak</p>
      <div class="flex items-baseline gap-1 mb-8"><span class="text-2xl font-black text-primary">${money(rule.hourlyRate)}</span><span class="text-on-surface-variant text-xs font-medium">/ hour</span></div>
      <button data-rate="${rule.vehicleType}" class="w-full py-3 rounded-lg bg-surface-container-high text-primary font-bold text-sm">Adjust Rate</button>
    </div>`).join("");
    container.querySelectorAll("[data-rate]").forEach((button) => button.addEventListener("click", async () => {
      const rule = pricing.find((item) => item.vehicleType === button.dataset.rate);
      const hourlyRate = Number(window.prompt("Hourly rate:", rule.hourlyRate));
      if (!hourlyRate) return;
      await api(`/admin/pricing/${rule.vehicleType}`, { method: "PUT", body: JSON.stringify({ ...rule, hourlyRate }) });
      renderAdminPricing();
    }));
  }

  async function renderAdminUsers() {
    const users = await api("/admin/users");
    const container = Array.from(document.querySelectorAll("h3")).find((h) => h.textContent.includes("Authorized Personnel"))?.nextElementSibling;
    if (!container) return;
    container.innerHTML = users.map((user) => `<div class="flex items-center justify-between p-4 bg-surface-bright rounded-lg">
      <div><p class="font-bold text-primary">${user.username}</p><p class="text-xs text-on-surface-variant">User #${user.id}</p></div>
      <button data-user-role="${user.id}" class="px-3 py-1 rounded-full text-xs font-bold bg-primary-fixed text-on-primary-fixed">${user.role}</button>
    </div>`).join("");
    container.querySelectorAll("[data-user-role]").forEach((button) => button.addEventListener("click", async () => {
      const role = window.prompt("Role: ADMIN or OPERATOR", button.textContent.trim());
      if (!role) return;
      await api(`/admin/users/${button.dataset.userRole}/role`, { method: "PUT", body: JSON.stringify({ role }) });
      renderAdminUsers();
    }));
  }

  async function renderAuditLogs() {
    const logs = await api("/admin/audit-logs");
    const container = Array.from(document.querySelectorAll("h3")).find((h) => h.textContent.includes("System Audit Logs"))?.parentElement?.nextElementSibling;
    if (!container) return;
    container.innerHTML = logs.slice(0, 8).map((log) => `<div class="border-l-4 border-secondary pl-4 py-2">
      <p class="text-sm font-bold text-primary">${log.action}</p>
      <p class="text-xs text-on-surface-variant mb-1">${log.details || ""}</p>
      <div class="flex items-center justify-between"><span class="text-[10px] font-bold uppercase tracking-wider">${log.createdAt || ""}</span><span class="text-[10px] font-bold px-2 py-0.5 bg-secondary-fixed text-on-secondary-fixed rounded">${log.username || ""}</span></div>
    </div>`).join("");
  }

  async function initSpotMap() {
    const [dashboard, spots] = await Promise.all([api("/park/dashboard"), api("/park/spots")]);
    renderSpotGrid(spots);
    setNode(findCardValue("Available"), dashboard.availableSpots);
    setNode(findCardValue("Reserved"), (await api("/reserve")).filter((item) => item.status === "ACTIVE").length);
    const pct = dashboard.totalSpots ? Math.round((dashboard.occupiedSpots / dashboard.totalSpots) * 100) : 0;
    const pctNode = Array.from(document.querySelectorAll("span")).find((node) => node.textContent.includes("%"));
    if (pctNode) pctNode.textContent = `${pct}%`;
  }

  function renderSpotGrid(spots) {
    const grid = document.querySelector(".grid.grid-cols-4.md\\:grid-cols-6.lg\\:grid-cols-8");
    if (!grid) return;
    grid.innerHTML = spots.map((spot) => {
      const palette = spot.status === "AVAILABLE"
        ? { bg: "#dcfce7", border: "#bbf7d0", text: "#15803d" }
        : spot.status === "OCCUPIED"
          ? { bg: "#fee2e2", border: "#fecaca", text: "#b91c1c" }
          : { bg: "#fef3c7", border: "#fde68a", text: "#b45309" };
      return `<div title="${spot.type} ${spot.status}" style="background:${palette.bg};border-color:${palette.border}" class="border-2 aspect-square rounded-2xl flex items-center justify-center relative group cursor-pointer hover:scale-105 transition-transform">
        <span style="color:${palette.text}" class="text-xs font-bold">${spot.spotNumber}</span>
      </div>`;
    }).join("");
  }
})();
