// ===== Database Simulation (LocalStorage) =====
const DB = {
    getUsers: () => JSON.parse(localStorage.getItem('blockchain_users') || '[]'),
    saveUsers: (users) => localStorage.setItem('blockchain_users', JSON.stringify(users)),
    getPackets: () => JSON.parse(localStorage.getItem('blockchain_packets') || '[]'),
    savePackets: (packets) => localStorage.setItem('blockchain_packets', JSON.stringify(packets)),
    getMessages: () => JSON.parse(localStorage.getItem('blockchain_messages') || '[]'),
    saveMessages: (msgs) => localStorage.setItem('blockchain_messages', JSON.stringify(msgs)),
    getKeys: () => JSON.parse(localStorage.getItem('blockchain_keys') || '[]'),
    saveKeys: (keys) => localStorage.setItem('blockchain_keys', JSON.stringify(keys)),
    getBlocks: () => JSON.parse(localStorage.getItem('blockchain_blocks') || '[]'),
    saveBlocks: (blocks) => localStorage.setItem('blockchain_blocks', JSON.stringify(blocks)),

    addUser: (user) => {
        const users = DB.getUsers();
        user.id = users.length + 1;
        user.status = 0;
        user.trustLevel = 100;
        user.packetsReceived = 0;
        user.packetsSent = 0;
        users.push(user);
        DB.saveUsers(users);
        return user;
    },

    findUser: (username) => DB.getUsers().find(u => u.username === username),

    updateUserStatus: (username, status) => {
        const users = DB.getUsers();
        const user = users.find(u => u.username === username);
        if (user) { user.status = status; DB.saveUsers(users); return true; }
        return false;
    },

    turnOffAll: () => {
        const users = DB.getUsers();
        users.forEach(u => u.status = 0);
        DB.saveUsers(users);
    }
};

// Initialize with sample data
function initializeDB() {
    if (DB.getUsers().length === 0) {
        const sampleUsers = [
            { name: 'Vehicle Alpha', username: 'VH001', password: 'pass1', secretKey: 'key1', vehicleType: 'car' },
            { name: 'Vehicle Beta', username: 'VH002', password: 'pass2', secretKey: 'key2', vehicleType: 'truck' },
            { name: 'Vehicle Gamma', username: 'VH003', password: 'pass3', secretKey: 'key3', vehicleType: 'bus' },
            { name: 'Vehicle Delta', username: 'VH004', password: 'pass4', secretKey: 'key4', vehicleType: 'car' }
        ];
        sampleUsers.forEach(user => DB.addUser(user));
    }
    if (DB.getBlocks().length === 0) {
        DB.saveBlocks([{ id: 0, hash: 'GENESIS', data: 'Genesis Block', timestamp: Date.now() }]);
    }
}

// ===== Panel Navigation =====
function showPanel(panelId) {
    document.querySelectorAll('.panel').forEach(p => p.classList.remove('active'));
    const panel = document.getElementById(panelId);
    if (panel) {
        panel.classList.add('active');
        if (panelId === 'dashboard') refreshDashboard();
        else if (panelId === 'networkTopology') updateTopology();
        else if (panelId === 'v2vPanel') populateV2VSelects();
        else if (panelId === 'messagePanel') populateMessageSelects();
        else if (panelId === 'setupPhase') refreshSetupPhase();
        else if (panelId === 'packetPanel') populatePacketSelects();
        else if (panelId === 'auditPanel') refreshAuditPanel();
        else if (panelId === 'detectionPanel') refreshDetectionPanel();
        else if (panelId === 'performancePanel') updatePerformance();
    }
}

