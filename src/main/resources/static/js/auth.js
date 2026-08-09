// Sign In
async function handleSignIn() {
    const phone = document.getElementById('signinPhone').value.trim();
    const pin = document.getElementById('signinPin').value.trim();
    const loginType = document.querySelector('input[name="loginType"]:checked')?.value || 'USER';

    if (!phone || !pin) {
        showMessage('Please enter phone and PIN', 'error', 'authMessage');
        return;
    }

    try {
        const result = await apiCall('/auth/signin', 'POST', {
            phoneNumber: phone,
            pin: pin,
            userType: loginType  // ✅ User Type পাঠান
        });

        console.log('🔐 Login Response:', result);

        localStorage.setItem('bkash_token', result.token);
        localStorage.setItem('bkash_user', JSON.stringify(result.user));
        localStorage.setItem('user_type', result.userType || loginType);

        console.log('✅ User Type:', result.userType);

        if (result.userType === 'AGENT') {
            window.location.href = '/agent-dashboard.html';
        } else {
            window.location.href = '/dashboard.html';
        }
    } catch (error) {
        showMessage(error.message, 'error', 'authMessage');
    }
}

// Sign Up
async function handleSignUp() {
    const userType = document.querySelector('input[name="userType"]:checked')?.value || 'USER';

    const data = {
        phoneNumber: document.getElementById('signupPhone').value.trim(),
        email: document.getElementById('signupEmail').value.trim(),
        fullName: document.getElementById('signupName').value.trim(),
        pin: document.getElementById('signupPin').value.trim(),
        userType: userType
    };

    if (!data.email) {
        showMessage('Email is required', 'error', 'signupMessage');
        return;
    }

    if (userType === 'AGENT') {
        data.businessName = document.getElementById('businessName').value.trim();
        data.nidNumber = document.getElementById('nidNumber').value.trim();

        if (!data.businessName || !data.nidNumber) {
            showMessage('Business name and NID are required for Agent', 'error', 'signupMessage');
            return;
        }
    }

    if (!data.phoneNumber || !data.fullName || !data.pin) {
        showMessage('Please fill in all required fields', 'error', 'signupMessage');
        return;
    }

    try {
        const result = await apiCall('/auth/signup', 'POST', data);
        showMessage(result.message || 'Registration successful!', 'success', 'signupMessage');
        setTimeout(() => showSignIn(), 2000);
    } catch (error) {
        showMessage(error.message, 'error', 'signupMessage');
    }
}

function showSignIn() {
    document.getElementById('signinForm').classList.add('active');
    document.getElementById('signupForm').classList.remove('active');
}

function showSignUp() {
    document.getElementById('signinForm').classList.remove('active');
    document.getElementById('signupForm').classList.add('active');
}

// ✅ API Call Function
async function apiCall(endpoint, method, data) {
    const url = `/api${endpoint}`;
    const options = {
        method: method,
        headers: {
            'Content-Type': 'application/json'
        }
    };

    const token = localStorage.getItem('bkash_token');
    console.log('📤 Token in apiCall:', token ? token.substring(0, 30) + '...' : 'No Token');

    if (token) {
        options.headers['Authorization'] = `Bearer ${token}`;
        console.log('📤 Authorization Header set');
    } else {
        console.warn('⚠️ No token found in localStorage!');
    }

    if (data) {
        options.body = JSON.stringify(data);
        console.log('📤 Request Body:', data);
    }

    try {
        console.log('📤 Sending request to:', url);
        const response = await fetch(url, options);
        const text = await response.text();

        console.log('📥 Response Status:', response.status);
        console.log('📥 Response Text:', text.substring(0, 200) + (text.length > 200 ? '...' : ''));

        if (!text) {
            throw new Error('Server returned empty response');
        }

        let result;
        try {
            result = JSON.parse(text);
        } catch (e) {
            console.error('❌ Invalid JSON:', text);
            throw new Error('Invalid response from server');
        }

        if (response.status === 401 || response.status === 403) {
            console.warn('⚠️ 403/401 Error! Logging out...');
            localStorage.removeItem('bkash_token');
            localStorage.removeItem('bkash_user');
            localStorage.removeItem('user_type');
            window.location.href = '/';
            throw new Error('Session expired. Please login again.');
        }

        if (!response.ok) {
            throw new Error(result.message || 'Request failed');
        }

        return result;
    } catch (error) {
        console.error('❌ API Error:', error);
        throw error;
    }
}

