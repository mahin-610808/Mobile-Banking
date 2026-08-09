// Send Money
async function handleSendMoney() {
    const receiver = document.getElementById('sendReceiver').value.trim();
    const amount = parseFloat(document.getElementById('sendAmount').value);
    const description = document.getElementById('sendDescription').value.trim();
    const pin = document.getElementById('sendPin').value.trim();

    if (!receiver || !amount || !pin) {
        showMessage('Please fill in all fields', 'error');
        return;
    }

    // ✅ Negative Amount Check
    if (amount <= 0) {
        showMessage('Amount must be greater than 0', 'error');
        return;
    }

    try {
        await apiCall('/transactions/send', 'POST', {
            receiverPhone: receiver,
            amount: amount,
            description: description || 'Send Money',
            pin: pin
        });

        showMessage(`Money sent successfully! ৳${amount.toFixed(2)}`, 'success');
        setTimeout(() => window.location.href = '/dashboard.html', 1500);
    } catch (error) {
        showMessage(error.message, 'error');
    }
}

// Cash Out
async function handleCashOut() {
    const agentPhone = document.getElementById('agentPhone').value.trim();
    const amount = parseFloat(document.getElementById('cashoutAmount').value);
    const pin = document.getElementById('cashoutPin').value.trim();

    if (!agentPhone || !amount || !pin) {
        showMessage('Please fill in all fields (Agent Phone, Amount, PIN)', 'error');
        return;
    }

    // ✅ Negative Amount Check
    if (amount <= 0) {
        showMessage('Amount must be greater than 0', 'error');
        return;
    }

    try {
        await apiCall('/transactions/cashout', 'POST', {
            agentPhone: agentPhone,
            amount: amount,
            pin: pin
        });

        showMessage(`Cash out successful! ৳${amount.toFixed(2)}`, 'success');
        setTimeout(() => window.location.href = '/dashboard.html', 1500);
    } catch (error) {
        showMessage(error.message, 'error');
    }
}

// Cash In (Agent)
async function handleAgentCashIn() {
    const userPhone = document.getElementById('userPhone').value.trim();
    const amount = parseFloat(document.getElementById('cashinAmount').value);
    const pin = document.getElementById('agentPin').value.trim();

    if (!userPhone || !amount || !pin) {
        showMessage('Please fill in all fields (User Phone, Amount, PIN)', 'error', 'message');
        return;
    }

    // ✅ Negative Amount Check
    if (amount <= 0) {
        showMessage('Amount must be greater than 0', 'error', 'message');
        return;
    }

    try {
        const token = localStorage.getItem('bkash_token');
        if (!token) {
            showMessage('Please login again', 'error', 'message');
            window.location.href = '/';
            return;
        }

        const result = await apiCall('/agent/cashin', 'POST', {
            userPhone: userPhone,
            amount: amount,
            pin: pin
        });

        showMessage(`✅ Cash In successful! ৳${amount.toFixed(2)} added to user`, 'success', 'message');
        setTimeout(() => window.location.href = '/agent-dashboard.html', 2000);
    } catch (error) {
        console.error('❌ Cash In Error:', error);
        showMessage(error.message, 'error', 'message');
    }
}

// Recharge
async function handleRecharge() {
    const phone = document.getElementById('rechargePhone').value.trim();
    const amount = parseFloat(document.getElementById('rechargeAmount').value);
    const pin = document.getElementById('rechargePin').value.trim();

    if (!phone || !amount || !pin) {
        showMessage('Please fill in all fields', 'error');
        return;
    }

    // ✅ Negative Amount Check
    if (amount <= 0) {
        showMessage('Amount must be greater than 0', 'error');
        return;
    }

    try {
        await apiCall('/transactions/recharge', 'POST', {
            receiverPhone: phone,
            amount: amount,
            description: 'Mobile Recharge',
            pin: pin
        });

        showMessage(`Recharge successful! ৳${amount.toFixed(2)}`, 'success');
        setTimeout(() => window.location.href = '/dashboard.html', 1500);
    } catch (error) {
        showMessage(error.message, 'error');
    }
}

// Payment
async function handlePayment() {
    const merchant = document.getElementById('paymentMerchant').value;
    const amount = parseFloat(document.getElementById('paymentAmount').value);
    const reference = document.getElementById('paymentReference').value.trim();
    const pin = document.getElementById('paymentPin').value.trim();

    if (!merchant || !amount || !pin) {
        showMessage('Please fill in all fields', 'error');
        return;
    }

    // ✅ Negative Amount Check
    if (amount <= 0) {
        showMessage('Amount must be greater than 0', 'error');
        return;
    }

    try {
        await apiCall('/transactions/payment', 'POST', {
            receiverPhone: '01700000000',
            amount: amount,
            description: `Payment to ${merchant} ${reference}`,
            pin: pin
        });

        showMessage(`Payment successful! ৳${amount.toFixed(2)}`, 'success');
        setTimeout(() => window.location.href = '/dashboard.html', 1500);
    } catch (error) {
        showMessage(error.message, 'error');
    }
}