// ===== Toast Notifications =====
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type} show`;
    setTimeout(() => toast.classList.remove('show'), 3000);
}

// ===== Logging Helper =====
function addLog(containerId, message, type = '') {
    const container = document.getElementById(containerId);
    if (container) {
        const time = new Date().toLocaleTimeString();
        container.innerHTML = `<div class="log-entry ${type}">[${time}] ${message}</div>` + container.innerHTML;
    }
}

// ===== Registration & Login =====
function registerUser(event) {
    event.preventDefault();
    const name = document.getElementById('regName').value.trim();
    const username = document.getElementById('regUsername').value.trim();
    const password = document.getElementById('regPassword').value;
    const secretKey = document.getElementById('regSecretKey').value.trim();
    const vehicleType = document.getElementById('regVehicleType').value;

    if (DB.findUser(username)) {
        showToast('Vehicle ID already exists!', 'error');
        return;
    }

    DB.addUser({ name, username, password, secretKey, vehicleType });
    showToast('Vehicle registered successfully!', 'success');
    document.getElementById('registerForm').reset();
    setTimeout(() => showPanel('mainMenu'), 1500);
}

function loginUser(event) {
    event.preventDefault();
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value;
    const secretKey = document.getElementById('loginSecretKey').value.trim();

    const user = DB.findUser(username);

    if (!user) { showToast('Vehicle ID not found!', 'error'); return; }
    if (user.password !== password || user.secretKey !== secretKey) {
        showToast('Invalid credentials!', 'error');
        return;
    }

    DB.updateUserStatus(username, 1);
    showToast('Authentication successful! Node activated.', 'success');
    document.getElementById('loginForm').reset();
    setTimeout(() => showPanel('dashboard'), 1500);
}

function turnOffAllNodes() {
    DB.turnOffAll();
    showToast('All nodes deactivated!', 'success');
}

// ===== Dashboard =====
function refreshDashboard() {
    const users = DB.getUsers();
    const tbody = document.getElementById('userTableBody');
    tbody.innerHTML = '';

    let activeCount = 0;
    users.forEach((user, index) => {
        if (user.status === 1) activeCount++;
        const statusClass = user.status === 1 ? 'status-ready' : 'status-not-ready';
        const statusText = user.status === 1 ? 'Ready' : 'Not Ready';
        tbody.innerHTML += `<tr><td>${index + 1}</td><td>${user.username}</td><td>${user.vehicleType || 'car'}</td><td class="${statusClass}">${statusText}</td></tr>`;
    });

    document.getElementById('activeCount').textContent = activeCount;

    for (let i = 1; i <= 4; i++) {
        const user = users[i - 1];
        const nodeBox = document.querySelector(`#node${i} .node-box`);
        const statusInd = document.getElementById(`status${i}`);
        if (user && user.status === 1) {
            nodeBox?.classList.add('active');
            statusInd?.classList.add('active');
        } else {
            nodeBox?.classList.remove('active');
            statusInd?.classList.remove('active');
        }
    }
}

// ===== Network Topology =====
function updateTopology() {
    const users = DB.getUsers();
    const container = document.getElementById('vehicleNodes');
    container.innerHTML = users.map(u => `
        <div class="topology-node vehicle ${u.status === 1 ? '' : 'inactive'}">
            <span class="icon">🚗</span>
            <span>${u.username}</span>
        </div>
    `).join('');
}

// ===== V2V Data Sharing =====
function populateV2VSelects() {
    const users = DB.getUsers().filter(u => u.status === 1);
    const options = users.map(u => `<option value="${u.username}">${u.username}</option>`).join('');
    document.getElementById('v2vSource').innerHTML = options;
    document.getElementById('v2vDest').innerHTML = options;

    const v2vLog = document.getElementById('v2vLog');
    const messages = DB.getMessages().filter(m => m.type === 'v2v');
    v2vLog.innerHTML = messages.slice(-10).reverse().map(m =>
        `<div class="log-entry success">[${new Date(m.timestamp).toLocaleTimeString()}] ${m.source} → ${m.dest}: ${m.dataType} - ${m.data}</div>`
    ).join('');
}