function isTokenExpired() {
    const token = localStorage.getItem('bkash_token');
    if (!token) return true;

    try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        const expiryTime = payload.exp * 1000;
        return Date.now() >= expiryTime;
    } catch (e) {
        return true;
    }
}

document.addEventListener('DOMContentLoaded', function() {
    if (window.location.pathname.includes('index.html')) {
        return;
    }

    if (isTokenExpired()) {
        localStorage.removeItem('bkash_token');
        localStorage.removeItem('bkash_user');
        localStorage.removeItem('user_type');
        window.location.href = '/';
    }
});

// ============ FORGOT PIN FUNCTIONS ============

function showForgotPin() {
    const signinForm = document.getElementById('signinForm');
    const forgotPinForm = document.getElementById('forgotPinForm');
    if (signinForm) signinForm.style.display = 'none';
    if (forgotPinForm) {
        forgotPinForm.style.display = 'block';
        document.getElementById('step1').style.display = 'block';
        document.getElementById('step2').style.display = 'none';
        document.getElementById('step3').style.display = 'none';
    }
    const msg = document.getElementById('forgotMessage');
    if (msg) {
        msg.className = 'message-container';
        msg.textContent = '';
    }
}

function hideForgotPin() {
    const signinForm = document.getElementById('signinForm');
    const forgotPinForm = document.getElementById('forgotPinForm');
    if (signinForm) signinForm.style.display = 'block';
    if (forgotPinForm) forgotPinForm.style.display = 'none';
    const msg = document.getElementById('forgotMessage');
    if (msg) {
        msg.className = 'message-container';
        msg.textContent = '';
    }
}

async function sendOtp() {
    const email = document.getElementById('forgotEmail').value.trim();

    if (!email) {
        showMessage('Please enter your registered email', 'error', 'forgotMessage');
        return;
    }
    if (!email.includes('@') || !email.includes('.')) {
        showMessage('Please enter a valid email address', 'error', 'forgotMessage');
        return;
    }

    try {
        const result = await apiCall('/auth/forgot-pin', 'POST', { email: email });
        showMessage('✅ OTP sent to your email', 'success', 'forgotMessage');
        document.getElementById('step1').style.display = 'none';
        document.getElementById('step2').style.display = 'block';
        localStorage.setItem('resetEmail', email);
    } catch (error) {
        showMessage(error.message, 'error', 'forgotMessage');
    }
}

async function verifyOtp() {
    const otp = document.getElementById('otpCode').value.trim();
    const email = localStorage.getItem('resetEmail');

    if (!otp) {
        showMessage('Please enter OTP', 'error', 'forgotMessage');
        return;
    }
    if (otp.length !== 6 || !/^\d{6}$/.test(otp)) {
        showMessage('OTP must be 6 digits', 'error', 'forgotMessage');
        return;
    }

    try {
        const result = await apiCall('/auth/verify-otp', 'POST', { email: email, otp: otp });
        if (result.valid === true) {
            showMessage('✅ OTP verified! Set your new PIN.', 'success', 'forgotMessage');
            document.getElementById('step2').style.display = 'none';
            document.getElementById('step3').style.display = 'block';
        } else {
            showMessage('Invalid OTP. Please try again.', 'error', 'forgotMessage');
        }
    } catch (error) {
        showMessage(error.message, 'error', 'forgotMessage');
    }
}

async function resetPin() {
    const email = localStorage.getItem('resetEmail');
    const otp = document.getElementById('otpCode').value.trim();
    const newPin = document.getElementById('newPin').value.trim();
    const confirmPin = document.getElementById('confirmPin').value.trim();

    if (!newPin || !confirmPin) {
        showMessage('Please enter new PIN and confirm PIN', 'error', 'forgotMessage');
        return;
    }
    if (newPin.length !== 4 || !/^\d{4}$/.test(newPin)) {
        showMessage('PIN must be 4 digits', 'error', 'forgotMessage');
        return;
    }
    if (newPin !== confirmPin) {
        showMessage('PIN and Confirm PIN do not match', 'error', 'forgotMessage');
        return;
    }

    try {
        const result = await apiCall('/auth/reset-pin', 'POST', {
            email: email,
            otp: otp,
            newPin: newPin
        });

        showMessage('✅ PIN reset successfully! Please login.', 'success', 'forgotMessage');
        setTimeout(() => {
            localStorage.removeItem('resetEmail');
            hideForgotPin();
            document.getElementById('forgotMessage').className = 'message-container';
            document.getElementById('forgotMessage').textContent = '';
        }, 2000);
    } catch (error) {
        showMessage(error.message, 'error', 'forgotMessage');
    }
}