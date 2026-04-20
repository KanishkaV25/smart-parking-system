// Use same origin so it works when deployed (UI and API on same host)
const API_URL = typeof window !== 'undefined' && window.location.origin ? window.location.origin : 'http://localhost:9090';

// State
let token = localStorage.getItem('jwt_token');
let userRole = localStorage.getItem('user_role');
let refreshInterval = null;
let charts = {};
let lastStats = null; // Latest dashboard stats for chart updates

// DOM Elements
const loginView = document.getElementById('login-view');
const dashboardView = document.getElementById('dashboard-view');
const loginForm = document.getElementById('login-form');
const signupForm = document.getElementById('signup-form');
const logoutBtn = document.getElementById('logout-btn');
const parkForm = document.getElementById('park-form');
const exitForm = document.getElementById('exit-form');

// Initialization
document.addEventListener('DOMContentLoaded', () => {
    if (token) {
        showDashboard();
    } else {
        showLogin();
    }

    setupAuthTabs();
    setupPasswordToggles();
    setupPasswordStrength();
    setupNavigation();
    setupThemeToggle();
    setupSearch();
});

// ========== TOAST NOTIFICATIONS ==========
function showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;

    const icon = type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ';

    toast.innerHTML = `
        <div class="toast-icon">${icon}</div>
        <div class="toast-message">${message}</div>
    `;

    container.appendChild(toast);

    setTimeout(() => {
        toast.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

// ========== AUTH TABS ==========
function setupAuthTabs() {
    const tabs = document.querySelectorAll('.auth-tab');
    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            const targetTab = tab.getAttribute('data-tab');

            tabs.forEach(t => t.classList.remove('active'));
            tab.classList.add('active');

            document.querySelectorAll('.auth-form').forEach(form => {
                form.classList.remove('active');
            });

            if (targetTab === 'login') {
                loginForm.classList.add('active');
            } else {
                signupForm.classList.add('active');
            }
        });
    });
}

// ========== PASSWORD TOGGLES ==========
function setupPasswordToggles() {
    document.querySelectorAll('.toggle-password').forEach(btn => {
        btn.addEventListener('click', () => {
            const input = btn.previousElementSibling;
            if (input.type === 'password') {
                input.type = 'text';
                btn.textContent = '🙈';
            } else {
                input.type = 'password';
                btn.textContent = '👁️';
            }
        });
    });
}

// ========== PASSWORD STRENGTH ==========
function setupPasswordStrength() {
    const signupPassword = document.getElementById('signup-password');
    if (signupPassword) {
        signupPassword.addEventListener('input', (e) => {
            const password = e.target.value;
            const strengthBar = document.querySelector('.strength-bar');
            const strengthText = document.querySelector('.strength-text');

            let strength = 0;
            if (password.length >= 8) strength++;
            if (/[a-z]/.test(password) && /[A-Z]/.test(password)) strength++;
            if (/\d/.test(password)) strength++;
            if (/[^a-zA-Z0-9]/.test(password)) strength++;

            strengthBar.className = 'strength-bar';
            if (strength <= 1) {
                strengthBar.classList.add('weak');
                strengthText.textContent = 'Weak password';
            } else if (strength <= 2) {
                strengthBar.classList.add('medium');
                strengthText.textContent = 'Medium password';
            } else {
                strengthBar.classList.add('strong');
                strengthText.textContent = 'Strong password';
            }
        });
    }
}

// ========== NAVIGATION ==========
function setupNavigation() {
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', () => {
            const page = item.getAttribute('data-page');
            switchPage(page);
        });
    });
}

function showLogin() {
    loginView.classList.remove('d-none');
    dashboardView.classList.add('d-none');
    if (refreshInterval) {
        clearInterval(refreshInterval);
    }
}

function showDashboard() {
    loginView.classList.add('d-none');
    dashboardView.classList.remove('d-none');

    const username = localStorage.getItem('username') || 'Admin';
    document.getElementById('user-display').innerText = username;
    document.getElementById('user-initial').innerText = username.charAt(0).toUpperCase();

    // Load stats first, then init charts so they show real data
    fetchStats().then(() => initializeCharts());
    switchPage('overview');

    // Real-time updates: refresh stats (and charts) every 5 seconds
    if (refreshInterval) clearInterval(refreshInterval);
    refreshInterval = setInterval(() => fetchStats(), 5000);
}

