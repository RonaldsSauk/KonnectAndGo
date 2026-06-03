const C1 = '#3B82F6', C2 = '#FBBF24', C3 = '#1E40AF';
const isLightMode = document.documentElement.classList.contains('light-mode');
const textCol = isLightMode ? '#1F2937' : '#EEEEEE';
const gridCol = isLightMode ? 'rgba(31,41,55,0.1)' : 'rgba(238,238,238,0.12)';
const borderCol = isLightMode ? '#E5E7EB' : '#1f2937';
const tooltipTextCol = '#FFFFFF';
const transportColors = { Car:'#FBBF24', Train:'#3B82F6', Walk:'#06B6D4',
                           Bicycle:'#8B5CF6', 'Public Transport':'#EC4899' };
const typeColors = { LECTURE: '#3B82F6', COUNCIL: '#FBBF24', PARTY: '#EC4899', OTHER: '#FBBF24' };

const periods = {
    month:   ADMIN.co2Month,
    day:     ADMIN.co2Day,
    quarter: ADMIN.co2Quarter
};

const ctxAdmin = document.getElementById('adminCo2Chart').getContext('2d');
const gradientAdmin = ctxAdmin.createLinearGradient(0, 0, 0, 300);
gradientAdmin.addColorStop(0, 'rgba(59, 130, 246, 0.3)');
gradientAdmin.addColorStop(1, 'rgba(59, 130, 246, 0)');

const adminCo2 = new Chart(document.getElementById('adminCo2Chart'), {
    type: 'line',
    data: {
        labels: ADMIN.co2Month.labels,
        datasets: [{ label: 'CO2 saved – all users (kg)', data: ADMIN.co2Month.data,
                     borderColor: C1, backgroundColor: gradientAdmin,
                     tension: 0.4, fill: true, pointRadius: 5, pointBackgroundColor: C1,
                     pointBorderColor: '#fff', pointBorderWidth: 2, borderWidth: 3 }]
    },
    options: {
        responsive: true,
        plugins: {
            legend: { labels: { color: textCol, font: { size: 14 } } },
            tooltip: {
                backgroundColor: 'rgba(0,0,0,0.8)',
                titleFont: { size: 13 },
                titleColor: tooltipTextCol,
                bodyFont: { size: 12 },
                bodyColor: tooltipTextCol,
                padding: 10
            }
        },
        scales: { x: { ticks:{color:textCol, font:{size:12}}, grid:{color:gridCol}, beginAtZero:true },
                  y: { ticks:{color:textCol, font:{size:12}}, grid:{color:gridCol}, beginAtZero:true } }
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
    type: 'doughnut',
    data: {
        labels: ADMIN.transportLabels,
        datasets: [{
            data: ADMIN.transportValues,
            backgroundColor: ADMIN.transportLabels.map(l => transportColors[l] || C1),
            borderColor: borderCol,
            borderWidth: 2
        }]
    },
    options: {
        responsive: true,
        plugins: {
            legend: { labels: { color: textCol, font: { size: 13 }, padding: 15 } },
            tooltip: {
                backgroundColor: 'rgba(0,0,0,0.8)',
                titleFont: { size: 13 },
                titleColor: tooltipTextCol,
                bodyFont: { size: 12 },
                bodyColor: tooltipTextCol,
                padding: 10,
                callbacks: {
                    label: ctx => {
                        const total = ctx.dataset.data.reduce((a, b) => a + b, 0);
                        const pct = total ? ((ctx.parsed / total) * 100).toFixed(1) : 0;
                        return ` ${ctx.label}: ${ctx.parsed} trip${ctx.parsed !== 1 ? 's' : ''} (${pct}%)`;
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
            borderColor: ADMIN.activityTypes.map(t => typeColors[t] || C1),
            borderWidth: 0,
            borderRadius: 6
        }]
    },
    options: {
        indexAxis: 'y',
        responsive: true,
        plugins: {
            legend: { display: false },
            tooltip: {
                backgroundColor: 'rgba(0,0,0,0.8)',
                titleFont: { size: 13 },
                titleColor: tooltipTextCol,
                bodyFont: { size: 12 },
                bodyColor: tooltipTextCol,
                padding: 10
            }
        },
        scales: {
            x: { ticks:{color:textCol, font:{size:12}}, grid:{color:gridCol}, beginAtZero:true },
            y: { ticks:{color:textCol, font:{size:12}}, grid:{color:gridCol} }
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
