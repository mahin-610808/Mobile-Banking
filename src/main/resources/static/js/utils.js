// API Helper
async function apiCall(endpoint, method = 'GET', data = null) {
    const token = localStorage.getItem('bkash_token');
    const options = {
        method: method,
        headers: {
            'Content-Type': 'application/json',
        }
    };

    if (token) {
        options.headers['Authorization'] = `Bearer ${token}`;
    }

    if (data) {
        options.body = JSON.stringify(data);
    }

    try {
        const response = await fetch(`/api${endpoint}`, options);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || 'Request failed');
        }

        return result;
    } catch (error) {
        throw error;
    }
}

// Show Message
function showMessage(message, type = 'success', elementId = 'message') {
    const msgDiv = document.getElementById(elementId);
    if (!msgDiv) return;

    msgDiv.textContent = message;
    msgDiv.className = `message-container show ${type}`;

    clearTimeout(msgDiv._timeout);
    msgDiv._timeout = setTimeout(() => {
        msgDiv.className = 'message-container';
    }, 5000);
}

// Get Current User
function getCurrentUser() {
    try {
        const user = localStorage.getItem('bkash_user');
        return user ? JSON.parse(user) : null;
    } catch {
        return null;
    }
}

// Update Balance
function updateBalanceUI(balance) {
    document.querySelectorAll('#balance, #navBalance').forEach(el => {
        if (el) el.textContent = balance.toFixed(2);
    });
}

// Format Date
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-BD', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Check Auth
function checkAuth() {
    const token = localStorage.getItem('bkash_token');
    if (!token) {
        window.location.href = '/';
        return false;
    }
    return true;
}

// Logout
function logout() {
    localStorage.removeItem('bkash_token');
    localStorage.removeItem('bkash_user');
    window.location.href = '/';
}