// Select Operator
function selectOperator(operator) {
    document.querySelectorAll('.operator').forEach(el => {
        el.classList.remove('selected');
        if (el.dataset.operator === operator) {
            el.classList.add('selected');
        }
    });
}

// Transaction History
let currentPage = 1;
let totalPages = 1;

async function loadHistory(filter = 'all', page = 1) {
    currentPage = page;
    const container = document.getElementById('transactionList');
    if (!container) return;

    container.innerHTML = '<div class="loading-spinner">Loading...</div>';

    document.querySelectorAll('.filter-btn').forEach(btn => {
        btn.classList.remove('active');
        if (btn.dataset.filter === filter) {
            btn.classList.add('active');
        }
    });

    try {
        let endpoint = '/transactions/history';
        if (filter === 'sent') endpoint = '/transactions/sent';
        else if (filter === 'received') endpoint = '/transactions/received';

        const transactions = await apiCall(endpoint, 'GET');

        if (transactions.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <span class="empty-state-icon">📭</span>
                    <p>No transactions found</p>
                </div>
            `;
            return;
        }

        const itemsPerPage = 10;
        totalPages = Math.ceil(transactions.length / itemsPerPage);
        const start = (page - 1) * itemsPerPage;
        const end = start + itemsPerPage;
        const pageItems = transactions.slice(start, end);

        let html = '';
        pageItems.forEach(t => {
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
                        ${t.fee > 0 ? `<span>Fee: ৳${t.fee.toFixed(2)}</span>` : ''}
                    </div>
                    ${t.description ? `<div style="font-size:13px;color:#888;margin-top:5px;">${t.description}</div>` : ''}
                </div>
            `;
        });

        container.innerHTML = html;
        updatePagination();
    } catch (error) {
        container.innerHTML = `
            <div class="empty-state">
                <span class="empty-state-icon">⚠️</span>
                <p>Error loading transactions</p>
            </div>
        `;
    }
}

function updatePagination() {
    const pageInfo = document.getElementById('pageInfo');
    const prevBtn = document.querySelector('.page-btn:first-child');
    const nextBtn = document.querySelector('.page-btn:last-child');

    if (pageInfo) pageInfo.textContent = `Page ${currentPage} of ${totalPages}`;
    if (prevBtn) prevBtn.disabled = currentPage === 1;
    if (nextBtn) nextBtn.disabled = currentPage === totalPages;
}

function previousPage() {
    if (currentPage > 1) {
        const activeFilter = document.querySelector('.filter-btn.active')?.dataset.filter || 'all';
        loadHistory(activeFilter, currentPage - 1);
    }
}

function nextPage() {
    if (currentPage < totalPages) {
        const activeFilter = document.querySelector('.filter-btn.active')?.dataset.filter || 'all';
        loadHistory(activeFilter, currentPage + 1);
    }
}

// Auto-calculate Summary
document.addEventListener('DOMContentLoaded', function() {
    const amountInputs = document.querySelectorAll('#sendAmount, #cashoutAmount, #cashinAmount, #rechargeAmount, #paymentAmount');
    amountInputs.forEach(input => {
        if (input) {
            input.addEventListener('input', function() {
                updateSummary(this.id);
            });
        }
    });
});

function updateSummary(inputId) {
    const amount = parseFloat(document.getElementById(inputId)?.value) || 0;

    let feeRate = 0;
    if (inputId === 'sendAmount' || inputId === 'paymentAmount') feeRate = 0.01;
    else if (inputId === 'cashoutAmount') feeRate = 0.005;
    else if (inputId === 'rechargeAmount') feeRate = 0;
    else if (inputId === 'cashinAmount') feeRate = 0;

    let fee = amount * feeRate;
    if (fee > 0 && fee < 1) fee = 1;
    if (inputId === 'cashoutAmount' && fee > 0 && fee < 0.50) fee = 0.50;
    if (inputId === 'cashinAmount') fee = 0;

    const total = amount + fee;

    const summaryAmount = document.getElementById('summaryAmount');
    const summaryFee = document.getElementById('summaryFee');
    const summaryTotal = document.getElementById('summaryTotal');

    if (summaryAmount) summaryAmount.textContent = amount.toFixed(2);
    if (summaryFee) summaryFee.textContent = fee.toFixed(2);
    if (summaryTotal) summaryTotal.textContent = total.toFixed(2);
}