function sendV2VData() {
    const source = document.getElementById('v2vSource').value;
    const dest = document.getElementById('v2vDest').value;
    const dataType = document.getElementById('v2vDataType').value;
    const data = document.getElementById('v2vData').value.trim();

    if (!source || !dest) { showToast('Please select active nodes!', 'error'); return; }
    if (source === dest) { showToast('Source and destination must be different!', 'error'); return; }
    if (!data) { showToast('Please enter data to share!', 'error'); return; }

    const messages = DB.getMessages();
    messages.push({ type: 'v2v', source, dest, dataType, data, timestamp: Date.now() });
    DB.saveMessages(messages);

    addLog('v2vLog', `${source} → ${dest}: ${dataType} - ${data}`, 'success');
    document.getElementById('v2vData').value = '';
    showToast('Data shared successfully!', 'success');
    addBlock(`V2V: ${source}→${dest}`);
}

// ===== Message Sending =====
function populateMessageSelects() {
    const users = DB.getUsers().filter(u => u.status === 1);
    const options = users.map(u => `<option value="${u.username}">${u.username}</option>`).join('');
    document.getElementById('msgSender').innerHTML = options;
    document.getElementById('msgRecipient').innerHTML = options;

    document.getElementById('msgType').onchange = (e) => {
        document.getElementById('directRecipient').style.display = e.target.value === 'direct' ? 'block' : 'none';
    };

    const msgLog = document.getElementById('messageLog');
    const messages = DB.getMessages().filter(m => m.type !== 'v2v');
    msgLog.innerHTML = messages.slice(-10).reverse().map(m =>
        `<div class="log-entry">[${new Date(m.timestamp).toLocaleTimeString()}] ${m.msgType}: ${m.sender} - ${m.content}</div>`
    ).join('');
}

function sendMessage() {
    const sender = document.getElementById('msgSender').value;
    const msgType = document.getElementById('msgType').value;
    const content = document.getElementById('msgContent').value.trim();

    if (!sender) { showToast('Please select a sender!', 'error'); return; }
    if (!content) { showToast('Please enter a message!', 'error'); return; }

    const messages = DB.getMessages();
    const recipient = msgType === 'direct' ? document.getElementById('msgRecipient').value : 'ALL';
    messages.push({ type: 'message', msgType, sender, recipient, content, timestamp: Date.now() });
    DB.saveMessages(messages);

    addLog('messageLog', `${msgType.toUpperCase()}: ${sender} → ${recipient}: ${content}`, msgType === 'emergency' ? 'error' : 'success');
    document.getElementById('msgContent').value = '';
    showToast('Message sent!', 'success');
    addBlock(`MSG: ${sender}`);
}

// ===== Setup Phase =====
function refreshSetupPhase() {
    const keys = DB.getKeys();
    const keyList = document.getElementById('keyList');
    keyList.innerHTML = keys.map(k => `
        <div class="key-item">
            <strong>${k.node}</strong><br>
            PubKey: ${k.publicKey}<br>
            Hash: ${k.hmacKey}
        </div>
    `).join('');
}

function generateKeys() {
    const users = DB.getUsers();
    const keys = users.map(u => ({
        node: u.username,
        publicKey: 'PK_' + Math.random().toString(36).substr(2, 8).toUpperCase(),
        hmacKey: 'HMAC_' + Math.random().toString(36).substr(2, 12).toUpperCase(),
        timestamp: Date.now()
    }));
    DB.saveKeys(keys);
    refreshSetupPhase();
    addLog('setupLog', `Generated ${keys.length} key pairs`, 'success');
    showToast('Keys generated successfully!', 'success');
}

function distributeKeys() {
    const keys = DB.getKeys();
    if (keys.length === 0) { showToast('Generate keys first!', 'error'); return; }

    keys.forEach((k, i) => {
        setTimeout(() => addLog('setupLog', `Distributed key to ${k.node}`, 'success'), i * 300);
    });
    showToast('Keys distributed to all nodes!', 'success');
    addBlock('KEY_DIST');
}