function switchPage(pageName) {
    // Update nav items
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
        if (item.getAttribute('data-page') === pageName) {
            item.classList.add('active');
        }
    });

    // Update pages
    document.querySelectorAll('.page-content').forEach(page => {
        page.classList.remove('active');
    });
    document.getElementById(`page-${pageName}`).classList.add('active');

    // Update page title
    const titles = {
        'overview': { title: 'Dashboard', subtitle: 'Real-time parking analytics' },
        'operations': { title: 'Operations', subtitle: 'Manage vehicle entry and exit' },
        'reports': { title: 'Reports', subtitle: 'Analytics and insights' },
        'settings': { title: 'Settings', subtitle: 'System configuration' }
    };

    const pageInfo = titles[pageName];
    document.getElementById('page-title').innerText = pageInfo.title;
    document.getElementById('page-subtitle').innerText = pageInfo.subtitle + ' ● LIVE';
}

// ========== THEME TOGGLE ==========
function setupThemeToggle() {
    const themeToggle = document.getElementById('theme-toggle');
    const savedTheme = localStorage.getItem('theme') || 'dark';

    document.body.className = `${savedTheme}-theme`;
    updateThemeIcon(savedTheme);

    themeToggle.addEventListener('click', () => {
        const currentTheme = document.body.classList.contains('dark-theme') ? 'dark' : 'light';
        const newTheme = currentTheme === 'dark' ? 'light' : 'dark';

        document.body.className = `${newTheme}-theme`;
        localStorage.setItem('theme', newTheme);
        updateThemeIcon(newTheme);

        // Update charts with new theme
        if (charts.occupancy) {
            updateChartTheme();
        }

        showToast(`Switched to ${newTheme} mode`, 'success');
    });
}

function updateThemeIcon(theme) {
    const sunIcon = document.querySelector('.sun-icon');
    const moonIcon = document.querySelector('.moon-icon');

    if (theme === 'dark') {
        sunIcon.classList.remove('d-none');
        moonIcon.classList.add('d-none');
    } else {
        sunIcon.classList.add('d-none');
        moonIcon.classList.remove('d-none');
    }
}

// ========== SEARCH ==========
function setupSearch() {
    const searchInput = document.getElementById('global-search');
    searchInput.addEventListener('input', (e) => {
        const query = e.target.value.toLowerCase();
        // This would filter activity items or parking records
        // For now, just show a toast when searching
        if (query.length > 2) {
            console.log('Searching for:', query);
        }
    });
}

