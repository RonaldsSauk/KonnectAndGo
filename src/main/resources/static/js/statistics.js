const C1 = '#5DD9E0', C2 = '#2B8A91', C3 = '#1A5C7A';
const textCol = '#EEEEEE', grid = 'rgba(238,238,238,0.12)';
const transportColors = { Car:'#2B8A91', Train:'#5DD9E0', Walk:'#3A6EA5',
                           Bicycle:'#1A5C7A', Bus:'#5DAFE0', Tram:'#70C8B0' };
const typeColors = { LECTURE: C3, COUNCIL: C2, PARTY: C1, OTHER: '#5DAFE0' };

new Chart(document.getElementById('tripsChart'), {
    type: 'pie',
    data: {
        labels: ['Trips Created', 'Trips Taken'],
        datasets: [{ data: [STATS.tripsCreated, STATS.tripsTaken],
                     backgroundColor: [C1, C2], borderWidth: 0 }]
    },
    options: { responsive: true, plugins: { legend: { labels: { color: textCol } } } }
});

new Chart(document.getElementById('co2Chart'), {
    type: 'line',
    data: {
        labels: STATS.userCo2Labels,
        datasets: [{ label: 'CO2 saved (kg)', data: STATS.userCo2Values,
                     borderColor: C1, backgroundColor: C1,
                     tension: 0.2, fill: false, pointRadius: 4 }]
    },
    options: {
        responsive: true,
        plugins: { legend: { labels: { color: textCol } } },
        scales: { x: { ticks:{color:textCol}, grid:{color:grid} },
                  y: { ticks:{color:textCol}, grid:{color:grid}, beginAtZero:true } }
    }
});

const periods = {
    month:   ADMIN.co2Month,
    day:     ADMIN.co2Day,
    quarter: ADMIN.co2Quarter
};

const adminCo2 = new Chart(document.getElementById('adminCo2Chart'), {
    type: 'line',
    data: {
        labels: ADMIN.co2Month.labels,
        datasets: [{ label: 'CO2 saved – all users (kg)', data: ADMIN.co2Month.data,
                     borderColor: C1, backgroundColor: C1,
                     tension: 0.2, fill: false, pointRadius: 4 }]
    },
    options: {
        responsive: true,
        plugins: { legend: { labels: { color: textCol } } },
        scales: { x: { ticks:{color:textCol}, grid:{color:grid} },
                  y: { ticks:{color:textCol}, grid:{color:grid}, beginAtZero:true } }
    }
});

document.querySelectorAll('.period-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.period-btn').forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        const p = periods[btn.dataset.period];
        adminCo2.data.labels = p.labels;
        adminCo2.data.datasets[0].data = p.data;
        adminCo2.update();
    });
});

new Chart(document.getElementById('transportChart'), {
    type: 'pie',
    data: {
        labels: ADMIN.transportLabels,
        datasets: [{
            data: ADMIN.transportValues,
            backgroundColor: ADMIN.transportLabels.map(l => transportColors[l] || C1),
            borderWidth: 0
        }]
    },
    options: {
        responsive: true,
        plugins: {
            legend: { labels: { color: textCol } },
            tooltip: {
                callbacks: {
                    label: ctx => {
                        const total = ctx.dataset.data.reduce((a, b) => a + b, 0);
                        const pct = total ? ((ctx.parsed / total) * 100).toFixed(1) : 0;
                        return ` ${ctx.label}: ${pct}%`;
                    }
                }
            }
        }
    }
});

new Chart(document.getElementById('activityChart'), {
    type: 'bar',
    data: {
        labels: ADMIN.activityNames,
        datasets: [{
            data: ADMIN.activityCounts,
            backgroundColor: ADMIN.activityTypes.map(t => typeColors[t] || C1),
            borderWidth: 0
        }]
    },
    options: {
        indexAxis: 'y',
        responsive: true,
        plugins: { legend: { display: false } },
        scales: {
            x: { ticks:{color:textCol}, grid:{color:grid}, beginAtZero:true },
            y: { ticks:{color:textCol}, grid:{color:grid} }
        }
    }
});

const iconContainer = document.getElementById('peopleIcons');
const count = Math.round(ADMIN.avgGroupSize);
for (let i = 0; i < Math.min(count, 15); i++) {
    const span = document.createElement('span');
    span.textContent = '🧍';
    span.className = 'person-icon';
    iconContainer.appendChild(span);
}
