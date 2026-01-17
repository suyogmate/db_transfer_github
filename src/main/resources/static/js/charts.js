const ctx = document.getElementById('chart');

new Chart(ctx, {
    type: 'doughnut',
    data: {
        labels: ['Success', 'Failed'],
        datasets: [{
            data: [
                document.querySelector(".card-success .card-value").innerText,
                document.querySelector(".card-danger .card-value").innerText
            ],
            backgroundColor: ['#16a34a', '#dc2626']
        }]
    }
});