// ========== CHARTS ==========
function initializeCharts() {
    const isDark = document.body.classList.contains('dark-theme');
    const textColor = isDark ? '#a0a0a0' : '#666666';
    const gridColor = isDark ? '#2a2a2a' : '#e0e0e0';

    // Occupancy Chart (doughnut: Available vs Occupied – updates with real API data)
    const occupancyCtx = document.getElementById('occupancyChart');
    if (occupancyCtx) {
        charts.occupancy = new Chart(occupancyCtx, {
            type: 'line',
            data: {
                labels: getHourlyOccupancyLabels(),
                datasets: [{
                    label: 'Occupancy %',
                    data: getHourlyOccupancyValues(),
                    borderColor: '#f5a623',
                    backgroundColor: 'rgba(245, 166, 35, 0.18)',
                    fill: true,
                    tension: 0.35,
                    pointRadius: 2,
                    borderWidth: 2
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                plugins: {
                    legend: {
                        labels: { color: textColor }
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        max: 100,
                        ticks: { color: textColor },
                        grid: { color: gridColor }
                    },
                    x: {
                        ticks: { color: textColor },
                        grid: { display: false }
                    }
                }
            }
        });
    }

    // Vehicle Distribution Chart
    const vehicleCtx = document.getElementById('vehicleChart');
    if (vehicleCtx) {
        charts.vehicle = new Chart(vehicleCtx, {
            type: 'doughnut',
            data: {
                labels: getVehicleBreakdownLabels(),
                datasets: [{
                    data: getVehicleBreakdownValues(),
                    backgroundColor: ['#10b981', '#f5a623', '#ef4444', '#3b82f6'],
                    borderWidth: 0
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { color: textColor, padding: 15 }
                    }
                }
            }
        });
    }

    // Revenue Chart (Today's revenue from API – updates when data changes)
    const revenueCtx = document.getElementById('revenueChart');
    if (revenueCtx) {
        charts.revenue = new Chart(revenueCtx, {
            type: 'bar',
            data: {
                labels: getRevenueLabels(),
                datasets: [{
                    label: 'Revenue ($)',
                    data: getRevenueValues(),
                    backgroundColor: '#ffd700',
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                plugins: {
                    legend: {
                        labels: { color: textColor }
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: { color: textColor },
                        grid: { color: gridColor }
                    },
                    x: {
                        ticks: { color: textColor },
                        grid: { display: false }
                    }
                }
            }
        });
    }
}

function updateCharts() {
    if (!lastStats) return;
    if (charts.occupancy && charts.occupancy.data && charts.occupancy.data.datasets[0]) {
        charts.occupancy.data.labels = getHourlyOccupancyLabels();
        charts.occupancy.data.datasets[0].data = getHourlyOccupancyValues();
        charts.occupancy.update('none');
    }
    if (charts.vehicle && charts.vehicle.data && charts.vehicle.data.datasets[0]) {
        charts.vehicle.data.labels = getVehicleBreakdownLabels();
        charts.vehicle.data.datasets[0].data = getVehicleBreakdownValues();
        charts.vehicle.update('none');
    }
    if (charts.revenue && charts.revenue.data && charts.revenue.data.datasets[0]) {
        charts.revenue.data.labels = getRevenueLabels();
        charts.revenue.data.datasets[0].data = getRevenueValues();
        charts.revenue.update('none');
    }
}

function getRevenueLabels() {
    return (lastStats?.dailyRevenueLast7Days || []).map(item => shortDateLabel(item.date));
}

function getRevenueValues() {
    return (lastStats?.dailyRevenueLast7Days || []).map(item => item.revenue || 0);
}

function getHourlyOccupancyLabels() {
    return (lastStats?.occupancyByHourToday || []).map(item => formatHour(item.hour));
}

function getHourlyOccupancyValues() {
    return (lastStats?.occupancyByHourToday || []).map(item => item.occupancyPercentage || 0);
}

function getVehicleBreakdownLabels() {
    return (lastStats?.vehicleTypeBreakdown || []).map(item => vehicleTypeLabel(item.vehicleType));
}

function getVehicleBreakdownValues() {
    return (lastStats?.vehicleTypeBreakdown || []).map(item => item.count || 0);
}

function shortDateLabel(dateText) {
    if (!dateText) return '';
    const date = new Date(`${dateText}T00:00:00`);
    return date.toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
}

function formatHour(hour) {
    const normalized = Number(hour || 0);
    const suffix = normalized >= 12 ? 'PM' : 'AM';
    const display = normalized % 12 === 0 ? 12 : normalized % 12;
    return `${display} ${suffix}`;
}

function vehicleTypeLabel(type) {
    const labels = { BIKE: 'Bikes', CAR: 'Cars', SUV: 'SUVs', EV: 'EVs' };
    return labels[type] || type;
}

function updateChartTheme() {
    const isDark = document.body.classList.contains('dark-theme');
    const textColor = isDark ? '#a0a0a0' : '#666666';
    const gridColor = isDark ? '#2a2a2a' : '#e0e0e0';

    Object.values(charts).forEach(chart => {
        if (chart.options.plugins.legend) {
            chart.options.plugins.legend.labels.color = textColor;
        }
        if (chart.options.scales) {
            if (chart.options.scales.y) {
                chart.options.scales.y.ticks.color = textColor;
                chart.options.scales.y.grid.color = gridColor;
            }
            if (chart.options.scales.x) {
                chart.options.scales.x.ticks.color = textColor;
                chart.options.scales.x.grid.color = gridColor;
            }
        }
        chart.update();
    });
}

// ========== LOGIN ==========
loginForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch(`${API_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (response.ok) {
            const data = await response.json();
            token = data.token;
            userRole = data.role;
            localStorage.setItem('jwt_token', token);
            localStorage.setItem('user_role', userRole);
            localStorage.setItem('username', username);

            showToast('Login successful! Welcome back.', 'success');
            setTimeout(() => showDashboard(), 500);
        } else {
            document.getElementById('login-error').innerText = 'Invalid credentials';
            document.getElementById('login-error').classList.remove('d-none');
            showToast('Invalid credentials', 'error');
        }
    } catch (error) {
        console.error('Login error', error);
        document.getElementById('login-error').innerText = 'Connection Error';
        document.getElementById('login-error').classList.remove('d-none');
        showToast('Connection error. Please try again.', 'error');
    }
});

// ========== SIGNUP ==========
signupForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('signup-username').value.trim();
    const password = document.getElementById('signup-password').value;
    const errorEl = document.getElementById('signup-error');

    if (!username || username.length < 3) {
        errorEl.textContent = 'Username must be at least 3 characters';
        errorEl.classList.remove('d-none');
        return;
    }
    if (!password || password.length < 6) {
        errorEl.textContent = 'Password must be at least 6 characters';
        errorEl.classList.remove('d-none');
        return;
    }

    errorEl.classList.add('d-none');
    errorEl.textContent = '';

    try {
        const response = await fetch(`${API_URL}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (response.ok) {
            showToast('Account created! You can log in now.', 'success');
            signupForm.reset();
            document.querySelector('.auth-tab[data-tab="login"]').click();
        } else {
            const data = await response.json().catch(() => ({}));
            const message = data.message || data.error || 'Signup failed. Try a different username.';
            errorEl.textContent = message;
            errorEl.classList.remove('d-none');
            showToast(message, 'error');
        }
    } catch (err) {
        errorEl.textContent = 'Network error. Please try again.';
        errorEl.classList.remove('d-none');
        showToast('Network error. Please try again.', 'error');
    }
});

// ========== LOGOUT ==========
logoutBtn.addEventListener('click', () => {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_role');
    localStorage.removeItem('username');
    token = null;
    showToast('Logged out successfully', 'success');
    setTimeout(() => showLogin(), 500);
});

// ========== FETCH STATS ==========
async function fetchStats() {
    if (!token) return;
    try {
        const response = await fetch(`${API_URL}/park/dashboard`, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (response.ok) {
            const data = await response.json();
            lastStats = data;
            document.getElementById('stat-total').innerText = data.totalSpots;
            document.getElementById('stat-available').innerText = data.availableSpots;
            document.getElementById('stat-occupied').innerText = data.occupiedSpots;
            document.getElementById('stat-revenue').innerText = '$' + (data.totalRevenueToday != null ? data.totalRevenueToday : 0);

            // Update trends
            const occupancyRate = data.totalSpots > 0 ? (data.occupiedSpots / data.totalSpots * 100).toFixed(0) : 0;
            document.getElementById('occupied-trend').innerText = `${occupancyRate}% full`;
            document.getElementById('available-trend').innerText = `${data.activeTickets || 0} active tickets`;
            updateAnalyticsCards(data);
            renderActivityFeed(data.recentActivity || []);
            updateCharts();
        } else if (response.status === 403) {
            logoutBtn.click();
        }
    } catch (e) {
        console.error(e);
    }
}

function updateAnalyticsCards(data) {
    const totalRevenue = (data.dailyRevenueLast7Days || []).reduce((sum, item) => sum + (item.revenue || 0), 0);
    const totalVehicles = (data.vehicleTypeBreakdown || []).reduce((sum, item) => sum + (item.count || 0), 0);
    const peak = (data.peakUsageHours || [])[0];

    setTextIfPresent('report-total-revenue', `$${totalRevenue.toFixed(2)}`);
    setTextIfPresent('report-total-vehicles', totalVehicles);
    setTextIfPresent('report-avg-duration', formatDuration(data.averageParkingDurationMinutes || 0));
    setTextIfPresent('report-peak-hour', peak ? formatHour(peak.hour) : 'N/A');
}

function setTextIfPresent(id, value) {
    const element = document.getElementById(id);
    if (element) {
        element.innerText = value;
    }
}

function formatDuration(minutes) {
    if (!minutes) return '0m';
    if (minutes < 60) return `${Math.round(minutes)}m`;
    const hours = Math.floor(minutes / 60);
    const mins = Math.round(minutes % 60);
    return mins > 0 ? `${hours}h ${mins}m` : `${hours}h`;
}

function renderActivityFeed(items) {
    const activityList = document.getElementById('activity-list');
    if (!activityList) return;

    if (!items.length) {
        activityList.innerHTML = `
            <div class="activity-item">
                <div class="activity-icon entry">E</div>
                <div class="activity-details">
                    <span class="activity-title">No recent activity</span>
                    <span class="activity-time">Start parking vehicles to see activity</span>
                </div>
            </div>
        `;
        return;
    }

    activityList.innerHTML = items.map(item => {
        const isExit = item.action === 'EXIT' || item.action === 'LOST_TICKET';
        const iconType = isExit ? 'exit' : 'entry';
        const iconText = isExit ? 'X' : 'E';
        return `
            <div class="activity-item">
                <div class="activity-icon ${iconType}">${iconText}</div>
                <div class="activity-details">
                    <span class="activity-title">${item.details || item.action}</span>
                    <span class="activity-time">${item.timestamp || item.username || ''}</span>
                </div>
            </div>
        `;
    }).join('');
}

// ========== ACTIVITY ==========
function addActivity(type, message, time) {
    const activityList = document.getElementById('activity-list');

    // Remove placeholder if exists
    if (activityList.children.length === 1 &&
        activityList.children[0].querySelector('.activity-title').innerText === 'No recent activity') {
        activityList.innerHTML = '';
    }

    const activityItem = document.createElement('div');
    activityItem.className = 'activity-item';
    activityItem.innerHTML = `
        <div class="activity-icon ${type}">${type === 'entry' ? 'E' : 'X'}</div>
        <div class="activity-details">
            <span class="activity-title">${message}</span>
            <span class="activity-time">${time}</span>
        </div>
    `;

    activityList.insertBefore(activityItem, activityList.firstChild);

    // Keep only last 5 activities
    while (activityList.children.length > 5) {
        activityList.removeChild(activityList.lastChild);
    }
}

// ========== PARK VEHICLE ==========
parkForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const licensePlate = document.getElementById('park-plate').value;
    const vehicleType = document.getElementById('park-type').value;
    const msgDiv = document.getElementById('park-message');

    try {
        const response = await fetch(`${API_URL}/park/entry`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ licensePlate, vehicleType })
        });

        const data = await response.json();
        if (response.ok) {
            msgDiv.innerHTML = `<div class="alert alert-success">Vehicle parked successfully!<br>Spot: ${data.spotNumber} | Ticket ID: ${data.ticketId}</div>`;
            parkForm.reset();
            fetchStats();

            showToast(`Vehicle ${licensePlate} parked at Spot ${data.spotNumber}`, 'success');

            // Add to activity
            const now = new Date().toLocaleTimeString();
            addActivity('entry', `${licensePlate} parked at Spot ${data.spotNumber}`, now);
        } else {
            msgDiv.innerHTML = `<div class="alert alert-danger">${data.message || data.error || 'Error parking vehicle'}</div>`;
            showToast(data.message || 'Error parking vehicle', 'error');
        }
    } catch (error) {
        msgDiv.innerHTML = `<div class="alert alert-danger">Network Error</div>`;
        showToast('Network error. Please try again.', 'error');
    }
});

