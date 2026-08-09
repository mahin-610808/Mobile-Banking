document.addEventListener('DOMContentLoaded', function() {
    if (!checkAuth()) return;
    loadUserInfo();
    loadBalance();
    loadRecentTransactions();
});

function loadUserInfo() {
    const user = getCurrentUser();
    if (user) {
        document.getElementById('userName').textContent = user.fullName;
        document.getElementById('balance').textContent = user.balance.toFixed(2);
        document.getElementById('navBalance').textContent = user.balance.toFixed(2);

        // ✅ User Type চেক করুন (Agent হলে Agent Dashboard এ পাঠান)
        if (user.userType === 'AGENT') {
            window.location.href = '/agent-dashboard.html';
            return;
        }

        // Profile page
        if (document.getElementById('profileName')) {
            document.getElementById('profileName').textContent = user.fullName;
            document.getElementById('profilePhone').textContent = user.phoneNumber;
            document.getElementById('profileEmail').textContent = user.email || 'Not provided';
            document.getElementById('avatarInitials').textContent =
                user.fullName.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2);
        }
    }
}

async function loadBalance() {
    try {
        const user = await apiCall('/auth/me', 'GET');
        if (user && user.balance !== undefined) {
            updateBalanceUI(user.balance);
            // ইউজার ডেটা আপডেট করুন
            const currentUser = getCurrentUser();
            if (currentUser) {
                currentUser.balance = user.balance;
                localStorage.setItem('bkash_user', JSON.stringify(currentUser));
            }
        }
    } catch (error) {
        console.log('Balance load failed:', error.message);
        // সাইলেন্ট ফেল - ইউজারকে বিরক্ত করবেন না
    }
}

async function loadRecentTransactions() {
    const container = document.getElementById('recentTransactions');
    if (!container) return;

    try {
        const transactions = await apiCall('/transactions/history', 'GET');
        const recent = transactions.slice(0, 5);

        if (recent.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <span class="empty-state-icon">📭</span>
                    <p>No recent transactions</p>
                </div>
            `;
            return;
        }

        let html = '';
        recent.forEach(t => {
            const isSent = t.sender && t.sender.id === getCurrentUser()?.id;
            const typeClass = isSent ? 'sent' : 'received';
            const amountClass = isSent ? 'negative' : 'positive';
            const sign = isSent ? '-' : '+';

            html += `
                <div class="transaction-item ${typeClass}">
                    <div class="transaction-header">
                        <span class="transaction-type">${t.transactionType.replace('_', ' ')}</span>
                        <span class="transaction-amount ${amountClass}">
                            ${sign}৳${t.amount.toFixed(2)}
                        </span>
                    </div>
                    <div class="transaction-details">
                        <span>${formatDate(t.transactionDate)}</span>
                        <span class="transaction-status status-${t.status.toLowerCase()}">${t.status}</span>
                    </div>
                </div>
            `;
        });

        container.innerHTML = html;
    } catch (error) {
        container.innerHTML = `
            <div class="empty-state">
                <span class="empty-state-icon">⚠️</span>
                <p>Error loading transactions</p>
            </div>
        `;
    }
}

// Auto-refresh balance
setInterval(loadBalance, 30000);