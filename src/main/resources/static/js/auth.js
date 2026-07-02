// Sign In
async function handleSignIn() {
    const phone = document.getElementById('signinPhone').value.trim();
    const pin = document.getElementById('signinPin').value.trim();

    if (!phone || !pin) {
        showMessage('Please enter phone and PIN', 'error', 'authMessage');
        return;
    }

    try {
        const result = await apiCall('/auth/signin', 'POST', {
            phoneNumber: phone,
            pin: pin
        });

        // টোকেন ও ইউজার ডেটা সেভ করুন
        localStorage.setItem('bkash_token', result.token);
        localStorage.setItem('bkash_user', JSON.stringify(result.user));

        window.location.href = '/dashboard.html';
    } catch (error) {
        showMessage(error.message, 'error', 'authMessage');
    }
}

// Sign Up
async function handleSignUp() {
    const data = {
        phoneNumber: document.getElementById('signupPhone').value.trim(),
        email: document.getElementById('signupEmail').value.trim(),
        fullName: document.getElementById('signupName').value.trim(),
        pin: document.getElementById('signupPin').value.trim()
    };

    if (!data.phoneNumber || !data.fullName || !data.pin) {
        showMessage('Please fill in all required fields', 'error', 'signupMessage');
        return;
    }

    try {
        await apiCall('/auth/signup', 'POST', data);
        showMessage('Registration successful! Please sign in.', 'success', 'signupMessage');
        setTimeout(() => showSignIn(), 2000);
    } catch (error) {
        showMessage(error.message, 'error', 'signupMessage');
    }
}

// Switch Forms
function showSignIn() {
    document.getElementById('signinForm').classList.add('active');
    document.getElementById('signupForm').classList.remove('active');
}

function showSignUp() {
    document.getElementById('signinForm').classList.remove('active');
    document.getElementById('signupForm').classList.add('active');
}

// ✅ apiCall ফাংশন
async function apiCall(endpoint, method, data) {
    const url = `/api${endpoint}`;
    const options = {
        method: method,
        headers: {
            'Content-Type': 'application/json'
        }
    };

    // টোকেন যোগ করুন (যদি থাকে)
    const token = localStorage.getItem('bkash_token');
    if (token) {
        options.headers['Authorization'] = `Bearer ${token}`;
    }

    if (data) {
        options.body = JSON.stringify(data);
    }

    try {
        const response = await fetch(url, options);

        // আগে টেক্সট আকারে নিন
        const text = await response.text();

        // খালি রেসপন্স চেক করুন
        if (!text) {
            throw new Error('Server returned empty response');
        }

        // JSON পার্স করুন
        let result;
        try {
            result = JSON.parse(text);
        } catch (e) {
            console.error('Invalid JSON:', text);
            throw new Error('Invalid response from server');
        }

        // 403 বা 401 আসলে লগআউট করুন
        if (response.status === 401 || response.status === 403) {
            localStorage.removeItem('bkash_token');
            localStorage.removeItem('bkash_user');
            window.location.href = '/';
            throw new Error('Session expired. Please login again.');
        }

        if (!response.ok) {
            throw new Error(result.message || 'Request failed');
        }

        return result;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// ✅ টোকেন এক্সপায়ার চেক করার ফাংশন
function isTokenExpired() {
    const token = localStorage.getItem('bkash_token');
    if (!token) return true;

    try {
        // JWT থেকে payload বের করা
        const payload = JSON.parse(atob(token.split('.')[1]));
        const expiryTime = payload.exp * 1000; // মিলিসেকেন্ডে কনভার্ট
        return Date.now() >= expiryTime;
    } catch (e) {
        return true;
    }
}

// ✅ Browser রিফ্রেশ করলে টোকেন চেক করুন - এই কোডটি এখানে যোগ করুন
document.addEventListener('DOMContentLoaded', function() {
    // index.html পেজে চেক করবেন না (লগইন পেজ)
    if (window.location.pathname.includes('index.html')) {
        return;
    }

    if (isTokenExpired()) {
        localStorage.removeItem('bkash_token');
        localStorage.removeItem('bkash_user');
        window.location.href = '/';
    }
});