// ========== EXIT VEHICLE ==========
exitForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const ticketId = document.getElementById('exit-ticket-id').value;
    const msgDiv = document.getElementById('exit-message');

    try {
        const response = await fetch(`${API_URL}/park/exit/${ticketId}`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        const data = await response.json();
        if (response.ok) {
            const breakdown = data.pricingBreakdown;
            const breakdownHtml = breakdown ? `
                <br>Duration: ${breakdown.totalMinutes ?? 0} minutes
                <br>Billable hours: ${breakdown.billableHours ?? 0}
                <br>Base amount: $${breakdown.baseAmount ?? 0}
                <br>Peak surcharge: $${breakdown.peakSurcharge ?? 0}
                <br>Daily cap applied: ${breakdown.dailyMaxApplied ? 'Yes' : 'No'}
            ` : '';
            msgDiv.innerHTML = `<div class="alert alert-success">Vehicle exited successfully!<br>Fee: $${data.fee}${breakdownHtml}</div>`;
            exitForm.reset();
            fetchStats();

            showToast(`Exit processed - Fee: $${data.fee}`, 'success');

            // Add to activity
            const now = new Date().toLocaleTimeString();
            addActivity('exit', `Ticket #${ticketId} processed - Fee: $${data.fee}`, now);
        } else {
            msgDiv.innerHTML = `<div class="alert alert-danger">${data.message || data.error || 'Error processing exit'}</div>`;
            showToast(data.message || 'Error processing exit', 'error');
        }
    } catch (error) {
        msgDiv.innerHTML = `<div class="alert alert-danger">Network Error</div>`;
        showToast('Network error. Please try again.', 'error');
    }
});
