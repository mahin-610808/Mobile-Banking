document.addEventListener('DOMContentLoaded', function() {
    const token = localStorage.getItem('bkash_token');
    console.log('🔐 Token:', token ? token.substring(0, 30) + '...' : 'No Token');

    if (!token) {
        window.location.href = '/index.html';
        return;
    }

    const userType = localStorage.getItem('user_type');
    console.log('👤 User Type:', userType);

    if (userType !== 'AGENT') {
        window.location.href = '/dashboard.html';
        return;
    }

    loadAgentDashboard();
});

async function loadAgentDashboard() {
    try {
        console.log('📊 Loading Agent Dashboard...');

        const profile = await apiCall('/agent/profile', 'GET');
        console.log('📊 Profile Response:', profile);

        const balance = profile.balance || 0;
        console.log('💰 Balance:', balance);

        const userNameEl = document.getElementById('userName');
        const navBalanceEl = document.getElementById('navBalance');
        const agentBalanceEl = document.getElementById('agentBalance');
        const totalEarningsEl = document.getElementById('totalEarnings');
        const totalTransactionsEl = document.getElementById('totalTransactions');
        const commissionRateEl = document.getElementById('commissionRate');
        const agentRatingEl = document.getElementById('agentRating');

        if (userNameEl) userNameEl.textContent = profile.fullName || 'Agent';
        if (navBalanceEl) navBalanceEl.textContent = balance.toFixed(2);
        if (agentBalanceEl) agentBalanceEl.textContent = balance.toFixed(2);

        if (totalEarningsEl) totalEarningsEl.textContent = '৳' + (profile.totalEarnings || 0).toFixed(2);
        if (totalTransactionsEl) totalTransactionsEl.textContent = profile.totalTransactions || 0;
        if (commissionRateEl) commissionRateEl.textContent = (profile.commissionRate || 0.5) + '%';
        if (agentRatingEl) agentRatingEl.textContent = '⭐ ' + (profile.rating || 0).toFixed(1);

        await loadAgentRecentTransactions();

        console.log('✅ Agent Dashboard Loaded Successfully!');

    } catch (error) {
        console.error('❌ Error loading agent dashboard:', error);
        showMessage('Failed to load dashboard: ' + error.message, 'error');

        if (error.message.includes('403') || error.message.includes('401')) {
            localStorage.removeItem('bkash_token');
            localStorage.removeItem('bkash_user');
            localStorage.removeItem('user_type');
            window.location.href = '/';
        }
    }
}

async function loadAgentRecentTransactions() {
    const container = document.getElementById('recentTransactions');
    if (!container) return;

    try {
        const transactions = await apiCall('/agent/transactions', 'GET');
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
            // ✅ Transaction Type অনুযায়ী Sign নির্ধারণ করুন
            let sign = '';
            let amountClass = '';
            let displayAmount = Math.abs(t.amount);

            if (t.transactionType === 'CASH_IN') {
                sign = '-';
                amountClass = 'negative';
            } else if (t.transactionType === 'CASH_OUT') {
                sign = '+';
                amountClass = 'positive';
            } else {
                sign = '';
                amountClass = '';
            }

            html += `
                <div class="transaction-item">
                    <div class="transaction-header">
                        <span class="transaction-type">${t.transactionType.replace('_', ' ')}</span>
                        <span class="transaction-amount ${amountClass}">
                            ${sign}৳${displayAmount.toFixed(2)}
                        </span>
                    </div>
                    <div class="transaction-details">
                        <span>${formatDate(t.createdAt)}</span>
                        <span class="transaction-status status-completed">${t.status}</span>
                        ${t.commission > 0 ? `<span>Commission: ৳${t.commission.toFixed(2)}</span>` : ''}
                    </div>
                    ${t.description ? `<div style="font-size:13px;color:#888;margin-top:5px;">${t.description}</div>` : ''}
                </div>
            `;
        });

        container.innerHTML = html;
    } catch (error) {
        console.error('❌ Error loading transactions:', error);
        container.innerHTML = `
            <div class="empty-state">
                <span class="empty-state-icon">⚠️</span>
                <p>Error loading transactions</p>
            </div>
        `;
    }
}

// ✅ Balance Auto-Refresh
setInterval(async function() {
    try {
        const token = localStorage.getItem('bkash_token');
        if (!token) return;

        const profile = await apiCall('/agent/profile', 'GET');
        const balance = profile.balance || 0;

        const navBalanceEl = document.getElementById('navBalance');
        const agentBalanceEl = document.getElementById('agentBalance');

        if (navBalanceEl) navBalanceEl.textContent = balance.toFixed(2);
        if (agentBalanceEl) agentBalanceEl.textContent = balance.toFixed(2);

        console.log('🔄 Balance Refreshed:', balance);
    } catch (e) {
        console.log('Balance refresh failed:', e.message);
    }
}, 10000);