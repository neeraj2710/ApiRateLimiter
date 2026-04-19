let labels = [];
let allowedData = [];
let blockedData = [];

let intervalId = null;
let isFetching = false; // 🔥 prevent overlap

const chart = new Chart(document.getElementById('chart'), {
    type: 'line',
    data: {
        labels: labels,
        datasets: [
            {
                label: 'Allowed',
                data: allowedData,
                borderColor: '#22c55e',
                tension: 0.4
            },
            {
                label: 'Blocked',
                data: blockedData,
                borderColor: '#ef4444',
                tension: 0.4
            }
        ]
    }
});

// ✅ Button API only
function callAPI() {
    fetch("http://localhost:8080/api/test")
        .then(res => {
            document.getElementById("status").innerText =
                res.status === 429 ? "Blocked ❌" : "Allowed ✅";
        });
}

// 🔥 SAFE stats fetch
async function fetchStats() {

    if (isFetching) return; // ❌ skip if already running
    isFetching = true;

    try {
        const res = await fetch("http://localhost:8080/api/stats");
        const data = await res.json();

        document.getElementById("total").innerText = data.total;
        document.getElementById("allowed").innerText = data.allowed;
        document.getElementById("blocked").innerText = data.blocked;
        document.getElementById("tokens").innerText = data.tokensLeft;

        labels.push("");
        allowedData.push(data.allowed);
        blockedData.push(data.blocked);

        if (labels.length > 8) {
            labels.shift();
            allowedData.shift();
            blockedData.shift();
        }

        chart.update();

    } catch (err) {
        console.log(err);
    }

    isFetching = false;
}

// 🔥 MAIN FIX: only ONE interval
window.onload = () => {

    // clear old interval (important)
    if (intervalId) {
        clearInterval(intervalId);
    }

    // first call
    fetchStats();

    // controlled interval
    intervalId = setInterval(fetchStats, 3000);
};