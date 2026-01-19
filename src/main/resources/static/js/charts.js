let jobStatusChart;
let tableRowsChart;

document.addEventListener("DOMContentLoaded", function () {
    loadCharts();
	setInterval(loadCharts, 5000);
});

const socket = new SockJS("/ws");
const stompClient = Stomp.over(socket);

stompClient.connect({}, () => {
    stompClient.subscribe("/topic/dashboard", message => {
        const data = JSON.parse(message.body);
        renderJobStatusChart(
            data.successCount,
            data.failedCount
        );
    });
});









function loadCharts() {
    fetch("/summary")
        .then(r => r.ok ? r.json() : Promise.reject("summary failed"))
        .then(data => {
            renderJobStatusChart(
                data.successCount || 0,
                data.failedCount || 0
            );
        })
        .catch(err => console.error(err));

    fetch("/tables")
        .then(r => r.ok ? r.json() : Promise.reject("tables failed"))
        .then(rows => {
            if (!Array.isArray(rows)) {
                console.error("tables response is not array", rows);
                return;
            }
            renderTableRowsChart(rows);
        })
        .catch(err => console.error(err));
}

/* ===== Doughnut ===== */
function renderJobStatusChart(success, failed) {
    const canvas = document.getElementById("jobStatusChart");
    if (!canvas) return;

    if (jobStatusChart) jobStatusChart.destroy();

    jobStatusChart = new Chart(canvas, {
        type: "doughnut",
        data: {
            labels: ["Success", "Failed"],
            datasets: [{
                data: [success, failed],
                backgroundColor: ["#16a34a", "#dc2626"]
            }]
        },
		options: {
		    responsive: true,
		    maintainAspectRatio: false,
		    cutout: "65%",
		    onClick: (evt, elements) => {
		        if (!elements.length) return;

		        const index = elements[0].index;
		        const status = index === 0 ? "SUCCESS" : "FAILED";

		        window.location.href = `/logs?status=${status}`;
		    }
		}

    });
}

/* ===== Bar ===== */
function renderTableRowsChart(rows) {
    const canvas = document.getElementById("tableRowsChart");
    if (!canvas) return;

    if (tableRowsChart) tableRowsChart.destroy();

    tableRowsChart = new Chart(canvas, {
        type: "bar",
        data: {
            labels: rows.map(r => r.tableName),
            datasets: [{
                label: "Rows Migrated",
                data: rows.map(r => r.rows),
                backgroundColor: "#2563eb"
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: { beginAtZero: true }
            }
        }
    });
}
