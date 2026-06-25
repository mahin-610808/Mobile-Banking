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

        // ✅ এই লাইন দুইটা পরিবর্তন করুন
        localStorage.setItem('token', result.token);  // bkash_token → token
        localStorage.setItem('userData', JSON.stringify(result.user));  // bkash_user → userData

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

// ✅ Logout ফাংশন যোগ করুন (সব পেজে কাজ করবে)
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('userData');
    window.location.href = '/index.html';
}

// ✅ apiCall ফাংশন (যদি না থাকে)
async function apiCall(endpoint, method, data) {
    const url = `/api${endpoint}`;
    const options = {
        method: method,
        headers: {
            'Content-Type': 'application/json'
        }
    };

    if (data) {
        options.body = JSON.stringify(data);
    }

    const response = await fetch(url, options);
    const result = await response.json();

    if (!response.ok) {
        throw new Error(result.message || 'Something went wrong');
    }

    return result;
}