// ===== Packet Transmission =====
function populatePacketSelects() {
    const users = DB.getUsers().filter(u => u.status === 1);
    const options = users.map(u => `<option value="${u.username}">${u.username}</option>`).join('');
    document.getElementById('packetSource').innerHTML = options;
    document.getElementById('packetDest').innerHTML = options;

    const packets = DB.getPackets();
    document.getElementById('packetLog').innerHTML = packets.slice(-10).reverse().map(p =>
        `<div class="log-entry success">[${new Date(p.timestamp).toLocaleTimeString()}] Packet ${p.id}: ${p.source} → ${p.dest} (${p.status})</div>`
    ).join('');
}

function transmitPacket() {
    const source = document.getElementById('packetSource').value;
    const dest = document.getElementById('packetDest').value;
    const data = document.getElementById('packetData').value.trim();

    if (!source || !dest) { showToast('Select active nodes!', 'error'); return; }
    if (source === dest) { showToast('Source and destination must differ!', 'error'); return; }

    const packets = DB.getPackets();
    const packet = {
        id: 'PKT_' + (packets.length + 1),
        source, dest, data: data || 'DATA_PAYLOAD',
        status: 'TRANSMITTED',
        hlaSignature: 'HLA_' + Math.random().toString(36).substr(2, 8),
        timestamp: Date.now()
    };
    packets.push(packet);
    DB.savePackets(packets);

    // Animate progress
    const progressContainer = document.getElementById('packetProgress');
    progressContainer.innerHTML = `
        <p style="color:white">Transmitting ${packet.id}...</p>
        <div class="progress-bar"><div class="progress-fill" id="progressFill">0%</div></div>
    `;

    let progress = 0;
    const interval = setInterval(() => {
        progress += 10;
        document.getElementById('progressFill').style.width = progress + '%';
        document.getElementById('progressFill').textContent = progress + '%';
        if (progress >= 100) {
            clearInterval(interval);
            addLog('packetLog', `Packet ${packet.id}: ${source} → ${dest} (DELIVERED)`, 'success');
            showToast('Packet transmitted successfully!', 'success');
            addBlock(`PKT:${packet.id}`);
        }
    }, 200);

    document.getElementById('packetData').value = '';
}

// ===== Audit Phase =====
function refreshAuditPanel() {
    const users = DB.getUsers();
    const results = document.getElementById('auditResults');
    results.innerHTML = users.map(u => `
        <div class="result-card ${u.status === 1 ? 'verified' : 'failed'}">
            <strong>${u.username}</strong><br>
            Status: ${u.status === 1 ? '✅ Verified' : '❌ Offline'}<br>
            Packets: ${u.packetsReceived || 0}
        </div>
    `).join('');
}

function startAudit() {
    addLog('auditLog', 'Audit initiated by Public Auditor (Ad)', 'warning');
    const users = DB.getUsers();

    users.forEach((u, i) => {
        setTimeout(() => {
            addLog('auditLog', `Challenging node ${u.username}...`, '');
            setTimeout(() => {
                addLog('auditLog', `Node ${u.username} responded: ${u.status === 1 ? 'VALID' : 'NO RESPONSE'}`, u.status === 1 ? 'success' : 'error');
            }, 300);
        }, i * 600);
    });

    showToast('Audit in progress...', 'info');
    addBlock('AUDIT');
}

function verifyReception() {
    const packets = DB.getPackets();
    const verified = packets.filter(p => p.status === 'TRANSMITTED').length;
    addLog('auditLog', `Verified ${verified} packet receptions`, 'success');
    showToast(`${verified} packets verified!`, 'success');
}

// ===== Detection Phase =====
function refreshDetectionPanel() {
    const users = DB.getUsers();
    const container = document.getElementById('trustLevels');
    container.innerHTML = users.map(u => {
        const level = u.trustLevel || 100;
        const levelClass = level > 70 ? 'high' : level > 40 ? 'medium' : 'low';
        return `
            <div class="trust-card">
                <strong>${u.username}</strong>
                <div class="trust-level ${levelClass}">${level}%</div>
                <small>Trust Level</small>
            </div>
        `;
    }).join('');
}

function scanForMalicious() {
    addLog('detectionLog', 'Scanning network for malicious nodes...', 'warning');
    const users = DB.getUsers();

    setTimeout(() => {
        users.forEach(u => {
            const trustChange = u.status === 1 ? Math.floor(Math.random() * 10) : -Math.floor(Math.random() * 20);
            u.trustLevel = Math.max(0, Math.min(100, (u.trustLevel || 100) + trustChange));
        });
        DB.saveUsers(users);
        refreshDetectionPanel();

        const suspicious = users.filter(u => (u.trustLevel || 100) < 50);
        if (suspicious.length > 0) {
            addLog('detectionLog', `⚠️ Suspicious nodes detected: ${suspicious.map(u => u.username).join(', ')}`, 'error');
        } else {
            addLog('detectionLog', '✅ No malicious activity detected', 'success');
        }
        showToast('Network scan complete!', 'info');
    }, 1500);

    addBlock('DETECT');
}

function quarantineNodes() {
    const users = DB.getUsers();
    const quarantined = users.filter(u => (u.trustLevel || 100) < 50);

    if (quarantined.length === 0) {
        showToast('No nodes require quarantine', 'info');
        return;
    }

    quarantined.forEach(u => {
        u.status = 0;
        addLog('detectionLog', `⛔ Node ${u.username} quarantined (Trust: ${u.trustLevel}%)`, 'error');
    });
    DB.saveUsers(users);
    showToast(`${quarantined.length} node(s) quarantined!`, 'warning');
}

// ===== Performance Analysis =====
function updatePerformance() {
    const packets = DB.getPackets();
    const messages = DB.getMessages();
    const users = DB.getUsers();

    const delivered = packets.filter(p => p.status === 'TRANSMITTED').length;
    const total = packets.length || 1;
    const avgTrust = users.reduce((sum, u) => sum + (u.trustLevel || 100), 0) / (users.length || 1);

    document.getElementById('statPackets').textContent = packets.length;
    document.getElementById('statDelivery').textContent = Math.round((delivered / total) * 100) + '%';
    document.getElementById('statLatency').textContent = Math.floor(Math.random() * 50 + 10) + 'ms';
    document.getElementById('statSecurity').textContent = Math.round(avgTrust) + '%';

    // Chart
    const chartContainer = document.getElementById('activityChart');
    const bars = Array(10).fill(0).map(() => Math.floor(Math.random() * 100 + 20));
    chartContainer.innerHTML = `
        <div class="chart-bar">
            ${bars.map(h => `<div class="bar" style="height:${h}px"></div>`).join('')}
        </div>
        <p style="text-align:center;margin-top:10px;color:#003300;">Network Activity (Last 10 Minutes)</p>
    `;

    // Blockchain
    const blocks = DB.getBlocks();
    const blockContainer = document.getElementById('blockchainVisual');
    blockContainer.innerHTML = blocks.slice(-8).map((b, i) => `
        ${i > 0 ? '<span class="block-link">⟶</span>' : ''}
        <div class="block">
            <strong>#${b.id}</strong><br>
            <small>${b.data.substr(0, 10)}...</small>
        </div>
    `).join('');
}

// ===== Blockchain Helper =====
function addBlock(data) {
    const blocks = DB.getBlocks();
    const prevBlock = blocks[blocks.length - 1];
    const newBlock = {
        id: blocks.length,
        prevHash: prevBlock.hash,
        hash: 'BLK_' + Math.random().toString(36).substr(2, 8).toUpperCase(),
        data: data,
        timestamp: Date.now()
    };
    blocks.push(newBlock);
    DB.saveBlocks(blocks);
}

// ===== Initialize =====
document.addEventListener('DOMContentLoaded', () => {
    initializeDB();
    showPanel('mainMenu');
});
